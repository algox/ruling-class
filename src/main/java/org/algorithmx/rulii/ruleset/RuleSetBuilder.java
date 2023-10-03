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

package org.algorithmx.rulii.ruleset;

import org.algorithmx.rulii.lang.action.Action;
import org.algorithmx.rulii.lang.condition.Condition;
import org.algorithmx.rulii.model.SourceDefinition;
import org.algorithmx.rulii.rule.Rule;
import org.algorithmx.rulii.rule.RuleDefinition;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.RuleUtils;

import java.util.*;

public class RuleSetBuilder {

    private String name;
    private String description = null;
    private RuleSetExecutionOrderStrategy executionOrderStrategy = RuleSetExecutionOrderStrategy.ADD_ORDER;
    private Condition preCondition = null;
    private Condition stopCondition = null;
    private Action preAction = null;
    private Action postAction = null;
    private final LinkedList<Rule> ruleSetItems = new LinkedList<>();

    RuleSetBuilder(String name) {
        super();
        name(name);
    }

    RuleSetBuilder(String name, String description) {
        super();
        name(name);
        description(description);
    }

    RuleSetBuilder(RuleSet rules) {
        super();
        Assert.notNull(rules, "rules cannot be null.");
        name(rules.getName());
        description(rules.getDescription());
        if (rules.getPreCondition() != null) preCondition(rules.getPreCondition());
        if (rules.getStopCondition() != null) stopCondition(rules.getStopCondition());
        if (rules.getPreAction() != null) preAction(rules.getPreAction());
        if (rules.getPostAction() != null) postAction(rules.getPostAction());
        this.rules(rules.getRules());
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

    public RuleSetBuilder executionOrderStrategy(RuleSetExecutionOrderStrategy executionOrderStrategy) {
        Assert.notNull(executionOrderStrategy, "executionOrderStrategy cannot be null.");
        this.executionOrderStrategy = executionOrderStrategy;
        return this;
    }
    /**
     * PreCondition(Optional) Condition to be met before the execution of the RuleSet.
     *
     * @param preCondition pre-check before execution of the RuleSet.
     * @return this for fluency.
     */
    public RuleSetBuilder preCondition(Condition preCondition) {
        Assert.notNull(preCondition, "preCondition cannot be null.");
        this.preCondition = preCondition;
        return this;
    }

    /**
     * Condition that determines when execution should stop.
     *
     * @param condition stopping condition.
     * @return this for fluency.
     */
    public RuleSetBuilder stopCondition(Condition condition) {
        Assert.notNull(condition, "stopCondition cannot be null.");
        this.stopCondition = condition;
        return this;
    }

    /**
     * PreAction(Optional) Action to be executed before the execution of the RuleSet.
     *
     * @param preAction pre-action before execution of the RuleSet.
     * @return this for fluency.
     */
    public RuleSetBuilder preAction(Action preAction) {
        Assert.notNull(preAction, "preAction cannot be null.");
        this.preAction = preAction;
        return this;
    }

    /**
     * PostAction(Optional) Action to be executed after the execution of the RuleSet.
     *
     * @param postAction post-action before execution of the RuleSet.
     * @return this for fluency.
     */
    public RuleSetBuilder postAction(Action postAction) {
        Assert.notNull(postAction, "postAction cannot be null.");
        this.postAction = postAction;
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
        Arrays
                .stream(rules)
                .filter(r -> r != null)
                .forEach(this::rule);
        return this;
    }

    public RuleSetBuilder rules(Collection<Rule> rules) {
        Assert.notNull(rules, "rules cannot be null.");
        rules
                .stream()
                .filter(r -> r != null)
                .forEach(this::rule);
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

    public RuleSetBuilder remove(int index) {
        this.ruleSetItems.remove(index);
        return this;
    }

    public RuleSetBuilder remove(Rule rule) {
        this.ruleSetItems.remove(rule);
        return this;
    }

    public RuleSetDefinition buildRuleSetDefinition() {
        List<RuleDefinition> definitions = new ArrayList<>(getRules().size());

        getRules().stream().forEach(r -> {
            definitions.add(r.getDefinition());
        });

        RuleSetDefinition result = new RuleSetDefinition(getName(), getDescription(), SourceDefinition.build(),
                getPreCondition() != null ? getPreCondition().getDefinition() : null,
                getStopCondition() != null ? getStopCondition().getDefinition() : null,
                definitions.toArray(new RuleDefinition[definitions.size()]));

        return result;
    }

    public RuleSet build() {
        return new RulingFamily(buildRuleSetDefinition(), getExecutionOrderStrategy(),
                getPreCondition(), getStopCondition(), getPreAction(), getPostAction(),
                getRules());
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public RuleSetExecutionOrderStrategy getExecutionOrderStrategy() {
        return executionOrderStrategy;
    }

    public Condition getPreCondition() {
        return preCondition;
    }

    public Condition getStopCondition() {
        return stopCondition;
    }

    public Action getPreAction() {
        return preAction;
    }

    public Action getPostAction() {
        return postAction;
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
}
