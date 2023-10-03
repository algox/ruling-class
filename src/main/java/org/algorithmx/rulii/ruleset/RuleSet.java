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
import org.algorithmx.rulii.model.Identifiable;
import org.algorithmx.rulii.model.Runnable;
import org.algorithmx.rulii.model.UnrulyException;
import org.algorithmx.rulii.lang.condition.Condition;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.model.Definable;
import org.algorithmx.rulii.rule.Rule;

import java.util.Collection;

/**
 * RuleSet is a logical grouping of Rules.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public interface RuleSet extends Runnable<RuleSetResult>, Identifiable, Iterable<Rule>, Definable<RuleSetDefinition> {

    static RuleSetBuilderBuilder builder() {
        return RuleSetBuilderBuilder.getInstance();
    }

    RuleSetResult run(RuleContext context) throws UnrulyException;

    /**
     * Ruleset name.
     *
     * @return name.
     */
    String getName();

    /**
     * RuleSet description.
     *
     * @return description.
     */
    String getDescription();

    RuleSetExecutionOrderStrategy getExecutionOrderStrategy();

    /**
     * Returns the Condition (if one exists) to be met before the execution of the Rules.
     *
     * @return pre-check before execution of the Rules.
     */
    Condition getPreCondition();

    Action getPreAction();

    Action getPostAction();

    /**
     * Returns the Condition that determines when execution should stop.
     *
     * @return stopping condition.
     */
    Condition getStopCondition();

    @Override
    RuleSetDefinition getDefinition();

    /**
     * Size of this RuleSet (ie. number of Rules in this RuleSet)
     *
     * @return number of Rules in this RuleSet.
     */
    int size();

    Rule get(String name);

    Rule get(int index);

    Collection<Rule> getRules();

    default boolean isEmpty() {
        return getRules() == null || getRules().size() == 0;
    }

}

