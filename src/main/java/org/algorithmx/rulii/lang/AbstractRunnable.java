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
package org.algorithmx.rulii.lang;

import org.algorithmx.rulii.bind.match.ParameterMatch;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.model.*;
import org.algorithmx.rulii.util.reflect.MethodExecutor;

import java.util.Arrays;
import java.util.Optional;

/**
 * Parent class for all Runnables.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public abstract class AbstractRunnable implements Identifiable, Definable<MethodDefinition> {

    private final MethodDefinition methodDefinition;
    private final MethodExecutor methodExecutor;
    private final Object target;
    private final String name;
    private final String description;

    protected AbstractRunnable(MethodDefinition methodDefinition, MethodExecutor methodExecutor, Object target, String name, String description) {
        super();
        Assert.notNull(methodDefinition, "methodDefinition cannot be null.");
        Assert.notNull(methodExecutor, "methodExecutor cannot be null.");
        Assert.notNull(name, "name cannot be null.");
        this.methodDefinition = methodDefinition;
        this.methodExecutor = methodExecutor;
        this.target = target;
        this.name = name;
        this.description = description != null
                ? description
                : getName() + "(" + (methodDefinition.getMethodParameterSignature()) + ")";
    }

    /**
     * Executes the given action with the matched Bindings.
     *
     * @param matches matched Bindings.
     * @param args actual method args.
     * @return result of the execution.
     */
    protected Object run(ParameterMatch[] matches, Object... args) {
        // Execute the Action Method
        try {
            return methodExecutor.execute(target, couldChangeState() ? immutable(args) : args);
        } catch (ClassCastException e) {
            throw new ParameterMismatchException(getDefinition().getMethod(), matches, args, e);
        } catch (UnrulyException e) {
            throw e;
        } catch (Throwable e) {
            throw new UnrulyException("Error trying to execute Action [" + getDefinition().getMethod()
                    + "] with arguments [" + Arrays.toString(args) + "]", e);
        }
    }

    /**
     * Determines if the runnable could change state. ie: create scopes/add bindings/change bindings.
     * @return true if this runnable can change state; false otherwise.
     */
    protected abstract boolean couldChangeState();

    /**
     * Change Bindings/RuleContext into Immutable versions.
     *
     * @param args supplied args.
     * @return converted args.
     */
    private Object[] immutable(Object[] args) {
        if (args == null || args.length == 0) return args;

        Object[] result = new Object[args.length];

        for (int  i = 0; i < args.length; i++) {
            Object value = args[i];

            // Check if the argument could be converted to an Immutable version.
            if (value instanceof Immutator) {
                value = ((Immutator<?>) value).asImmutable();
            } else if (value instanceof Optional) {
                // Looks like an Optional value; convert the value if needed.
                Optional optional = (Optional) value;

                if (optional.get() instanceof Immutator) {
                    value = Optional.of(((Immutator<?>) optional.get()).asImmutable());
                }
            }

            result[i] = value;
        }

        return result;
    }

    /*private Object[] immutableOld(Object[] args) {
        if (args == null || args.length == 0) return args;

        Object[] result = new Object[args.length];

        for (int  i = 0; i < args.length; i++) {
            // It's a Binding; make it immutable
            if (args[i] instanceof Binding) {
                Binding binding = (Binding) args[i];

                if (binding.getValue() instanceof RuleContext) {
                    Binding newRuleContextBinding = Binding.builder().finalConstant(binding.getName(),
                            ((RuleContext) binding.getValue()).asImmutable());
                    result[i] = newRuleContextBinding;
                } else {
                    result[i] = ((Binding) args[i]).asImmutable();
                }

            // It's a RuleContext; make it immutable
            } else if (args[i] instanceof RuleContext) {
                result[i] = ((RuleContext) args[i]).asImmutable();
            } else if (args[i] instanceof Optional) {
                Optional optional = (Optional) args[i];
                // It's a RuleContext; make it immutable
                if (optional.get() instanceof RuleContext) {
                    result[i] = Optional.of(((RuleContext) optional.get()).asImmutable());
                } else {
                    result[i] = args[i];
                }
            } else {
                // None of the above just pass the arg as is.
                result[i] = args[i];
            }
        }

        return result;
    }*/

    public MethodDefinition getDefinition() {
        return methodDefinition;
    }

    public Object getTarget() {
        return target;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    protected MethodExecutor getMethodExecutor() {
        return methodExecutor;
    }

    @Override
    public String toString() {
        return getDescription();
    }
}
