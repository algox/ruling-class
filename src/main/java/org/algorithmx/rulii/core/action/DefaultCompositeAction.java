package org.algorithmx.rulii.core.action;

import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.lib.spring.util.Assert;

public class DefaultCompositeAction implements CompositeAction {

    private final Action firstAction;
    private final Action secondAction;

    public DefaultCompositeAction(Action firstAction, Action secondAction) {
        super();
        Assert.notNull(firstAction, "firstAction cannot be null.");
        Assert.notNull(secondAction, "secondAction cannot be null.");
        this.firstAction = firstAction;
        this.secondAction = secondAction;
    }

    @Override
    public Void run(RuleContext context) throws ActionExecutionException {
        firstAction.run(context);
        secondAction.run(context);
        return null;
    }

    @Override
    public Object getTarget() {
        return this;
    }

    @Override
    public Action getFirstAction() {
        return firstAction;
    }

    @Override
    public Action getSecondAction() {
        return secondAction;
    }
}
