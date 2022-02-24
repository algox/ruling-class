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

import org.algorithmx.rulii.bind.match.ParameterMatch;
import org.algorithmx.rulii.core.Identifiable;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.model.DefinitionAware;
import org.algorithmx.rulii.core.model.MethodDefinition;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.reflect.MethodExecutor;

/**
 * Default Condition implementation.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class DefaultCondition implements Condition, Identifiable, DefinitionAware<MethodDefinition> {

    private final MethodDefinition methodDefinition;
    private final MethodExecutor methodExecutor;
    private final Object target;
    private final String displayName;
    private final String description;

    public DefaultCondition(Object target, String displayName, MethodDefinition methodDefinition) {
        super();
        Assert.notNull(methodDefinition, "methodDefinition cannot be null.");
        this.methodDefinition = methodDefinition;
        this.target = target;
        this.displayName = displayName != null ? displayName : "condition";
        this.description = methodDefinition.getDescription() != null
                ? methodDefinition.getDescription()
                : getName() + "(" + (methodDefinition.getMethodParameterSignature()) + ")";
        this.methodExecutor = MethodExecutor.create(methodDefinition.getMethod());
    }

    @Override
    public boolean isTrue(RuleContext ruleContext) throws UnrulyException {
        Assert.notNull(ruleContext, "ruleContext cannot be null.");

        try {
            ParameterMatch[] matches = ruleContext.match(getDefinition());
            Object[] values = ruleContext.resolve(matches, getDefinition());
            ruleContext.getEventProcessor().firePreEvent(this,  matches, values);
            boolean result = isTrue(values);
            ruleContext.getEventProcessor().firePostEvent(this, result, matches, values);
            return result;
        } catch (UnrulyException e) {
            if (!e.isFilled()) e.fillStack(ruleContext.getExecutionContext().getStackTrace());
            throw e;
        }
    }

    public boolean isTrue(Object... args) throws UnrulyException {
        // Execute the Condition Method
        Object result = methodExecutor.execute(target, args);

        if (result == null) throw new UnrulyException("Condition excepts a boolean return type. Actual [null]");
        if (!(result instanceof Boolean)) throw new UnrulyException("Condition excepts a boolean return type. " +
                "Actual [" + result.getClass().getSimpleName() + "]");

        return (Boolean) result;
    }

    @Override
    public final MethodDefinition getDefinition() {
        return methodDefinition;
    }

    @Override
    public final Object getTarget() {
        return target;
    }

    @Override
    public String getName() {
        return displayName;
    }

    @Override
    public String getDescription() {
        return description;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return "DefaultCondition{" +
                "methodDefinition=" + methodDefinition +
                ", methodExecutor=" + methodExecutor +
                ", target=" + target +
                '}';
    }
}
