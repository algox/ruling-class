package org.algorithmx.rulii.core.rulestream.iff;

import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.lib.spring.util.Assert;

public class IffStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, IffStreamBuilder<P>> {

    private final Condition condition;

    public IffStreamBuilder(P parent, Condition condition) {
        super(parent);
        Assert.notNull(condition, "condition cannot be null.");
        this.condition = condition;
    }

    @Override
    public IffStreamBuilder<P> getBuilder() {
        return this;
    }

    public ElseStreamBuilder<P> elsee() {
        return new ElseStreamBuilder(getBuilder(), condition.not());
    }

    public P endIff() {
        return end();
    }

    @Override
    protected BasicCondition getPreCondition() {
        return condition;
    }

    public Condition getCondition() {
        return condition;
    }
}
