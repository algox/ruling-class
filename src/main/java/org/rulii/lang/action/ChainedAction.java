package org.rulii.lang.action;

import org.rulii.context.RuleContext;
import org.rulii.lib.spring.util.Assert;
import org.rulii.model.UnrulyException;

/**
 * The ChainedAction class represents an action that chains two other actions together.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class ChainedAction implements Action {

    private final Action mainAction;
    private final Action beforeAfter;
    private final boolean after;

    public ChainedAction(Action mainAction, Action beforeAfter, boolean after) {
        super();
        Assert.notNull(mainAction, "mainAction cannot be null.");
        Assert.notNull(beforeAfter, "beforeAfter cannot be null.");
        this.mainAction = mainAction;
        this.beforeAfter = beforeAfter;
        this.after = after;
    }

    @Override
    public Void run(RuleContext ruleContext) throws UnrulyException {
        if (!after) beforeAfter.run(ruleContext);
        mainAction.run(ruleContext);
        if (after) beforeAfter.run(ruleContext);
        return null;
    }

    @Override
    public String getName() {
        return "anonymous-chained-action(" + (after ? "after" : "before");
    }
}
