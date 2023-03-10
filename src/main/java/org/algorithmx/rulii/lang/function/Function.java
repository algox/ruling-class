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
package org.algorithmx.rulii.lang.function;

import org.algorithmx.rulii.bind.BindingDeclaration;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.model.Identifiable;
import org.algorithmx.rulii.model.Runnable;
import org.algorithmx.rulii.model.UnrulyException;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.model.Definable;
import org.algorithmx.rulii.model.MethodDefinition;

/**
 * Represents a function that accepts argument(s) and produces a result.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public interface Function<T> extends Runnable<T>, Identifiable, Definable<MethodDefinition> {

    static FunctionBuilderBuilder builder() {
        return FunctionBuilderBuilder.getInstance();
    }

    @Override
    default T run(RuleContext ruleContext) throws UnrulyException {
        return apply(ruleContext);
    }

    /**
     * Derives all the arguments and executes this Function.
     *
     * @param ruleContext Rule Context.
     * @return result of the function.
     * @throws UnrulyException thrown if there are any errors during the Function execution.
     */
    T apply(RuleContext ruleContext) throws UnrulyException;

    /**
     * Derives all the arguments and executes this Function.
     *
     * @param params Function Parameters.
     * @return result of the function.
     * @throws UnrulyException thrown if there are any errors during the Condition execution.
     */
    default T apply(BindingDeclaration...params) throws UnrulyException {
        Bindings bindings = Bindings.builder().standard(params);
        return apply(RuleContext.builder().build(bindings));
    }

    /**
     * Meta information about the Function.
     *
     * @return Function meta information.
     */
    @Override
    MethodDefinition getDefinition();

    /**
     * The actual target instance the Function is associated to.
     *
     * @return target instance.
     */
    Object getTarget();

    @Override
    default String getName() {
        MethodDefinition methodDefinition = getDefinition();
        return methodDefinition != null ? methodDefinition.getName() : null;
    }

    @Override
    default String getDescription() {
        MethodDefinition methodDefinition = getDefinition();
        return methodDefinition != null ? methodDefinition.getDescription() : null;
    }
}
