package org.algorithmx.rulii.core.rulestream.iff;

import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.core.context.RuleContextBuilder;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.lib.spring.util.Assert;

public class ElseStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, ElseStreamBuilder<P>> {

    private final BasicCondition condition;

    public ElseStreamBuilder(P parent, BasicCondition condition) {
        super(parent);
        Assert.notNull(condition, "condition cannot be null.");
        this.condition = condition;
    }

    @Override
    public ElseStreamBuilder<P> getBuilder() {
        return this;
    }

    public BasicCondition getCondition() {
        return condition;
    }

    @Override
    protected BasicCondition getPreCondition() {
        return condition;
    }

    public P endIff() {
        ((IffStreamBuilder) getParent()).getParent().run(build());
        return (P) ((IffStreamBuilder) getParent()).endIff();
    }
}
