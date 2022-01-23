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

package org.algorithmx.rulii.core.condition;

import org.algorithmx.rulii.core.Identifiable;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.model.DefinitionAware;
import org.algorithmx.rulii.core.model.MethodDefinition;

import java.util.function.Predicate;

/**
 * Given Condition definition.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public interface Condition extends SimpleCondition, Identifiable, Predicate<Object[]>, DefinitionAware<MethodDefinition> {

    static Condition TRUE() {
        return builder().with(() -> true).build();
    }

    static Condition FALSE() {
        return builder().with(() -> false).build();
    }

    static ConditionBuilderBuilder builder() {
        return ConditionBuilderBuilder.getInstance();
    }

    /**
     * Executes the Function given all the arguments it needs.
     *
     * @param params parameters in order.
     * @return result of the function.
     * @throws UnrulyException thrown if there are any runtime errors during the execution.
     */
    boolean isTrue(Object...params) throws UnrulyException;

    /**
     * Executes Condition given all the arguments it needs.
     *
     * @param args Rule Condition args in necessary order.
     * @return true if the Rule Condition is true; false otherwise.
     * @throws UnrulyException thrown if there are any runtime errors during the execution.
     */
    default boolean test(Object...args) throws UnrulyException {
        return isTrue(args);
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
