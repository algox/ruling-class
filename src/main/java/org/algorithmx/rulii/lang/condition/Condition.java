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
package org.algorithmx.rulii.lang.condition;

import org.algorithmx.rulii.bind.BindingDeclaration;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.model.Definable;
import org.algorithmx.rulii.model.MethodDefinition;
import org.algorithmx.rulii.model.Runnable;
import org.algorithmx.rulii.model.UnrulyException;

/**
 * Represents an operation(if condition) that accepts input arguments performs some logic to return a boolean value.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public interface Condition extends Runnable<Boolean> {

    static ConditionBuilderBuilder builder() {
        return ConditionBuilderBuilder.getInstance();
    }

    @Override
    default Boolean run(RuleContext context) throws UnrulyException {
        return isTrue(context);
    }

    /**
     * Derives all the arguments and executes this Condition.
     *
     * @param context Rule Context.
     * @return result of the function.
     * @throws UnrulyException thrown if there are any errors during the Condition execution.
     */
    boolean isTrue(RuleContext context) throws UnrulyException;

    /**
     * Derives all the arguments and executes this Condition.
     *
     * @param params Condition Parameters.
     * @return true if the Condition passed; false otherwise.
     * @throws UnrulyException thrown if there are any errors during the Condition execution.
     */
    default boolean isTrue(BindingDeclaration...params) throws UnrulyException {
        Bindings bindings = Bindings.builder().standard(params);
        return isTrue(RuleContext.builder().build(bindings));
    }

    /**
     * Creates a NOT of this condition.
     *
     * @return NOT condition.
     */
    default Condition not() {
        return new NotCondition(this);
    }

    /**
     * Creates chained AND condition of this condition AND the given one.
     *
     * @param condition desired right side of an AND condition.
     * @return new AND condition.
     */
    default CompositeCondition and(Condition condition) {
        return new DefaultCompositeCondition(this, condition, "&&", (a, b) -> a && b);
    }

    /**
     * Creates chained OR condition of this condition OR the given one.
     *
     * @param condition desired right side of an OR condition.
     * @return new OR condition.
     */
    default CompositeCondition or(Condition condition) {
        return new DefaultCompositeCondition(this, condition, "||", (a, b) -> a || b);
    }

    /**
     * Creates chained XOR (exclusive or) condition of this condition XOR the given one.
     *
     * @param condition desired right side of an XOR condition.
     * @return new XOR condition.
     */
    default CompositeCondition xor(Condition condition) {
        return new DefaultCompositeCondition(this, condition, "^", (a, b) -> a ^ b);
    }

    /**
     * Meta information about the Function.
     *
     * @return Function meta information.
     */
    default MethodDefinition getDefinition() {
        return this instanceof Definable ? ((Definable<MethodDefinition>) this).getDefinition() : null;
    }

    /**
     * The actual target instance the Function is associated to.
     *
     * @return target instance.
     */
    Object getTarget();
}
