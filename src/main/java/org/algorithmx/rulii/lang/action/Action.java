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
package org.algorithmx.rulii.lang.action;

import org.algorithmx.rulii.model.Definable;
import org.algorithmx.rulii.model.MethodDefinition;
import org.algorithmx.rulii.model.Runnable;

/**
 * Represents an operation that accepts input arguments performs an action and returns no result.
 *
 * @author Max Arulananthan
 * @since 1.0
 * @see Runnable
 * @see Definable
 */
public interface Action extends Runnable<Void>, Definable<MethodDefinition> {

    /**
     * Builder class to help create a new Action.
     *
     * @return builder.
     */
    static ActionBuilderBuilder builder() {
        return ActionBuilderBuilder.getInstance();
    }

    /**
     * The actual target instance the Action is associated to.
     *
     * @return target instance.
     */
    Object getTarget();

    @Override
    default MethodDefinition getDefinition() {
        return this instanceof Definable ? ((Definable<MethodDefinition>) this).getDefinition() : null;
    }

    /**
     * Chaining Actions together. The given actions will be run if this actions runs completes without any errors.
     *
     * @param nextAction next action.
     * @return newly chained action.
     */
    default AndThenAction andThen(Action nextAction) {
        return new AndThenAction(this, nextAction);
    }

    /**
     * Chaining Actions together. The given actions will be run if this action encounters an error. A new scope will be
     * defined and the exception will be available via the given errorBindingName.
     *
     * @param errorHandler error handling action.
     * @param errorBindingName name os the binding name for the exception that occurred.
     * @return newly chained action.
     */
    default ActionErrorHandler onError(Action errorHandler, String errorBindingName) {
        return new ActionErrorHandler(this, errorHandler, errorBindingName);
    }
}
