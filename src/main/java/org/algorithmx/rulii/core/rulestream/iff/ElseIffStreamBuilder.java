package org.algorithmx.rulii.core.rulestream.iff;

import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.lib.spring.util.Assert;

public class ElseIffStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, ElseIffStreamBuilder<P>> {

    private final BasicCondition condition;

    public ElseIffStreamBuilder(P parent, BasicCondition condition) {
        super(parent);
        Assert.notNull(condition, "condition cannot be null.");
        this.condition = condition;
    }

    @Override
    public ElseIffStreamBuilder<P> getBuilder() {
        return this;
    }

    public BasicCondition getCondition() {
        return condition;
    }

    @Override
    protected BasicCondition getPreCondition() {
        return condition.and(IffElseIfElseBuilder.iffConditionCheck());
    }

    @Override
    protected Action getPostRunnableAction() {
        return IffElseIfElseBuilder.iffRunnablePostAction();
    }

    public ElseIffStreamBuilder<P> elseIff(BasicCondition condition) {
        ((IffElseIfElseBuilder) getParent()).addChild(build());
        return new ElseIffStreamBuilder(getParent(), condition);
    }

    public ElseeStreamBuilder<P> elsee() {
        ((IffElseIfElseBuilder) getParent()).addChild(build());
        return new ElseeStreamBuilder(getParent());
    }

    public P endIff() {
        ((IffElseIfElseBuilder) getParent()).addChild(build());
        return (P) ((IffElseIfElseBuilder) getParent()).endIff();
    }
}
