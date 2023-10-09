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
package org.algorithmx.rulii.lang.condition;

import org.algorithmx.rulii.bind.match.ParameterMatch;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.lang.AbstractRunnable;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.model.MethodDefinition;
import org.algorithmx.rulii.model.UnrulyException;
import org.algorithmx.rulii.util.reflect.MethodExecutor;

import java.util.List;

/**
 * Default Condition implementation.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class DefaultCondition extends AbstractRunnable implements Condition {

    public DefaultCondition(Object target, String name, MethodDefinition methodDefinition) {
        super(methodDefinition, MethodExecutor.build(methodDefinition.getMethod()), target,
                name != null ? name : "condition", methodDefinition.getDescription());
    }

    @Override
    public boolean isTrue(RuleContext ruleContext) throws UnrulyException {
        Assert.notNull(ruleContext, "ruleContext cannot be null.");

        try {
            // match the parameters with bindings
            List<ParameterMatch> matches = ruleContext.match(getDefinition());
            // resolve parameter values
            List<Object> values = ruleContext.resolve(matches, getDefinition());
            // audit pre
            //ruleContext.getEventProcessor().firePreEvent(this, matches, values);
            // run the condition
            Object result = run(matches.toArray(new ParameterMatch[matches.size()]), values.toArray());
            // Check the result
            if (result == null) throw new UnrulyException("Condition excepts a boolean return type. Actual [null]");
            if (!(result instanceof Boolean)) throw new UnrulyException("Condition expects a boolean return type. " +
                    "Actual [" + result.getClass().getSimpleName() + "]");
            // audit post
            //ruleContext.getEventProcessor().firePostEvent(this, result, matches, values);
            // result of the condition
            return (Boolean) result;
        } catch (UnrulyException e) {
            if (!e.isFilled()) e.fillStack(ruleContext.getExecutionContext().getStackTrace());
            throw e;
        }
    }

    /**
     * Conditions cannot change state.
     * @return false;
     */
    @Override
    protected final boolean couldChangeState() {
        return false;
    }
}
