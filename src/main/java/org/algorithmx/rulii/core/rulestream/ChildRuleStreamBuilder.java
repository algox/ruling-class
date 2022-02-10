package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.lib.spring.util.Assert;

public abstract class ChildRuleStreamBuilder<P extends RuleStreamBuilder, T extends ChildRuleStreamBuilder<P, ?>> extends AbstractRuleStreamBuilder<T> {

    private final P parent;

    protected ChildRuleStreamBuilder(P parent) {
        super();
        Assert.notNull(parent, "parent cannot be null.");
        this.parent = parent;
    }

    public P getParent() {
        return parent;
    }

    protected P end() {
        getParent().run(build());
        return getParent();
    }

    protected Action getPreAction() {
        return null;
    }

    protected BasicCondition getPreCondition() {
        return null;
    }

    protected Action getPostRunnableAction() {
        return null;
    }

    protected Action getPostAction() {
        return null;
    }

    protected boolean requiresScope() {
        return false;
    }

    protected RunnableRuleStream<Void> build(Action preAction, BasicCondition preCondition, Action postRunnableAction,
                                             Action postAction, boolean requiresScope, Runnable...items) {
        return new DefaultRunnableRuleStream(preAction, preCondition, postRunnableAction, postAction, requiresScope, items);
    }

    protected RunnableRuleStream<Void> build() {
        return build(getPreAction(), getPreCondition(), getPostRunnableAction(), getPostAction(), requiresScope(), getItems());
    }
}
