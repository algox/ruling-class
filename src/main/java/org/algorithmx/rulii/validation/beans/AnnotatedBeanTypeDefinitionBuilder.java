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

import org.algorithmx.rulii.lib.spring.core.annotation.MergedAnnotation;
import org.algorithmx.rulii.lib.spring.core.annotation.MergedAnnotations;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.lib.spring.util.ReflectionUtils;
import org.algorithmx.rulii.validation.types.AnnotatedTypeDefinition;
import org.algorithmx.rulii.validation.types.AnnotatedTypeDefinitionBuilder;
import org.algorithmx.rulii.validation.types.MarkedAnnotation;

import java.beans.BeanInfo;
import java.beans.PropertyDescriptor;
import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

public class AnnotatedBeanTypeDefinitionBuilder {

    private final Class<?> type;
    private final BeanInfo beanInfo;

    private final Class<? extends Annotation> markerAnnotationType;
    private final Class<? extends Annotation> introspectionAnnotationType;

    private final Map<Field, FieldHolder> fieldDefinitions = new LinkedHashMap<>();
    private final Map<PropertyDescriptor, PropertyHolder> propertyDefinitions = new LinkedHashMap<>();
    private final Map<Method, MethodHolder> methodDefinitions = new LinkedHashMap<>();

    private AnnotatedBeanTypeDefinitionBuilder(Class<?> type,
                                               Class<? extends Annotation> markerAnnotationType,
                                               Class<? extends Annotation> introspectionAnnotationType) {
        super();
        Assert.notNull(type, " type cannot be null.");
        Assert.notNull(markerAnnotationType, " markerAnnotationType cannot be null.");
        this.type = type;
        this.beanInfo = org.algorithmx.rulii.util.reflect.ReflectionUtils.loadBeanInfo(type);
        this.markerAnnotationType = markerAnnotationType;
        this.introspectionAnnotationType = introspectionAnnotationType;
    }

    public static AnnotatedBeanTypeDefinitionBuilder with(Class<?> type,
                                                          Class<? extends Annotation> markerAnnotationType,
                                                          Class<? extends Annotation> introspectionAnnotationType) {
        return new AnnotatedBeanTypeDefinitionBuilder(type, markerAnnotationType, introspectionAnnotationType);
    }

    public AnnotatedBeanTypeDefinitionBuilder field(Field field, AnnotatedTypeDefinition definition) {
        Assert.notNull(field, "field cannot be null.");
        Assert.notNull(definition, "definition cannot be null.");
        fieldDefinitions.put(field, new FieldHolder(field, definition));
        return this;
    }

    public AnnotatedBeanTypeDefinitionBuilder property(PropertyDescriptor descriptor, AnnotatedTypeDefinition definition) {
        Assert.notNull(descriptor, "descriptor cannot be null.");
        Assert.notNull(definition, "definition cannot be null.");
        propertyDefinitions.put(descriptor, new PropertyHolder(descriptor, definition));
        return this;
    }

    public AnnotatedBeanTypeDefinitionBuilder method(Method method, MarkedAnnotation[] markedAnnotations,
                                                     Annotation introspectionAnnotation,
                                                     AnnotatedTypeDefinition...parameterDefinitions) {
        Assert.notNull(method, "method cannot be null.");
        methodDefinitions.put(method, new MethodHolder(method, markedAnnotations, introspectionAnnotation, parameterDefinitions));
        return this;
    }

    public AnnotatedBeanTypeDefinitionBuilder loadFields() {
        ReflectionUtils.doWithFields(type,
                field -> {
                    AnnotatedTypeDefinitionBuilder builder = AnnotatedTypeDefinitionBuilder
                            .with(field.getAnnotatedType(), markerAnnotationType, introspectionAnnotationType);
                    field(field, builder.build());
                });

        return this;
    }

    public AnnotatedBeanTypeDefinitionBuilder loadProperties() {
        Arrays.asList(beanInfo.getPropertyDescriptors()).stream()
                .filter(d -> d.getReadMethod() != null)
                .forEach(d -> {
                    AnnotatedTypeDefinitionBuilder builder = AnnotatedTypeDefinitionBuilder
                            .with(d.getReadMethod().getAnnotatedReturnType(),
                            markerAnnotationType, introspectionAnnotationType);
                    property(d, builder.build());
                });

        return this;
    }

    public AnnotatedBeanTypeDefinitionBuilder loadMethods() {

        ReflectionUtils.doWithMethods(type, method -> {
            List<AnnotatedTypeDefinition> parameterDefinitions = new LinkedList<>();

            for (AnnotatedType annotatedType : method.getAnnotatedParameterTypes()) {
                AnnotatedTypeDefinitionBuilder parameterDefinitionBuilder = AnnotatedTypeDefinitionBuilder
                        .with(annotatedType, markerAnnotationType, introspectionAnnotationType);
                parameterDefinitions.add(parameterDefinitionBuilder.build());
            }

            method(method, extractMarkedAnnotations(method), extractIntrospectionAnnotation(method),
                    parameterDefinitions.toArray(new AnnotatedTypeDefinition[parameterDefinitions.size()]));
        });

        return this;
    }

    protected MarkedAnnotation[] extractMarkedAnnotations(Method method) {
        List<MarkedAnnotation> result = new ArrayList<>();

        MergedAnnotations.from(method.getAnnotations())
                .stream(markerAnnotationType)
                .filter(a -> a != null)
                .forEach(a -> result.add(new MarkedAnnotation(a.synthesize(), a.getMetaSource() != null ? a.getMetaSource().synthesize() : null)));

        return result.toArray(new MarkedAnnotation[result.size()]);
    }

    protected <T extends Annotation> T extractIntrospectionAnnotation(Method method) {
        if (introspectionAnnotationType == null) return null;
        MergedAnnotation<?> mergedAnnotation = MergedAnnotations.from(method.getAnnotations()).get(introspectionAnnotationType);
        return mergedAnnotation != null && mergedAnnotation.isPresent() ? (T) mergedAnnotation.synthesize() : null;
    }

    public AnnotatedBeanTypeDefinition build() {
        return new AnnotatedBeanTypeDefinition(type, beanInfo, introspectionAnnotationType,
                markerAnnotationType, fieldDefinitions, propertyDefinitions, methodDefinitions);
    }
}
