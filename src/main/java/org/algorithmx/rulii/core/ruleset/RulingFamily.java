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
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.bind.PromiscuousBinder;
import org.algorithmx.rulii.bind.ReservedBindings;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.rule.Rule;
import org.algorithmx.rulii.core.rule.RuleResult;
import org.algorithmx.rulii.event.EventType;
import org.algorithmx.rulii.event.ExecutionEvent;
import org.algorithmx.rulii.event.RuleSetExecution;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.RuleUtils;

import java.util.Arrays;
import java.util.Iterator;

/**
 * Default implementation of the RuleSet.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class RulingFamily implements RuleSet {

    private final RuleSetDefinition ruleSetDefinition;
    private final Condition preCondition;
    private final Rule[] rules;
    private final Condition stopCondition;

    public RulingFamily(RuleSetDefinition ruleSetDefinition,
                        Condition preCondition,
                        Condition stopCondition,
                        Rule...rules) {
        super();
        Assert.notNull(ruleSetDefinition, "ruleSetDefinition cannot be null");
        this.ruleSetDefinition = ruleSetDefinition;
        this.rules = rules != null ? rules : new Rule[0];
        this.preCondition = preCondition;
        this.stopCondition = stopCondition;
    }

    @Override
    public RuleSetResult run(RuleContext context) throws UnrulyException {
        Assert.notNull(context, "context cannot be null");

        RuleSetResult result = new RuleSetResult();
        // Create a new Scope for the RuleSet to use
        Bindings ruleSetScope = createRuleSetScope(context, result);

        // RuleSet Start Event
        context.getEventProcessor().fireListeners(createEvent(EventType.RULE_SET_START, null));

        // Run the PreCondition if there is one.
        boolean preConditionCheck = processCondition(context, getPreCondition(), EventType.RULE_SET_PRE_CONDITION_START,
                EventType.RULE_SET_PRE_CONDITION_END);
        result.setPreConditionCheck(preConditionCheck);

        // RuleSet did not pass the precondition; Do not execute the rules.
        if (!preConditionCheck) return result;

        try {
            // Execute the rules/actions in order; STOP if the stopCondition is met.
            for (Rule rule : getRules()) {
                // Run the rule/action
                RuleResult executionResult = rule.run(context);
                result.add(executionResult);

                // Check to see if we need to stop the execution?
                if (getStopCondition() != null && processCondition(context, getStopCondition(),
                        EventType.RULE_SET_STOP_CONDITION_START, EventType.RULE_SET_STOP_CONDITION_END)) {
                    break;
                }
            }
        } finally {
            removeRuleSetScope(context, ruleSetScope);
            // RuleSet End Event
            context.getEventProcessor().fireListeners(createEvent(EventType.RULE_SET_END, null));
        }

        return result;
    }

    protected boolean processCondition(RuleContext context, Condition condition, EventType startEventType, EventType endEventType) {

        // Check Condition exists
        if (condition == null) return true;

        // Fire the event
        context.getEventProcessor().fireListeners(createEvent(startEventType, condition));

        try {
            // Check the condition
            return condition.isTrue(context);
        } finally {
            // Fire the end event
            context.getEventProcessor().fireListeners(createEvent(endEventType, condition));
        }
    }

    protected ExecutionEvent<RuleSetExecution> createEvent(EventType eventType, Object executingElement) {
        RuleSetExecution ruleExecution = new RuleSetExecution( this, executingElement);
        return new ExecutionEvent<>(eventType, ruleExecution);
    }

    protected Bindings createRuleSetScope(RuleContext ruleContext, RuleSetResult ruleResultSet) {
        Bindings result = ruleContext.getBindings().addScope(getName() + "-scope");

        if (!(ruleContext.getBindings().getCurrentScope() instanceof PromiscuousBinder)) {
            throw new UnrulyException("IllegalState CurrentScope not PromiscuousBinder");
        }

        ((PromiscuousBinder) (ruleContext.getBindings().getCurrentScope()))
                .promiscuousBind(Binding.builder().with(ReservedBindings.RULE_SET.getName()).type(RuleSet.class).value(this).build());

        ((PromiscuousBinder) (ruleContext.getBindings().getCurrentScope()))
                .promiscuousBind(Binding.builder().with(ReservedBindings.RULE_STREAM_RESULT.getName()).type(RuleSetResult.class).value(ruleResultSet).build());

        return result;
    }

    protected void removeRuleSetScope(RuleContext context, Bindings target) {
        context.getBindings().removeScope(target);
    }

    @Override
    public RuleSetDefinition getDefinition() {
        return ruleSetDefinition;
    }

    @Override
    public Rule get(String name) {
        Assert.notNull(name, "name cannot be null.");
        Rule result = null;

        for (Rule item : getRules()) {
            if (name.equals(item.getName())) {
                result = item;
                break;
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return getDefinition().getName();
    }

    @Override
    public String getDescription() {
        return getDefinition().getDescription();
    }

    @Override
    public Condition getPreCondition() {
        return preCondition;
    }

    @Override
    public Condition getStopCondition() {
        return stopCondition;
    }

    @Override
    public int size() {
        return getRules().length;
    }

    @Override
    public Iterator<Rule> iterator() {
        return Arrays.stream(getRules()).iterator();
    }

    @Override
    public Rule[] getRules() {
        return rules;
    }

    @Override
    public String getSignature() {
        return "ruleSet(name = " + getName() + ")";
    }

    public String prettyPrint() {
        StringBuilder result = new StringBuilder();

        result.append("RuleSet : " + getName());
        result.append(System.lineSeparator());
        result.append(RuleUtils.TAB);
        if (getPreCondition() != null) result.append("pre : " + getPreCondition().getSignature());
        result.append(System.lineSeparator());
        result.append(RuleUtils.TAB);
        if (getStopCondition() != null) result.append("stop : " + getStopCondition().getSignature());
        result.append(System.lineSeparator());
        result.append(RuleUtils.TAB);
        result.append("Rules");
        result.append(System.lineSeparator());
        for (Rule rule : getRules()) {
            result.append(RuleUtils.TAB);
            result.append(RuleUtils.TAB);
            result.append(rule.getSignature());
            result.append(System.lineSeparator());
        }
        return result.toString();
    }

    @Override
    public String toString() {
        return prettyPrint();
    }
}
