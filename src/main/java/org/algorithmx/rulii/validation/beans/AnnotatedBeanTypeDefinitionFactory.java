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

import java.lang.annotation.Annotation;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class AnnotatedBeanTypeDefinitionFactory {

    private static final Map<AnnotatedBeanTypeDefinitionKey, AnnotatedBeanTypeDefinition> cache = new ConcurrentHashMap<>();

    private AnnotatedBeanTypeDefinitionFactory() {
        super();
    }

    public static AnnotatedBeanTypeDefinition create(Class<?> type,
                                                     Class<? extends Annotation> markerAnnotation,
                                                     Class<? extends Annotation> introspectionAnnotation) {
        Assert.notNull(type, "type cannot be null.");
        Assert.notNull(markerAnnotation, "markerAnnotation cannot be null.");
        AnnotatedBeanTypeDefinitionKey key = new AnnotatedBeanTypeDefinitionKey(type, markerAnnotation, introspectionAnnotation);
        return cache.computeIfAbsent(key, k -> buildBeanDefinition(k.type, k.markerAnnotationType, k.introspectionAnnotationType));
    }

    private static AnnotatedBeanTypeDefinition buildBeanDefinition(Class<?> type,
                                                                   Class<? extends Annotation> markerAnnotation,
                                                                   Class<? extends Annotation> introspectionAnnotation) {
        AnnotatedBeanTypeDefinitionBuilder builder = AnnotatedBeanTypeDefinitionBuilder
                .with(type, markerAnnotation, introspectionAnnotation);

        builder.loadFields();
        builder.loadProperties();
        builder.loadMethods();

        return builder.build();
    }

    private static class AnnotatedBeanTypeDefinitionKey {

        private final Class<?> type;
        private final Class<? extends Annotation> markerAnnotationType;
        private final Class<? extends Annotation> introspectionAnnotationType;

        public AnnotatedBeanTypeDefinitionKey(Class<?> type, Class<? extends Annotation> markerAnnotationType,
                                              Class<? extends Annotation> introspectionAnnotationType) {
            super();
            Assert.notNull(type, "type cannot be null.");
            Assert.notNull(markerAnnotationType, "markerAnnotationType cannot be null.");
            this.type = type;
            this.markerAnnotationType = markerAnnotationType;
            this.introspectionAnnotationType = introspectionAnnotationType;
        }

        public Class<?> getType() {
            return type;
        }

        public Class<? extends Annotation> getMarkerAnnotationType() {
            return markerAnnotationType;
        }

        public Class<? extends Annotation> getIntrospectionAnnotationType() {
            return introspectionAnnotationType;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            AnnotatedBeanTypeDefinitionKey that = (AnnotatedBeanTypeDefinitionKey) o;
            return type.equals(that.type) &&
                    markerAnnotationType.equals(that.markerAnnotationType) &&
                    Objects.equals(introspectionAnnotationType, that.introspectionAnnotationType);
        }

        @Override
        public int hashCode() {
            return Objects.hash(type, markerAnnotationType, introspectionAnnotationType);
        }

        @Override
        public String toString() {
            return "AnnotatedBeanTypeDefinitionKey{" +
                    "type=" + type +
                    ", markerAnnotationType=" + markerAnnotationType +
                    ", introspectionAnnotationType=" + introspectionAnnotationType +
                    '}';
        }
    }
}
