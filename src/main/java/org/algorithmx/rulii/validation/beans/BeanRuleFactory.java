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
import org.algorithmx.rulii.core.ruleset.RuleSet;
import org.algorithmx.rulii.core.ruleset.RuleSetBuilder;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.RunnableComparator;
import org.algorithmx.rulii.util.reflect.ObjectFactory;
import org.algorithmx.rulii.validation.AnnotatedRunnableBuilder;
import org.algorithmx.rulii.validation.rules.RuleContextBasedBindingSupplier;
import org.algorithmx.rulii.validation.types.AnnotatedTypeDefinition;
import org.algorithmx.rulii.validation.types.MarkedAnnotation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class BeanRuleFactory {

    private static final Map<AnnotatedTypeDefinition, RuleSet> RULE_CACHE = Collections.synchronizedMap(new IdentityHashMap<>());

    public BeanRuleFactory() {
        super();
    }

    public RuleSet createdRules(ObjectFactory objectFactory, AnnotatedTypeDefinition definition, String bindingName) {
        return definition != null
                ? RULE_CACHE.computeIfAbsent(definition, d -> createAnnotatedRules(objectFactory, d, bindingName))
                : null;
    }

    private RuleSet createAnnotatedRules(ObjectFactory objectFactory,
                                           AnnotatedTypeDefinition definition,
                                           String bindingName) {
        Assert.notNull(bindingName, "bindingName cannot be null.");

        if (definition == null || !definition.hasDeclaredRules()) return null;

        RuleSetBuilder result = RuleSetBuilder.with(bindingName + "ValidationRules");
        List<Runnable> runnables = new ArrayList<>();

        for (MarkedAnnotation marker : definition.getDeclaredRuleAnnotations()) {
            ValidationMarker validationRule = (ValidationMarker) marker.getMarker();

            if (validationRule == null) {
                // TODO : log it
                continue;
            }

            AnnotatedRunnableBuilder builder = objectFactory.create(validationRule.value(), false);
            Runnable runnable = builder.build(marker.getOwner(), new RuleContextBasedBindingSupplier());

            if (runnable != null) {
                runnables.add(runnable);
            }
        }

        // Sort them in case order was specified
        Collections.sort(runnables, new RunnableComparator());
        result.addAll(runnables);
        return result.size() > 0 ? result.build() : null;
    }
}
