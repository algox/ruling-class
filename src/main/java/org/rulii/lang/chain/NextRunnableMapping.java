package org.rulii.lang.chain;

import org.rulii.context.RuleContext;
import org.rulii.lang.condition.Condition;
import org.rulii.lib.spring.util.Assert;

/**
 * Represents a mapping between a Condition and a Runnable.
 * The Condition determines whether the Action should be executed.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public final class NextRunnableMapping<T> {
    private final Condition condition;
    private final ChainedRunnableHandler<T> handler;

    /**
     * Ctor for NextActionMapping.
     *
     * @param condition The condition to be evaluated.
     * @param handler The runnable to be executed.
     */
    public NextRunnableMapping(Condition condition, ChainedRunnableHandler<T> handler) {
        super();
        Assert.notNull(handler, "handler cannot be null.");
        this.condition = condition;
        this.handler = handler;
    }

    public boolean isApplicable(RuleContext context) {
        Assert.notNull(context, "context cannot be null.");
        return condition == null || condition.isTrue(context);
    }

    public Condition getCondition() {
        return condition;
    }

    public ChainedRunnableHandler<T> getHandler() {
        return handler;
    }
}
