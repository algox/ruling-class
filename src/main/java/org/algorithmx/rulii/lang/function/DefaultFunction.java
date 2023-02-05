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

import org.algorithmx.rulii.bind.match.ParameterMatch;
import org.algorithmx.rulii.model.UnrulyException;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.model.MethodDefinition;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.reflect.MethodExecutor;

/**
 * Default Function implementation.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class DefaultFunction<T> implements Function<T> {

    private final MethodDefinition methodDefinition;
    private final MethodExecutor methodExecutor;
    private final Object target;
    private final String displayName;
    private final String description;

    /**
     * Ctor taking meta information and the target object.
     *
     * @param methodDefinition meta info.
     * @param target action target.
     * @param displayName name of the function.
     */
    public DefaultFunction(Object target, String displayName, MethodDefinition methodDefinition) {
        super();
        Assert.notNull(methodDefinition, "methodDefinition cannot be null.");
        this.methodDefinition = methodDefinition;
        this.target = target;
        this.displayName = displayName != null ? displayName : "function";
        this.description = methodDefinition.getDescription() != null
                ? methodDefinition.getDescription()
                : getDefinition().getReturnType().getTypeName() + " " + getDisplayName() + "(" + getDefinition().getMethodParameterSignature() + ")";
        this.methodExecutor = MethodExecutor.build(methodDefinition.getMethod());
    }

    @Override
    public T apply(RuleContext ruleContext) throws UnrulyException {
        Assert.notNull(ruleContext, "context cannot be null.");

        try {
            ParameterMatch[] matches = ruleContext.match(getDefinition());
            Object[] values = ruleContext.resolve(matches, getDefinition());
            ruleContext.getEventProcessor().firePreEvent(this, matches, values);
            T result = apply(values);
            ruleContext.getEventProcessor().firePostEvent(this, result, matches, values);
            return result;
        } catch (UnrulyException e) {
            if (!e.isFilled()) e.fillStack(ruleContext.getExecutionContext().getStackTrace());
            throw e;
        }
    }

    /**
     * Executes the Function given all the arguments it needs.
     *
     * @param args parameters in order.
     * @return result of the function.
     * @throws UnrulyException thrown if there are any runtime errors during the execution.
     */
    public T apply(Object... args) throws UnrulyException {
        // Execute the Function Method
        try {
            return methodExecutor.execute(target, args);
        } catch (UnrulyException e) {
            throw e;
        } catch (Throwable e) {
            // TODO : Fix me
            throw new UnrulyException("Looks error happened tying to run function", e);
        }
    }

    /**
     * Functions cannot change state.
     * @return false;
     */
    /*@Override
    protected final boolean couldChangeState() {
        return true;
    }*/

    @Override
    public final MethodDefinition getDefinition() {
        return methodDefinition;
    }

    @Override
    public final Object getTarget() {
        return target;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String getName() {
        return displayName;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "DefaultFunction{" +
                "methodDefinition=" + getDefinition() +
                ", methodExecutor=" + methodExecutor +
                ", target=" + target +
                '}';
    }
}