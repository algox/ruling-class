package org.rulii.lang.chain;

import org.rulii.lang.Runnable;

import java.util.List;

/**
 * Chained Runnable provides the ability to chain Runnable(s).
 *
 * Here is the order of execution.
 *
 * - Main Runnable is run first.
 * - If the Main Runnable is executed successfully then the next Runnable(s) are executed one by one (in order). If there is
 *   condition on the Runnable it is checked before execution.
 * - If the Main Runnable throws an error then the error handler that first matches the exception type is executed.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public interface ChainedRunnable<T> extends Runnable<T> {

    Runnable<?> getMainRunnable();

    /**
     * Post chained runnable mappings. Runnable will be run if the condition is met.
     *
     * @return then runnable mappings.
     */
    List<NextRunnableMapping<?>> getNextRunnableMappings();

    /**
     * Error mappings. Error handler is run if the exception type is matched.
     *
     * @return error mappings.
     */
    List<ChainedErrorMapping> getErrorMappings();
}
