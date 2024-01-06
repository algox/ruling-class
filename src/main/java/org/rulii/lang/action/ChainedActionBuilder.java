/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2023, Algorithmx Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.rulii.lang.action;

import org.rulii.lang.RunnableBuilder;
import org.rulii.lang.condition.Condition;
import org.rulii.lib.spring.util.Assert;
import org.rulii.model.MethodDefinition;

import java.util.LinkedList;
import java.util.List;

/**
 * Composite Action Builder to create chained actions.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class ChainedActionBuilder extends RunnableBuilder<ChainedActionBuilder, ChainedAction> {

    private static final String DEFAULT_ERROR_BINDING_NAME = "ex";

    private final Action rootAction;
    private final List<NextActionMapping> thenActionMappings = new LinkedList<>();
    private final List<ActionErrorMapping> errorMappings = new LinkedList<>();

    ChainedActionBuilder(Object target, MethodDefinition definition, Action rootAction) {
        super(target, definition);
        Assert.notNull(rootAction, "root action cannot be null.");
        this.rootAction = rootAction;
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
        thenActionMappings.add(new NextActionMapping(condition, nextAction));
        return this;
    }

    /**
     * Chaining Actions together. The given errorHandler will be run if this action encounters an exception(matching type). A new scope will be
     * defined and the exception will be available via the given "ex".
     *
     * @param type exception type.
     * @param errorHandler error handling action.
     * @return newly chained action.
     */
    public ChainedActionBuilder onError(Class<? extends Throwable> type, Action errorHandler) {
        onError(type, DEFAULT_ERROR_BINDING_NAME, errorHandler);
        return this;
    }

    /**
     * Chaining Actions together. The given errorHandler will be run if this action encounters an exception(matching type). A new scope will be
     * defined and the exception will be available via the given errorBindingName.
     *
     * @param type exception type.
     * @param errorBindingName name os the binding name for the exception that occurred.
     * @param errorHandler error handling action.
     * @return newly chained action.
     */
    public ChainedActionBuilder onError(Class<? extends Throwable> type, String errorBindingName, Action errorHandler) {
        this.errorMappings.add(new ActionErrorMapping(type, new DefaultActionErrorHandler(type, errorBindingName, errorHandler)));
        return this;
    }

    /**
     * Builds a new Action composing of all supplied post actions/error handlers.
     *
      * @return new Composite Action.
     */
    @Override
    public ChainedAction build() {
        return new DefaultChainedAction(rootAction, thenActionMappings, errorMappings);
    }

}
