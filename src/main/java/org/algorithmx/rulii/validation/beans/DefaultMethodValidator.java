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
import org.algorithmx.rulii.core.model.ParameterDefinition;
import org.algorithmx.rulii.core.model.SourceDefinition;
import org.algorithmx.rulii.core.rulestream.RuleStream;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.validation.RuleViolations;
import org.algorithmx.rulii.validation.types.AnnotatedTypeDefinition;
import org.algorithmx.rulii.validation.types.AnnotatedTypeDefinitionBuilder;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

public class DefaultMethodValidator implements MethodValidator {

    public DefaultMethodValidator() {
        super();
    }

    public RuleViolations validateBefore(RuleContext context, Method method, Object...args) throws MethodValidationException {
        Assert.notNull(context, "context cannot be null.");
        Assert.notNull(method, "method cannot be null.");

        // TODO : Lambda check
        MethodDefinition methodDefinition = MethodDefinition.load(method, false, SourceDefinition.build());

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
        } catch (Exception e) {
            throw new MethodValidationException(method, result, e);
        } finally {
            context.getBindings().removeScope(rootMethodScope);
        }

        return result;
    }

    public RuleViolations validateAfter(RuleContext context, Method method, Object resultValue, Object...args) throws MethodValidationException {
        Assert.notNull(context, "context cannot be null.");
        Assert.notNull(method, "method cannot be null.");

        RuleViolations result = new RuleViolations();

        if (method.getReturnType().equals(void.class)) return result;
        MethodDefinition methodDefinition = MethodDefinition.load(method, false, SourceDefinition.build());
        AnnotatedTypeDefinition annotatedTypeDefinition = AnnotatedTypeDefinitionBuilder
                .with(methodDefinition.getReturnTypeDefinition().getAnnotatedType(), ValidationMarker.class, Validate.class)
                .build();

        if (!annotatedTypeDefinition.isIntrospectionRequired()) return result;

        Assert.isTrue((methodDefinition.getParameterCount() == 0 && (args == null || args.length == 0))
                || methodDefinition.getParameterCount() == args.length, "Args dont match the required method params");

        Bindings rootMethodScope = createRootMethodScope(methodDefinition, result, args);
        ((PromiscuousBinder) rootMethodScope).promiscuousBind(Binding.builder()
                .with(ReservedBindings.METHOD_RESULT.getName())
                .value(resultValue)
                .build());
        MethodReturnTypeHolder returnTypeHolder = new MethodReturnTypeHolder(method, methodDefinition.getReturnTypeDefinition(), annotatedTypeDefinition, resultValue);

        try {
            context.getBindings().addScope("rootMethodScope", rootMethodScope);
            context.getBeanValidator().validate(context, resultValue, returnTypeHolder);
        } catch (Exception e) {
            throw new MethodValidationException(method, result, e);
        } finally {
            context.getBindings().removeScope(rootMethodScope);
        }

        return result;
    }

    public RuleViolations validateParam(RuleContext context, MethodDefinition methodDefinition, int index, Object value) {
        AnnotatedTypeDefinition typeDefinition = AnnotatedTypeDefinitionBuilder
                .with(methodDefinition.getParameterDefinition(index).getAnnotatedType(),
                        getMarkerAnnotation(), getIntrospectionAnnotation())
                .build();
        ParameterDefinition parameterDefinition = methodDefinition.getParameterDefinition(index);
        RuleViolations violations = runParameterRules(context, parameterDefinition, value, typeDefinition);
        // We are done with this parameter as rules have failed.
        if (violations.hasErrors()) return violations;

        if (!typeDefinition.isIntrospectionRequired()) return null;

        MethodParameterHolder sourceHolder = new MethodParameterHolder(methodDefinition.getMethod(),
                parameterDefinition, typeDefinition, value);
        // Add to existing violations (ie: warnings, info)
        violations.addAll(context.getBeanValidator().validate(context, value, sourceHolder).getViolations());

        return violations;
    }

    public RuleViolations runParameterRules(RuleContext context, ParameterDefinition definition, Object value, AnnotatedTypeDefinition typeDefinition) {
        RuleStream parameterRules = context.getBeanRuleFactory().getRules(typeDefinition, context.getObjectFactory());
        RuleViolations result = new RuleViolations();

        if (parameterRules == null) return result;

        Bindings bindings = context.getBindings().addScope();

        try {
            ((PromiscuousBinder) bindings).promiscuousBind(Binding.builder()
                    .with(ReservedBindings.RULE_VIOLATIONS.getName())
                    .value(result)
                    .build());
            ((PromiscuousBinder) bindings)
                    .promiscuousBind(Binding.builder()
                            .with(ReservedBindings.BINDING_NAME.getName())
                            .type(String.class)
                            .value(definition.getName())
                            .build());
            bindings.bind(definition.getName(), value);

            parameterRules.run(context);
        } finally {
            context.getBindings().removeScope(bindings);
        }

        return result;
    }

    protected Bindings createRootMethodScope(MethodDefinition definition, RuleViolations violations, Object...args) {
        Bindings result = Bindings.builder().standard();

        ((PromiscuousBinder) result).promiscuousBind(Binding.builder()
                .with(ReservedBindings.RULE_VIOLATIONS.getName())
                .value(violations)
                .build());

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
