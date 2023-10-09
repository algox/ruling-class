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

package org.algorithmx.rulii.registry;

import org.algorithmx.rulii.model.Runnable;
import org.algorithmx.rulii.rule.Rule;
import org.algorithmx.rulii.ruleset.RuleSet;
import org.algorithmx.rulii.lib.spring.util.Assert;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public interface RuleRegistry {

    static RuleRegistryBuilder builder() {
        return new RuleRegistryBuilder();
    }

    boolean isNameInUse(String name);

    int getCount();

    <T extends Runnable> T get(String name);

    default <T extends Runnable> T get(String name, Class<T> type) {
        Runnable result = get(name);
        if (result == null) return null;
        return (type.isAssignableFrom(result.getClass())) ? (T) result : null;
    }

    default Rule getRule(String name) {
        return get(name, Rule.class);
    }

    default Rule getRule(Class<?> ruleClass) {
        List<Rule> rules = getRules();

        if (rules == null || rules.size() == 0) return null;

        Rule result = null;

        for (Rule rule : rules) {
            if (rule.getDefinition().getRuleClass().equals(ruleClass)) {
                result = rule;
                break;
            }
        }

        return result;
    }

    List<Rule> getRules();

    default List<Rule> getRules(Predicate<Rule> filter) {
        Assert.notNull(filter, "filter cannot be null.");
        List<Rule> rules = getRules();
        if (rules == null || rules.size() == 0) return rules;
        List<Rule> result = rules.stream()
                .filter(filter)
                .collect(Collectors.toList());
        return Collections.unmodifiableList(result);
    }

    default List<Rule> getRules(String packageName) {
        return getRules(r -> r.getTarget() != null && r.getTarget().getClass().getPackage().getName().equals(packageName));
    }

    default RuleSet getRuleSet(String name) {
        return get(name, RuleSet.class);
    }

    List<RuleSet> getRuleSets();

    void register(Runnable rule);
}
