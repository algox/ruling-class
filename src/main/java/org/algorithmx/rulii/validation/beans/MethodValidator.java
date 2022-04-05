/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2022, Algorithmx Inc.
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

import org.algorithmx.rulii.annotation.Validate;
import org.algorithmx.rulii.annotation.ValidationMarker;
import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.bind.PromiscuousBinder;
import org.algorithmx.rulii.bind.ReservedBindings;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.model.MethodDefinition;
import org.algorithmx.rulii.core.model.SourceDefinition;
import org.algorithmx.rulii.core.rulestream.RuleStream;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.validation.RuleViolations;
import org.algorithmx.rulii.validation.types.AnnotatedTypeDefinition;
import org.algorithmx.rulii.validation.types.AnnotatedTypeDefinitionBuilder;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

public class MethodValidator {

    public MethodValidator() {
        super();
    }

    public RuleViolations validateBefore(RuleContext context, Method method, Object...args) {
        Assert.notNull(context, "context cannot be null.");
        Assert.notNull(method, "method cannot be null.");

        MethodDefinition methodDefinition = MethodDefinition.load(method, SourceDefinition.create());

        Assert.isTrue((methodDefinition.getParameterCount() == 0 && (args == null || args.length == 0))
                || methodDefinition.getParameterCount() == args.length, "Args dont match the required method params");

        RuleViolations result = new RuleViolations();
        Bindings rootMethodScope = createRootMethodScope(methodDefinition, result, args);
        context.getBindings().addScope("rootMethodScope", rootMethodScope);

        try {
            RuleStream stream = context.getBeanRuleFactory().getRules(method, context.getObjectFactory());
            if (stream != null) stream.run(context);

            for (int index = 0; index < args.length; index++) {
                RuleViolations parameterViolations = validateParam(context, methodDefinition, index, args[index]);
                if (parameterViolations != null) result.addAll(parameterViolations.getViolations());
            }
        } finally {
            context.getBindings().removeScope(rootMethodScope);
        }

        return result;
    }

    public RuleViolations validateAfter(RuleContext context, Method method, Object result, Object...args) {
        Assert.notNull(context, "context cannot be null.");
        Assert.notNull(method, "method cannot be null.");

        return null;
    }

    public RuleViolations validateParam(RuleContext context, MethodDefinition methodDefinition, int index, Object value) {
        AnnotatedTypeDefinition typeDefinition = AnnotatedTypeDefinitionBuilder
                .with(methodDefinition.getParameterDefinition(index).getAnnotatedType(),
                        getMarkerAnnotation(), getIntrospectionAnnotation())
                .build();

        if (!typeDefinition.isIntrospectionRequired()) return null;

        MethodParameterHolder sourceHolder = new MethodParameterHolder(methodDefinition.getMethod(),
                methodDefinition.getParameterDefinition(index), typeDefinition, value);
        BeanValidator beanValidator = new BeanValidator();

        return beanValidator.validate(context, value, sourceHolder);
    }

    protected Bindings createRootMethodScope(MethodDefinition definition, RuleViolations violations, Object...args) {
        Bindings result = Bindings.builder().standard();
        Binding<RuleViolations> binding = Binding.builder()
                .with(ReservedBindings.RULE_VIOLATIONS.getName())
                .value(violations)
                .build();

        ((PromiscuousBinder) result).promiscuousBind(binding);

        if (definition.getParameterCount() == 0) return result;

        for (int i = 0; i < definition.getParameterCount(); i++) {
            if (i >= args.length) break;
            result.bind(definition.getParameterDefinition(i).getName(), args[i]);
        }

        return result;
    }

    protected void bindResult(Bindings bindings, Object result) {
        bindings.bind("result", result);
    }

    protected Class<? extends Annotation> getMarkerAnnotation() {
        return ValidationMarker.class;
    }

    protected Class<? extends Annotation> getIntrospectionAnnotation() {
        return Validate.class;
    }

}
