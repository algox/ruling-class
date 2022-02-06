package org.algorithmx.rulii.core.rulestream.scope;

import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.context.RuleContextBuilder;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStream;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RunnableRuleStream;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.lib.spring.util.StringUtils;

public class ScopeStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, ScopeStreamBuilder<P>> {

    private final String name;

    public ScopeStreamBuilder(P parent, String name) {
        super(parent);
        Assert.isTrue(StringUtils.hasText(name), "invalid scope name [" + name + "]");
        this.name = name;
    }

    @Override
    public ScopeStreamBuilder<P> getBuilder() {
        return this;
    }

    public String getScopeName() {
        return name;
    }

    public P endScope() {
        return end();
    }

    @Override
    public RunnableRuleStream<Void> build() {
        Action scopeAction = Action.builder()
                .with((RuleContext ctx) -> ctx.getBindings().addScope(getScopeName()))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        Action endScopeAction = Action.builder()
                .with((RuleContext ctx) -> ctx.getBindings().removeScope(getScopeName()))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        run(0, scopeAction);
        run(endScopeAction);

        return super.build();
    }
}
