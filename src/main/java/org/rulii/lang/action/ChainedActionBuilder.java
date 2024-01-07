package org.rulii.lang.action;

import org.rulii.lang.chain.ChainedRunnableBuilder;
import org.rulii.lang.condition.Condition;

/**
 * Composite Action Builder to create chained actions.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public final class ChainedActionBuilder extends ChainedRunnableBuilder {

    public ChainedActionBuilder(Action rootAction) {
        super(rootAction);
    }

    /**
     * Chaining Actions together. The given action will be run if this action completes without any errors.
     *
     * @param nextAction next action.
     * @return ActionBuilder for fluency.
     */
    public ChainedActionBuilder andThen(Action nextAction) {
        andThen(null, nextAction);
        return this;
    }

    /**
     * Chaining Actions together. The given actions will be run if this actions runs completes without any errors and the given condition is met.
     *
     * @param condition pre-condition.
     * @param nextAction next action.
     * @return ActionBuilder for fluency.
     */
    public ChainedActionBuilder andThen(Condition condition, Action nextAction) {
        chain(condition, nextAction);
        return this;
    }

    @Override
    public ChainedActionBuilder onError(Class<? extends Throwable> type, Action errorHandler) {
        super.onError(type, DEFAULT_ERROR_BINDING_NAME, errorHandler);
        return this;
    }

    @Override
    public ChainedActionBuilder onError(Class<? extends Throwable> type, String errorBindingName, Action errorHandler) {
        super.onError(type, errorBindingName, errorHandler);
        return this;
    }

    @Override
    @SuppressWarnings("unchecked")
    public ChainedAction build() {
        return new ChainedAction(super.build());
    }
}
