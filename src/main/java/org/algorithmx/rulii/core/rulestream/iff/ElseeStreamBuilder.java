package org.algorithmx.rulii.core.rulestream.iff;

import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;

public class ElseeStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, ElseeStreamBuilder<P>> {

    public ElseeStreamBuilder(P parent) {
        super(parent);
    }

    @Override
    public ElseeStreamBuilder<P> getBuilder() {
        return this;
    }

    @Override
    protected BasicCondition getPreCondition() {
        return IffElseIfElseBuilder.iffConditionCheck();
    }

    @Override
    protected Action getPostRunnableAction() {
        return IffElseIfElseBuilder.iffRunnablePostAction();
    }

    public P endIff() {
        ((IffElseIfElseBuilder) getParent()).addChild(build());
        return (P) ((IffElseIfElseBuilder) getParent()).endIff();
    }
}
