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
package org.algorithmx.rulii.rule;

import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.log.Logger;
import org.algorithmx.rulii.log.LoggerFactory;
import org.algorithmx.rulii.model.UnrulyException;
import org.algorithmx.rulii.lang.action.Action;
import org.algorithmx.rulii.lang.condition.Condition;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.registry.DefaultRuleRegistry;

import java.util.Collections;
import java.util.List;

/**
 * Default Rule Implementation (implements Identifiable).
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class RulingClass<T> implements Rule<T> {

    private static final Logger logger = LoggerFactory.getLogger(RulingClass.class);

    private final RuleDefinition ruleDefinition;
    private final Condition preCondition;
    private final Condition condition;
    private final List<Action> actions;
    private final Action otherwiseAction;
    private final T target;
    private final String description;

    /**
     * Rule defined with all the given properties.
     *
     * @param ruleDefinition meta information.
     * @param target target Rule class.
     * @param preCondition pre-condition.
     * @param condition given condition.
     * @param thenActions all the Then actions.
     * @param otherwiseAction the Otherwise action (optional);
     */
    RulingClass(RuleDefinition ruleDefinition, T target, Condition preCondition, Condition condition,
                List<Action> thenActions, Action otherwiseAction) {
        super();
        Assert.notNull(ruleDefinition, "ruleDefinition cannot be null");
        this.ruleDefinition = ruleDefinition;
        this.target = target;
        this.preCondition = preCondition;
        this.condition = condition;
        // Then actions (optional)
        this.actions = thenActions != null ? Collections.unmodifiableList(thenActions) : Collections.emptyList();
        // Otherwise action (Optional)
        this.otherwiseAction = otherwiseAction;
        this.description = createDescription(ruleDefinition);
    }

    @Override
    public RuleResult run(RuleContext ruleContext) throws UnrulyException {
        Assert.notNull(ruleContext, "context cannot be null");

        // Rule Start Event
        ruleContext.getEventProcessor().firePreEvent(this);
        Bindings ruleScope = ruleContext.getBindings().addScope(getName() + "-scope");
        logger.debug("Rule [" + getName() + "] Execution. Scope created.");

        try {
            boolean preConditionCheck = true;

            // Check the Pre-Condition
            if (getPreCondition() != null) preConditionCheck = getPreCondition().run(ruleContext);
            // We did not pass the Pre-Condition
            if (!preConditionCheck) {
                logger.debug("Rule [" + getName() + "] pre-condition check failed. Rule is skipped.");
                return new RuleResult(getName(), RuleExecutionStatus.SKIPPED);
            }

            // Check the given condition
            boolean conditionCheck = getCondition() != null ? getCondition().run(ruleContext) : true;

            // The Condition passed
            if (conditionCheck) {
                logger.debug("Rule [" + getName() + "] given condition passed. Actions to be executed.");
                // Execute associated Actions.
                for (Action action : getActions()) {
                    action.run(ruleContext);
                    logger.debug("Rule [" + getName() + "] Action [" + action.getName() + "] executed.");
                }
            } else {
                logger.debug("Rule [" + getName() + "] given condition has failed.");
                // Execute otherwise Action.
                if (getOtherwiseAction() != null) {
                    getOtherwiseAction().run(ruleContext);
                    logger.debug("Rule [" + getName()
                            + "] Otherwise Action [" + getOtherwiseAction().getName() + "] executed.");
                }
            }

            RuleResult result = new RuleResult(getName(), conditionCheck ? RuleExecutionStatus.PASS : RuleExecutionStatus.FAIL);
            // Rule End Event
            ruleContext.getEventProcessor().firePostEvent(this, result);
            return result;
        } catch (UnrulyException e) {
            if (!e.isFilled()) e.fillStack(ruleContext.getExecutionContext().getStackTrace());
            logger.error("Rule [" + getName() + "] execution caused an error.", e);
            throw e;
        } finally {
            ruleContext.getBindings().removeScope(ruleScope);
            logger.debug("Rule [" + getName() + "] Executed. Scope cleared.");
        }

    }

    @Override
    public Condition getPreCondition() {
        return preCondition;
    }

    @Override
    public Condition getCondition() {
        return condition;
    }

    @Override
    public RuleDefinition getDefinition() {
        return ruleDefinition;
    }

    @Override
    public String getName() {
        return ruleDefinition.getName();
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public T getTarget() {
        return target;
    }

    @Override
    public Action[] getActions() {
        return actions.toArray(new Action[actions.size()]);
    }

    @Override
    public Action getOtherwiseAction() {
        return otherwiseAction;
    }

    @Override
    public String toString() {
        return getDescription();
    }

    protected static String createDescription(RuleDefinition ruleDefinition) {
        if (ruleDefinition.getDescription() != null) return ruleDefinition.getDescription();

        StringBuilder result = new StringBuilder("rule(name = " + ruleDefinition.getName());
        if (!ruleDefinition.isInline()) result.append(", class = " + ruleDefinition.getRuleClass().getSimpleName());
        result.append(")");
        return result.toString();
    }
}
