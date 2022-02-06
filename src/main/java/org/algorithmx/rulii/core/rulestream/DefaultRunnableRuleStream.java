package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.core.context.RuleContext;

public class DefaultRunnableRuleStream implements RunnableRuleStream<Void> {

    private final BasicCondition preCondition;
    private final Action postAction;
    private final Runnable[] items;

    public DefaultRunnableRuleStream(BasicCondition preCondition, Action postAction, Runnable[] items) {
        super();
        this.preCondition = preCondition;
        this.postAction = postAction;
        this.items = items != null ? items : new Runnable[0];
    }

    @Override
    public Void run(RuleContext context) throws UnrulyException {
        if (!checkStatus(context)) return null;

        if (getPreCondition() != null && !getPreCondition().isTrue(context)) return null;

        for (Runnable runnable : getItems()) {
            runnable.run(context);
            if (!checkStatus(context)) break;

            if (getPostAction() != null) {
                getPostAction().run(context);
                if (!checkStatus(context)) break;
            }

        }

        return null;
    }

    protected boolean checkStatus(RuleContext context) {
        RuleStreamStatus status = getStatus(context);
        return status.isActive();
    }

    @Override
    public BasicCondition getPreCondition() {
        return preCondition;
    }

    protected Action getPostAction() {
        return postAction;
    }

    @Override
    public Runnable[] getItems() {
        return items;
    }
}
