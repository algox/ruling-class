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

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.bind.PromiscuousBinder;
import org.algorithmx.rulii.bind.ReservedBindings;
import org.algorithmx.rulii.lang.action.Action;
import org.algorithmx.rulii.log.Logger;
import org.algorithmx.rulii.log.LoggerFactory;
import org.algorithmx.rulii.model.UnrulyException;
import org.algorithmx.rulii.lang.condition.Condition;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.rule.Rule;
import org.algorithmx.rulii.rule.RuleResult;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.rule.RulingClass;
import org.algorithmx.rulii.util.RuleUtils;

import java.util.*;

/**
 * Default implementation of the RuleSet.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class RulingFamily implements RuleSet {

    private static final Logger logger = LoggerFactory.getLogger(RulingFamily.class);

    private final RuleSetDefinition ruleSetDefinition;
    private RuleSetExecutionOrderStrategy executionOrderStrategy;
    private final Condition preCondition;
    private final Action preAction;
    private final Action postAction;
    private final List<Rule> rules = new LinkedList<>();
    private final Condition stopCondition;
    private final String description;

    public RulingFamily(RuleSetDefinition ruleSetDefinition,
                        RuleSetExecutionOrderStrategy executionOrderStrategy,
                        Condition preCondition,
                        Condition stopCondition,
                        Action preAction,
                        Action postAction,
                        Collection<Rule> rules) {
        super();
        Assert.notNull(ruleSetDefinition, "ruleSetDefinition cannot be null");
        this.ruleSetDefinition = ruleSetDefinition;
        this.executionOrderStrategy = executionOrderStrategy != null ? executionOrderStrategy : RuleSetExecutionOrderStrategy.ADD_ORDER;
        this.rules.addAll(rules);
        this.preCondition = preCondition;
        this.stopCondition = stopCondition;
        this.preAction = preAction;
        this.postAction = postAction;
        this.description = ruleSetDefinition.getDescription() != null ? ruleSetDefinition.getDescription() :
                "ruleSet(name = " + getName() + ", size = " + size() + ")";
    }

    @Override
    public RuleSetResult run(RuleContext ruleContext) throws UnrulyException {
        Assert.notNull(ruleContext, "context cannot be null");

        // RuleSet Start Event
        ruleContext.getEventProcessor().firePreEvent(this);

        RuleSetResult result = new RuleSetResult();
        // Create a new Scope for the RuleSet to use
        Bindings ruleSetScope = createRuleSetScope(ruleContext, result);
        logger.debug("RuleSet [" + getName() + "] Execution. Scope created.");

        try {
            // Run the PreCondition if there is one.
            boolean preConditionCheck = true;

            if (getPreCondition() != null) preConditionCheck = getPreCondition().run(ruleContext);
            result.setPreConditionCheck(preConditionCheck);

            // RuleSet did not pass the precondition; Do not execute the rules.
            if (!preConditionCheck) {
                logger.debug("RuleSet [" + getName() + "] pre-condition check failed. RuleSet is skipped.");
                return result;
            }
            // Run the PreAction before executing the Rules
            if (preAction != null) {
                preAction.run(ruleContext);
                logger.debug("RuleSet [" + getName() + "] pre-action [" + preAction.getName() + "] is executed.");
            }

            // Execute the rules/actions in order; STOP if the stopCondition is met.
            for (Rule rule : getRules()) {
                // Run the rule/action
                RuleResult executionResult = rule.run(ruleContext);
                result.add(executionResult);

                // Check to see if we need to stop the execution?
                if (getStopCondition() != null) {
                    boolean isStop = getStopCondition().run(ruleContext);
                    if (isStop) break;
                }
            }

            // Run the PostAction after executing the Rules
            if (postAction != null) {
                postAction.run(ruleContext);
                logger.debug("RuleSet [" + getName() + "] post-action [" + preAction.getName() + "] is executed.");
            }
            // RuleSet Start Event
            ruleContext.getEventProcessor().firePostEvent(this, result);
        } catch (UnrulyException e) {
            if (!e.isFilled()) e.fillStack(ruleContext.getExecutionContext().getStackTrace());
            logger.error("RuleSet [" + getName() + "] execution caused an error.", e);
            throw e;
        } finally {
            removeRuleSetScope(ruleContext, ruleSetScope);
            logger.debug("RuleSet [" + getName() + "] Executed. Scope cleared.");
        }

        return result;
    }

    protected Bindings createRuleSetScope(RuleContext ruleContext, RuleSetResult ruleResultSet) {
        Bindings result = ruleContext.getBindings().addScope(getName() + "-scope");

        if (!(ruleContext.getBindings().getCurrentScope() instanceof PromiscuousBinder)) {
            throw new UnrulyException("IllegalState CurrentScope not PromiscuousBinder");
        }

        ((PromiscuousBinder) (ruleContext.getBindings().getCurrentScope()))
                .promiscuousBind(Binding.builder().with(ReservedBindings.RULE_SET.getName()).type(RuleSet.class).value(this).build());

        ((PromiscuousBinder) (ruleContext.getBindings().getCurrentScope()))
                .promiscuousBind(Binding.builder().with(ReservedBindings.RULE_SET_RESULT.getName()).type(RuleSetResult.class).value(ruleResultSet).build());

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
    public RuleSetExecutionOrderStrategy getExecutionOrderStrategy() {
        return executionOrderStrategy;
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
        return description;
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
    public Action getPreAction() {
        return preAction;
    }

    @Override
    public Action getPostAction() {
        return postAction;
    }

    @Override
    public Rule get(int index) {
        return rules.get(index);
    }

    @Override
    public int size() {
        return getRules().size();
    }

    @Override
    public Iterator<Rule> iterator() {
        return getRules().iterator();
    }

    @Override
    public Collection<Rule> getRules() {
        List<Rule> result = new LinkedList<>(rules);
        getExecutionOrderStrategy().order(result);
        return result;
    }

    public String prettyPrint() {
        StringBuilder result = new StringBuilder();

        result.append("RuleSet : " + getName());
        result.append(System.lineSeparator());
        result.append(RuleUtils.TAB);
        if (getPreCondition() != null) result.append("pre : " + getPreCondition().getDescription());
        result.append(System.lineSeparator());
        result.append(RuleUtils.TAB);
        if (getStopCondition() != null) result.append("stop : " + getStopCondition().getDescription());
        result.append(System.lineSeparator());
        result.append(RuleUtils.TAB);
        result.append("Rules");
        result.append(System.lineSeparator());
        for (Rule rule : getRules()) {
            result.append(RuleUtils.TAB);
            result.append(RuleUtils.TAB);
            result.append(rule.getDescription());
            result.append(System.lineSeparator());
        }
        return result.toString();
    }

    @Override
    public String toString() {
        return prettyPrint();
    }
}
