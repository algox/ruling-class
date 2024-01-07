package org.rulii.lang.action;

import org.rulii.context.RuleContext;
import org.rulii.lang.Runnable;
import org.rulii.lang.action.Action;
import org.rulii.lang.chain.ChainedErrorMapping;
import org.rulii.lang.chain.ChainedRunnable;
import org.rulii.lang.chain.NextRunnableMapping;
import org.rulii.lib.spring.util.Assert;
import org.rulii.model.UnrulyException;

import java.util.List;

/**
 * Chained Action provides the ability to chain actions.
 *
 * Here is the order of execution.
 *
 * - Main Action is run first.
 * - If the Main Action is executed successfully then the thenAction(s) are executed one by one (in order). If there is
 *   condition on the action it is checked before execution.
 * - If the Main Action throws an error then the error handler that first matches the exception type is executed.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class ChainedAction implements ChainedRunnable<Void>, Action {

    private final ChainedRunnable<?> target;

    public ChainedAction(ChainedRunnable<?> target) {
        super();
        Assert.notNull(target, "target cannot be null.");
        this.target = target;
    }

    @Override
    public Void run(RuleContext ruleContext) throws UnrulyException {
        target.run(ruleContext);
        return null;
    }

    @Override
    public Runnable<?> getMainRunnable() {
        return target.getMainRunnable();
    }

    @Override
    public List<NextRunnableMapping<?>> getNextRunnableMappings() {
        return target.getNextRunnableMappings();
    }

    @Override
    public List<ChainedErrorMapping> getErrorMappings() {
        return target.getErrorMappings();
    }

    @Override
    public String getName() {
        return target.getName();
    }
}
