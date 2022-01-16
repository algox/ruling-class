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
import org.algorithmx.rulii.bind.BindingDeclaration;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.action.ActionBuilder;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.model.Definition;
import org.algorithmx.rulii.core.model.DefinitionAware;
import org.algorithmx.rulii.core.rule.Rule;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.RuleUtils;

import java.util.*;
import java.util.stream.Collectors;

public class RuleSetBuilder {

    private String name;
    private String description;
    private final LinkedList<Runnable> ruleSetItems = new LinkedList<>();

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

    public RuleSetBuilder run(Runnable runnable) {
        Assert.notNull(runnable, "runnable cannot be null");
        getRuleSetItems().add(runnable);
        return this;
    }

    public RuleSetBuilder run(int index, Runnable runnable) {
        Assert.notNull(runnable, "runnable cannot be null");
        Assert.isTrue(index >= 0, "index must be >= 0");
        getRuleSetItems().add(index, runnable);
        return this;
    }

    public RuleSetBuilder run(Collection<Runnable> runnables) {
        Assert.notNull(runnables, "runnables cannot be null");

        getRuleSetItems().addAll(runnables.stream()
                .filter(r -> r!=null)
                .collect(Collectors.toList()));

        return this;
    }

    public RuleSetBuilder run(int index, Collection<Runnable> runnables) {
        Assert.notNull(runnables, "runnables cannot be null");
        Assert.isTrue(index >= 0, "index must be >= 0");

        getRuleSetItems().addAll(index, runnables.stream()
                .filter(r -> r!=null)
                .collect(Collectors.toList()));

        return this;
    }

    public RuleSetBuilder run(Runnable...runnables) {
        Assert.notNull(runnables, "runnables cannot be null");
        run(Arrays.asList(runnables));
        return this;
    }

    public RuleSetBuilder run(int index, Runnable...runnables) {
        Assert.notNull(runnables, "runnables cannot be null");
        Assert.isTrue(index >= 0, "index must be >= 0");
        run(index, Arrays.asList(runnables));
        return this;
    }

    public RuleSetBuilder rule(Rule rule) {
        Assert.notNull(rule, "rule cannot be null");
        run(rule);
        return this;
    }

    public RuleSetBuilder rule(int index, Rule rule) {
        Assert.notNull(rule, "rule cannot be null");
        Assert.isTrue(index >= 0, "index must be >= 0");
        run(index, rule);
        return this;
    }

    public RuleSetBuilder rules(Rule...rules) {
        Assert.notNull(rules, "rules cannot be null");
        run(Arrays.asList(rules));
        return this;
    }

    public RuleSetBuilder rules(int index, Rule...rules) {
        Assert.notNull(rules, "rules cannot be null");
        Assert.isTrue(index >= 0, "index must be >= 0");
        run(Arrays.asList(rules));
        return this;
    }

    public RuleSetBuilder rules(Collection<Rule> rules) {
        Assert.notNull(rules, "rules cannot be null");
        run(new ArrayList<>(rules));
        return this;
    }

    public RuleSetBuilder rules(int index, Collection<Rule> rules) {
        Assert.notNull(rules, "rules cannot be null");
        Assert.isTrue(index >= 0, "index must be >= 0");
        run(index, new ArrayList<>(rules));
        return this;
    }

    public RuleSetBuilder rules(RuleSet rules) {
        Assert.notNull(rules, "rules");
        run(rules);
        return this;
    }

    public RuleSetBuilder rules(int index, RuleSet rules) {
        Assert.notNull(rules, "rules");
        run(index, rules);
        return this;
    }

    public RuleSetBuilder bind(Binding binding) {
        Assert.notNull("binding", "binding cannot be null.");

        Action bindingAction = ActionBuilder.with((RuleContext ctx) -> {
            ctx.getBindings().bind(binding);
        })
                .param(0)
                    .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
        .build();

        run(bindingAction);

        return this;
    }

    public RuleSetBuilder bind(BindingDeclaration...bindings) {
        Assert.notNull("binding", "bindings cannot be null.");

        Action bindingAction = ActionBuilder.with((RuleContext ctx) -> {
                    ctx.getBindings().bind(bindings);
                })
                .param(0)
                .matchUsing(MatchByTypeMatchingStrategy.class)
                .build()
                .build();

        run(bindingAction);

        return this;
    }

    public RuleSetBuilder iff(Condition condition) {
        RuleSetBuilder result = RuleSetBuilder.with("anon-iff")
                .preCondition(condition);
        return result;
    }

    public int size() {
        return ruleSetItems.size();
    }

    protected LinkedList<Runnable> getRuleSetItems() {
        return ruleSetItems;
    }

    /**
     * PreCondition(Optional) Condition to be met before the execution of the RuleSet.
     *
     * @param preCondition pre-check before execution of the RuleSet.
     * @return this for fluency.
     */
    public RuleSetBuilder preCondition(Condition preCondition) {
        this.preCondition = preCondition;
        return this;
    }

    /**
     * Condition that determines when execution should stop.
     *
     * @param condition stopping condition.
     * @return this for fluency.
     */
    public RuleSetBuilder stopWhen(Condition condition) {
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
        List<Definition> definitions = new ArrayList<>(getRuleSetItems().size());

        getRuleSetItems().stream().forEach(r -> {
            if (r instanceof DefinitionAware) {
                definitions.add(((DefinitionAware) r).getDefinition());
            }
        });

        RuleSetDefinition result = new RuleSetDefinition(getName(), getDescription(),
                getPreCondition() != null ? getPreCondition().getDefinition() : null,
                getStopCondition() != null ? getStopCondition().getDefinition() : null,
                definitions.toArray(new Definition[definitions.size()]));

        return result;
    }

    public RuleSet build() {
        return new RulingFamily(buildRuleSetDefinition(),
                getPreCondition(), getStopCondition(),
                getRuleSetItems().toArray(new Runnable[getRuleSetItems().size()]));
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
}
