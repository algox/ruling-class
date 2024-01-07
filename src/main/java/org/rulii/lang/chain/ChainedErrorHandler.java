package org.rulii.lang.chain;

import org.rulii.context.RuleContext;

/**
 * Interface for handling errors that occur during the execution of a Runnable in a rule context.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
@FunctionalInterface
public interface ChainedErrorHandler {

    /**
     * Handles the given error in the context of the rule execution.
     *
     * @param error the thrown error or exception to handle
     * @param context the rule execution context
     */
    void handleError(Throwable error, RuleContext context);
}
