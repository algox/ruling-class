package org.algorithmx.rulii.core.rulestream.validate;

import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RunnableRuleStream;
import org.algorithmx.rulii.validation.RuleViolations;
import org.algorithmx.rulii.validation.ValidationException;

public class ValidateStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, ValidateStreamBuilder<P>> {

    private final Action postAction;

    public ValidateStreamBuilder(P parent, BasicCondition errorCondition) {
        super(parent);
        this.postAction = createPostAction(errorCondition);
    }

    @Override
    protected Action getPostAction() {
        return postAction;
    }

    @Override
    public RunnableRuleStream<Void> build() {

        Action validationScopeAction = Action.builder()
                .with((RuleContext ctx) -> {
                    ctx.getBindings().addScope("validationScope");
                    ctx.getBindings().bind("violations", new RuleViolations());
                })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        Action endValidationScopeAction = Action.builder()
                .with((RuleContext ctx) -> ctx.getBindings().removeScope("validationScope"))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        run(0, validationScopeAction);
        run(endValidationScopeAction);

        return super.build();
    }

    public P endValidate() {
        return end();
    }

    @Override
    public ValidateStreamBuilder<P> getBuilder() {
        return this;
    }

    private Action createPostAction(BasicCondition errorCondition) {
        final BasicCondition condition =  errorCondition != null
                ? errorCondition : Condition.builder().build((RuleViolations violations) -> violations != null && violations.hasSevereErrors());


        return Action.builder().with((RuleContext context, RuleViolations violations) -> {
           if (condition.isTrue(context)) throw new ValidationException(violations);
        })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();
    }
}
