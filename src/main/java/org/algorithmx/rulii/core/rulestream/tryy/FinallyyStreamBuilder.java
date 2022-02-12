package org.algorithmx.rulii.core.rulestream.tryy;

import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;

public class FinallyyStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, FinallyyStreamBuilder<P>> {

    public FinallyyStreamBuilder(P parent) {
        super(parent);
    }

    @Override
    public FinallyyStreamBuilder<P> getBuilder() {
        return this;
    }

    @Override
    protected Action getPostRunnableAction() {
        return TryCatchFinallyStreamBuilder.tryyRunnablePostAction();
    }

    @Override
    protected boolean requiresScope() {
        return true;
    }

    public P endTryy() {
        ((TryCatchFinallyStreamBuilder) getParent()).setFinallyyStream(build());
        return (P) ((TryCatchFinallyStreamBuilder) getParent()).endTryy();
    }
}
