package org.algorithmx.rulii.core.rulestream.iff;

import org.algorithmx.rulii.core.condition.SimpleCondition;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.lib.spring.util.Assert;

public class ElseStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, ElseStreamBuilder<P>> {

    private final SimpleCondition condition;

    public ElseStreamBuilder(P parent, SimpleCondition condition) {
        super(parent);
        Assert.notNull(condition, "condition cannot be null.");
        this.condition = condition;
    }

    @Override
    public ElseStreamBuilder<P> getBuilder() {
        return this;
    }

    public SimpleCondition getCondition() {
        return condition;
    }

    @Override
    protected SimpleCondition getPreCondition() {
        return condition.not();
    }

    public P endIff() {
        end();
        return (P) ((IffStreamBuilder) getParent()).endIff();
    }
}
