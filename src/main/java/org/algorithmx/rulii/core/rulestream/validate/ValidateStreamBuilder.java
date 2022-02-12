package org.algorithmx.rulii.core.rulestream.validate;

import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.validation.RuleViolations;
import org.algorithmx.rulii.validation.ValidationException;
import static org.algorithmx.rulii.core.condition.Conditions.condition;

public class ValidateStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, ValidateStreamBuilder<P>> {

    private final Action preAction;
    private final Action postRunnableAction;

    public ValidateStreamBuilder(P parent, BasicCondition errorCondition) {
        super(parent);
        this.preAction = createPreAction();
        this.postRunnableAction = createPostRunnableAction(errorCondition);
    }

    @Override
    protected Action getPreAction() {
        return preAction;
    }

    @Override
    protected Action getPostRunnableAction() {
        return postRunnableAction;
    }

    @Override
    protected boolean requiresScope() {
        return true;
    }

    public P endValidate() {
        return end();
    }

    @Override
    public ValidateStreamBuilder<P> getBuilder() {
        return this;
    }

    private Action createPreAction() {
        return Action.builder()
                .with((RuleContext ruleContext) -> {
                    ruleContext.getBindings().bind("violations", new RuleViolations());
                })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();
    }

    private Action createPostRunnableAction(BasicCondition errorCondition) {
        final BasicCondition condition =  errorCondition != null
                ? errorCondition : condition((RuleViolations violations) -> violations != null && violations.hasSevereErrors());

        return Action.builder().with((RuleContext ruleContext, RuleViolations violations) -> {
           if (condition.isTrue(ruleContext)) throw new ValidationException(violations);
        })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();
    }
}
