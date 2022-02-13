package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.Condition;

public class DefaultRunnableRuleStream implements RunnableRuleStream<Void> {

    private final Action preAction;
    private final Condition preCondition;
    private final Action postRunnableAction;
    private final Action postAction;
    private final boolean requiresScope;
    private final Runnable[] items;

    public DefaultRunnableRuleStream(Action preAction, Condition preCondition,
                                     Action postRunnableAction, Action postAction,
                                     boolean requiresScope,
                                     Runnable[] items) {
        super();
        this.preAction = preAction;
        this.preCondition = preCondition;
        this.postRunnableAction = postRunnableAction;
        this.postAction = postAction;
        this.requiresScope = requiresScope;
        this.items = items != null ? items : new Runnable[0];
    }

    @Override
    public Condition getPreCondition() {
        return preCondition;
    }

    @Override
    public Action getPostRunnableAction() {
        return postRunnableAction;
    }

    @Override
    public Action getPreAction() {
        return preAction;
    }

    @Override
    public Action getPostAction() {
        return postAction;
    }

    @Override
    public boolean requiresScope() {
        return requiresScope;
    }

    @Override
    public Runnable[] getItems() {
        return items;
    }
}
