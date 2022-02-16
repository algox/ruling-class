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

import org.algorithmx.rulii.annotation.ValidationMarker;
import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.rulestream.RuleStream;
import org.algorithmx.rulii.lib.spring.core.annotation.MergedAnnotations;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.RunnableComparator;
import org.algorithmx.rulii.util.reflect.ObjectFactory;
import org.algorithmx.rulii.validation.AnnotatedRunnableBuilder;
import org.algorithmx.rulii.validation.RuleContextBasedBindingSupplier;
import org.algorithmx.rulii.validation.types.AnnotatedTypeDefinition;
import org.algorithmx.rulii.validation.types.MarkedAnnotation;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BeanRuleFactory {

    private static final Map<Class, RuleStream> CLASS_RULE_CACHE = new ConcurrentHashMap<>();
    private static final Map<AnnotatedTypeDefinition, RuleStream> RULE_CACHE = Collections.synchronizedMap(new IdentityHashMap<>());

    public BeanRuleFactory() {
        super();
    }

    public RuleStream getRules(ObjectFactory objectFactory, Class<?> clazz) {
        return clazz != null
                ? CLASS_RULE_CACHE.computeIfAbsent(clazz, d -> createClassRules(objectFactory, clazz))
                : null;
    }

    public RuleStream getRules(ObjectFactory objectFactory, AnnotatedTypeDefinition definition) {
        return definition != null
                ? RULE_CACHE.computeIfAbsent(definition, d -> createAnnotatedRules(objectFactory, d))
                : null;
    }

    private RuleStream createClassRules(ObjectFactory objectFactory, Class<?> c) {
        Assert.notNull(objectFactory, "objectFactory cannot be null.");
        Assert.notNull(c, "c cannot be null.");

        MarkedAnnotation[] markers = extractMarkedAnnotations(c);
        if (markers == null || markers.length == 0) return null;

        List<Runnable> rules = buildRules(objectFactory, markers);
        if (rules == null || rules.size() == 0) return null;

        return RuleStream.builder().with("ClassValidationRules").run(rules).build();
    }

    private RuleStream createAnnotatedRules(ObjectFactory objectFactory, AnnotatedTypeDefinition definition) {
        Assert.notNull(objectFactory, "objectFactory cannot be null.");
        Assert.notNull(definition, "definition cannot be null.");

        if (definition == null || !definition.hasDeclaredRules()) return null;

        List<Runnable> rules = buildRules(objectFactory, definition.getDeclaredRuleAnnotations());
        if (rules == null || rules.size() == 0) return null;

        return RuleStream.builder().with("ValidationRules").run(rules).build();
    }

    private List<Runnable> buildRules(ObjectFactory objectFactory, MarkedAnnotation[] markers) {
        List<Runnable> result = new ArrayList<>();

        for (MarkedAnnotation marker : markers) {
            ValidationMarker validationRule = (ValidationMarker) marker.getMarker();

            if (validationRule == null) {
                // TODO : log it
                continue;
            }

            AnnotatedRunnableBuilder builder = objectFactory.create(validationRule.value(), false);
            Runnable runnable = builder.build(marker.getOwner(), new RuleContextBasedBindingSupplier());

            if (runnable != null) result.add(runnable);
        }

        // Sort them in case order was specified
        Collections.sort(result, new RunnableComparator());
        return result.size() > 0 ? result : null;
    }

    protected MarkedAnnotation[] extractMarkedAnnotations(Class<?> annotatedType) {
        List<MarkedAnnotation> result = new ArrayList<>();

        MergedAnnotations.from(annotatedType.getAnnotations())
                .stream(ValidationMarker.class)
                .filter(a -> a != null)
                .forEach(a -> result.add(new MarkedAnnotation(a.synthesize(), a.getMetaSource() != null ? a.getMetaSource().synthesize() : null)));

        return result.toArray(new MarkedAnnotation[result.size()]);
    }
}
