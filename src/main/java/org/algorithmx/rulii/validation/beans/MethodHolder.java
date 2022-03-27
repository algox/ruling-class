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

package org.algorithmx.rulii.validation.beans;

import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.validation.types.AnnotatedTypeDefinition;

import java.lang.reflect.Method;
import java.util.Arrays;

public class MethodHolder implements SourceHolder<Method> {

    private final Method method;
    private final AnnotatedTypeDefinition definition;
    private final AnnotatedTypeDefinition[] parameterDefinitions;
    private final boolean requiresProcessing;

    public MethodHolder(Method method, AnnotatedTypeDefinition definition, AnnotatedTypeDefinition...parameterDefinitions) {
        super();
        Assert.notNull(method, "method cannot be null.");
        this.method = method;
        this.definition = definition;
        this.parameterDefinitions = parameterDefinitions;
        this.requiresProcessing = requiresProcessing(definition, parameterDefinitions);
    }

    @Override
    public Method getSource() {
        return method;
    }

    @Override
    public AnnotatedTypeDefinition getDefinition() {
        return definition;
    }

    @Override
    public String getName() {
        return method.getDeclaringClass().getName() + "." + method.getName();
    }

    @Override
    public Object getValue(Object target) {
        return null;
    }

    public boolean requiresProcessing() {
        return requiresProcessing;
    }

    @Override
    public SourceHolder<Method> copy(AnnotatedTypeDefinition definition) {
        return new MethodHolder(method, definition);
    }

    public AnnotatedTypeDefinition[] getParameterDefinitions() {
        return parameterDefinitions;
    }

    private static boolean requiresProcessing(AnnotatedTypeDefinition definition, AnnotatedTypeDefinition...parameterDefinitions) {
        if (definition == null) return false;
        if (definition.requiresProcessing()) return true;
        if (parameterDefinitions == null || parameterDefinitions.length == 0) return false;

        boolean result = false;

        for (AnnotatedTypeDefinition parameterDefinition : parameterDefinitions) {
            if (parameterDefinition.requiresProcessing()) {
                result = true;
                break;
            }
        }

        return result;
    }

    @Override
    public String toString() {
        return "MethodHolder{" +
                "method=" + method +
                ", definition=" + definition +
                ", parameterDefinitions=" + Arrays.toString(parameterDefinitions) +
                '}';
    }
}