package org.algorithmx.rulii.core.rulestream.scope;

import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;

public class ScopeStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, ScopeStreamBuilder<P>> {

    public ScopeStreamBuilder(P parent) {
        super(parent);
    }

    @Override
    public ScopeStreamBuilder<P> getBuilder() {
        return this;
    }

    public P endScope() {
        return end();
    }

    @Override
    protected boolean requiresScope() {
        return true;
    }
}
