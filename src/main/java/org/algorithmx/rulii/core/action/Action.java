/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2021, Algorithmx Inc.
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

package org.algorithmx.rulii.core.action;

import org.algorithmx.rulii.bind.BindingDeclaration;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.condition.ConditionExecutionException;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.model.DefinitionAware;
import org.algorithmx.rulii.core.model.MethodDefinition;

/**
 * Represents an operation that accepts input arguments and returns no result.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public interface Action extends Runnable<Void> {

    static ActionBuilderBuilder builder() {
        return ActionBuilderBuilder.getInstance();
    }

    /**
     * Derives all the arguments and executes this Action.
     *
     * @param context Rule Context.
     * @throws ActionExecutionException thrown if there are any errors during the Action execution.
     */
    Void run(RuleContext context) throws ActionExecutionException;

    /**
     * Derives all the arguments and executes this Condition.
     *
     * @param params Condition Parameters.
     * @return true if the Condition passed; false otherwise.
     * @throws ConditionExecutionException thrown if there are any errors during the Condition execution.
     */
    default Void run(BindingDeclaration...params) throws ConditionExecutionException {
        Bindings bindings = Bindings.builder().standard(params);
        return run(RuleContext.builder().build(bindings));
    }

    /**
     * The actual target instance the Action is associated to.
     *
     * @return target instance.
     */
    Object getTarget();

    default MethodDefinition getDefinition() {
        return this instanceof DefinitionAware ? ((DefinitionAware<MethodDefinition>) this).getDefinition() : null;
    }

    default CompositeAction andThen(Action nextAction) {
        return new DefaultCompositeAction(this, nextAction);
    }

    default ActionErrorHandler onError(Action errorHandler) {
        return new DefaultActionErrorHandler(this, errorHandler);
    }
}
