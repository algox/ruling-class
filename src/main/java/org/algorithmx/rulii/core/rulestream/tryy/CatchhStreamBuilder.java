package org.algorithmx.rulii.core.rulestream.tryy;

import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.lib.spring.util.Assert;
import static org.algorithmx.rulii.core.condition.Conditions.condition;

public class CatchhStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, CatchhStreamBuilder<P>> {

    private final Class<? extends Exception> exceptionClass;
    private final BasicCondition condition;

    public CatchhStreamBuilder(P parent, Class<? extends Exception> exceptionClass) {
        super(parent);
        Assert.notNull(exceptionClass, "exceptionClass cannot be null.");
        this.exceptionClass = exceptionClass;
        this.condition = buildCatchCondition(exceptionClass);
    }

    public CatchhStreamBuilder<P> catchh(Class<? extends Exception> exceptionClass) {
        ((TryCatchFinallyStreamBuilder) getParent()).addChild(build());
        return new CatchhStreamBuilder(getParent(), exceptionClass);
    }

    public FinallyyStreamBuilder<P> finallyy() {
        ((ChildRuleStreamBuilder) getParent()).addChild(build());
        return new FinallyyStreamBuilder(getParent());
    }

    public P endTryy() {
        ((ChildRuleStreamBuilder) getParent()).addChild(build());
        return (P) ((TryCatchFinallyStreamBuilder) getParent()).endTryy();
    }

    public BasicCondition getCondition() {
        return condition;
    }

    @Override
    protected BasicCondition getPreCondition() {
        return condition.and(TryCatchFinallyStreamBuilder.tryConditionCheck());
    }

    @Override
    protected Action getPostRunnableAction() {
        return TryCatchFinallyStreamBuilder.tryyRunnablePostAction();
    }

    @Override
    public CatchhStreamBuilder<P> getBuilder() {
        return this;
    }

    @Override
    protected boolean requiresScope() {
        return true;
    }

    public Class<? extends Exception> getExceptionClass() {
        return exceptionClass;
    }

    private Condition buildCatchCondition(Class<? extends Exception> exceptionClass) {
        return condition((Exception ex) -> {
            if (ex == null) return false;
            return exceptionClass.isAssignableFrom(ex.getClass());
        });
    }
}
