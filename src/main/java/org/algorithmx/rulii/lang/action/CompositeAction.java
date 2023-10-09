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

import java.util.List;

/**
 * Composite Action provides the ability to chain actions.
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
public interface CompositeAction extends Action {

    /**
     * Main action to be run.
     *
     * @return main action.
     */
    Action getMainAction();

    /**
     * Post chained actions. Will be run if there are no errors and the given condition is met.
     *
     * @return then actions.
     */
    List<AndThenAction> getAndThenActions();

    /**
     * Post error actions. Error handler is run if the exception type is matched.
     *
     * @return error handlers.
     */
    List<ActionErrorHandler> getErrorHandlers();
}
