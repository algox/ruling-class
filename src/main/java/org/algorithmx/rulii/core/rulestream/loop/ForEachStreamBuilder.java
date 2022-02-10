package org.algorithmx.rulii.core.rulestream.loop;

import org.algorithmx.rulii.bind.BindingDeclaration;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamExecutionException;
import org.algorithmx.rulii.core.rulestream.RunnableRuleStream;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.lib.spring.util.StringUtils;

public class ForEachStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, ForEachStreamBuilder<P>> {

    private final BindingDeclaration declaration;

    public ForEachStreamBuilder(P parent, BindingDeclaration declaration) {
        super(parent);
        Assert.notNull(declaration, "declaration cannot be null.");
        Assert.isTrue(declaration.value() instanceof String && StringUtils.hasText((String) declaration.value()),
                "declaration value must a text. Given [" + declaration.value() + "]");
        this.declaration = declaration;
    }

    @Override
    public ForEachStreamBuilder<P> getBuilder() {
        return this;
    }

    public P endForEach() {
        return end();
    }

    @Override
    protected RunnableRuleStream<Void> build() {
        RunnableRuleStream stream = super.build();

        Action forEachAction = Action.builder()
                .with((RuleContext ctx) -> {
                    Object collection = ctx.getBindings().getValue(declaration.name());

                    if (!(collection instanceof Iterable)) {
                        throw new RuleStreamExecutionException("ForEach Action requires an Iterable value. Given [" + collection.getClass() + "]");
                    }

                    for (Object item : (Iterable<? extends Object>) collection) {
                        Bindings scope = ctx.getBindings().addScope();

                        try {
                            scope.bind(declaration.value().toString(), item);
                            stream.run(ctx);
                            if (!stream.isActive(ctx)) break;
                        } finally {
                            ctx.getBindings().removeScope(scope);
                        }
                    }

                })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        return build(null, null, null, null, false, forEachAction);
    }
}
