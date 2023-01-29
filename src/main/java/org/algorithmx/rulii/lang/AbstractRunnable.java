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

import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.bind.match.ParameterMatch;
import org.algorithmx.rulii.model.Definable;
import org.algorithmx.rulii.model.Identifiable;
import org.algorithmx.rulii.model.MethodDefinition;
import org.algorithmx.rulii.model.UnrulyException;
import org.algorithmx.rulii.util.reflect.MethodExecutor;

import java.util.Arrays;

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
    private final String displayName;
    private final String description;

    protected AbstractRunnable(MethodDefinition methodDefinition, MethodExecutor methodExecutor, Object target, String displayName, String description) {
        super();
        Assert.notNull(methodDefinition, "methodDefinition cannot be null.");
        Assert.notNull(methodExecutor, "methodExecutor cannot be null.");
        Assert.notNull(displayName, "displayName cannot be null.");
        this.methodDefinition = methodDefinition;
        this.methodExecutor = methodExecutor;
        this.target = target;
        this.displayName = displayName;
        this.description = description != null
                ? description
                : getName() + "(" + (methodDefinition.getMethodParameterSignature()) + ")";
    }

    /**
     * Executes the given action with the matched Bindings.
     *
     * @param matches matched Bindings.
     * @param args actual method args.
     */
    protected void run(ParameterMatch[] matches, Object... args) {
        // Execute the Action Method
        try {
            methodExecutor.execute(target, args);
        } catch (ClassCastException e) {
            throw new ParameterMismatchException(getDefinition().getMethod(), matches, args, e);
        } catch (UnrulyException e) {
            throw e;
        } catch (Throwable e) {
            throw new UnrulyException("Error trying to execute Action [" + getDefinition().getMethod()
                    + "] with arguments [" + Arrays.toString(args) + "]", e);
        }
    }

    public MethodDefinition getDefinition() {
        return methodDefinition;
    }

    public Object getTarget() {
        return target;
    }

    public String getName() {
        return displayName;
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
