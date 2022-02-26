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

package org.algorithmx.rulii.core.ruleset;

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.ReservedBindings;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.model.SourceDefinition;
import org.algorithmx.rulii.core.rule.Rule;
import org.algorithmx.rulii.core.rule.RuleDefinition;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.RuleUtils;

import java.util.*;

public class RuleSetBuilder {

    private String name;
    private String description;
    private final LinkedList<Rule> ruleSetItems = new LinkedList<>();

    private Condition preCondition;
    private Condition stopCondition;

    protected RuleSetBuilder() {
        super();
    }

    private RuleSetBuilder(String name) {
        this(name, null);
    }

    private RuleSetBuilder(String name, String description) {
        super();
        name(name);
        description(description);
    }

    public static RuleSetBuilder with(String name) {
        return new RuleSetBuilder(name);
    }

    public static RuleSetBuilder with(String name, String description) {
        return new RuleSetBuilder(name, description);
    }

    public static RuleSetBuilder all(String name) {
        return new RuleSetBuilder(name).pre(all());
    }

    public static RuleSetBuilder any(String name) {
        return new RuleSetBuilder(name).pre(any());
    }

    public static RuleSetBuilder none(String name) {
        return new RuleSetBuilder(name).pre(none());
    }

    public static RuleSetBuilder onlyOne(String name) {
        return new RuleSetBuilder(name).pre(onlyOne());
    }

    public RuleSetBuilder name(String name) {
        Assert.isTrue(RuleUtils.isValidName(name), "RuleSet name [" + name + "] not valid. It must conform to ["
                + RuleUtils.NAME_REGEX + "]");
        this.name = name;
        return this;
    }

    public RuleSetBuilder description(String description) {
        this.description = description;
        return this;
    }

    /**
     * PreCondition(Optional) Condition to be met before the execution of the RuleSet.
     *
     * @param preCondition pre-check before execution of the RuleSet.
     * @return this for fluency.
     */
    public RuleSetBuilder pre(Condition preCondition) {
        Assert.notNull(preCondition, "preCondition cannot be null.");
        this.preCondition = this.preCondition == null ? preCondition : preCondition.and(this.preCondition);
        return this;
    }

    public RuleSetBuilder rule(Rule rule) {
        Assert.notNull(rule, "rule cannot be null");
        getRules().add(rule);
        return this;
    }

    public RuleSetBuilder rule(int index, Rule rule) {
        Assert.notNull(rule, "rule cannot be null");
        Assert.isTrue(index >= 0, "index must be >= 0");
        getRules().add(index, rule);
        return this;
    }

    public RuleSetBuilder rules(Rule...rules) {
        Assert.notNullArray(rules, "rules cannot be null.");
        Arrays.stream(rules).forEach(this::rule);
        return this;
    }

    public RuleSetBuilder rules(int index, Rule...rules) {
        Assert.notNullArray(rules, "rules cannot be null.");

        for (int i = rules.length - 1; i >= 0; i--) {
            rule(index, rules[i]);
        }

        return this;
    }

    public int size() {
        return ruleSetItems.size();
    }

    protected LinkedList<Rule> getRules() {
        return ruleSetItems;
    }

    /**
     * Condition that determines when execution should stop.
     *
     * @param condition stopping condition.
     * @return this for fluency.
     */
    public RuleSetBuilder stop(Condition condition) {
        this.stopCondition = condition;
        return this;
    }

    public RuleSetBuilder remove(int index) {
        this.ruleSetItems.remove(index);
        return this;
    }

    public RuleSetBuilder remove(Runnable runnable) {
        this.ruleSetItems.remove(runnable);
        return this;
    }

    public RuleSetDefinition buildRuleSetDefinition() {
        List<RuleDefinition> definitions = new ArrayList<>(getRules().size());

        getRules().stream().forEach(r -> {
            definitions.add(r.getDefinition());
        });

        RuleSetDefinition result = new RuleSetDefinition(getName(), getDescription(), SourceDefinition.create(),
                getPreCondition() != null ? getPreCondition().getDefinition() : null,
                getStopCondition() != null ? getStopCondition().getDefinition() : null,
                definitions.toArray(new RuleDefinition[definitions.size()]));

        return result;
    }

    public RuleSet build() {
        return new RulingFamily(buildRuleSetDefinition(),
                getPreCondition(), getStopCondition(),
                getRules().toArray(new Rule[getRules().size()]));
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Condition getPreCondition() {
        return preCondition;
    }

    public Condition getStopCondition() {
        return stopCondition;
    }

    @Override
    public String toString() {
        return "RuleSetBuilder{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", ruleSetItems=" + ruleSetItems +
                ", preCondition=" + preCondition +
                ", stopCondition=" + stopCondition +
                '}';
    }

    private static Condition all() {
        return Condition.builder().with((RuleContext ruleContext) -> {
                RuleSet rules = getRuleSet(ruleContext);
                boolean result = true;

                for (Rule rule : rules) {
                    if (!rule.isTrue(ruleContext)) {
                        result = false;
                        break;
                    }
                }

                return result;
            })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();
    }

    private static Condition any() {
        return Condition.builder().with((RuleContext ruleContext) -> {
                    RuleSet rules = getRuleSet(ruleContext);
                    boolean result = false;

                    for (Rule rule : rules) {
                        if (rule.isTrue(ruleContext)) {
                            result = true;
                            break;
                        }
                    }

                    return result;
                })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();
    }

    private static Condition none() {
        return Condition.builder().with((RuleContext ruleContext) -> {
                    RuleSet rules = getRuleSet(ruleContext);
                    int count = 0;

                    for (Rule rule : rules) {
                        if (rule.isTrue(ruleContext)) {
                            count++;
                            break;
                        }
                    }

                    return count == 0;
                })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();
    }

    private static Condition onlyOne() {
        return Condition.builder().with((RuleContext ruleContext) -> {
                    RuleSet rules = getRuleSet(ruleContext);
                    int count = 0;

                    for (Rule rule : rules) {
                        if (rule.isTrue(ruleContext)) {
                            count++;
                            break;
                        }
                    }

                    return count == 1;
                })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();
    }

    private static RuleSet getRuleSet(RuleContext ruleContext) {
        Binding<RuleSet> ruleSetBinding = ruleContext.getBindings().getBinding(ReservedBindings.RULE_SET.getName());

        if (ruleSetBinding == null || ruleSetBinding.getValue() == null || !(ruleSetBinding.getValue() instanceof RuleSet)) {
            throw new UnrulyException("Illegal RuleSet State [" + ReservedBindings.RULE_SET.getName() + "] not defined.");
        }

        return ruleSetBinding.getValue();
    }
}
