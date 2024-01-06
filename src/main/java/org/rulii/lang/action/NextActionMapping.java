package org.rulii.lang.action;

import org.rulii.context.RuleContext;
import org.rulii.lang.condition.Condition;
import org.rulii.lib.spring.util.Assert;


/**
 * Represents a mapping between a Condition and an Action.
 * The Condition determines whether the Action should be executed.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public final class NextActionMapping {

    private final Condition condition;
    private final Action action;


    /**
     * Ctor for NextActionMapping.
     *
     * @param condition The condition to be evaluated.
     * @param action The action to be executed.
     */
    public NextActionMapping(Condition condition, Action action) {
        super();
        Assert.notNull(action, "action cannot be null.");
        this.condition = condition;
        this.action = action;
    }

    public boolean isApplicable(RuleContext context) {
        Assert.notNull(context, "context cannot be null.");
        return condition == null || condition.isTrue(context);
    }

    public Condition getCondition() {
        return condition;
    }

    public Action getAction() {
        return action;
    }
}
