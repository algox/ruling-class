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

package org.rulii.trace;

import org.rulii.lang.Runnable;
import org.rulii.lang.action.Action;
import org.rulii.lang.condition.Condition;
import org.rulii.lang.function.Function;
import org.rulii.rule.Rule;
import org.rulii.ruleset.RuleSet;

public interface ExecutionListener {

    @SuppressWarnings("unchecked")
    default <T extends Runnable<?>> void onEvent(ExecutionEvent<T> event) {
        if (event.getData() == null) return;

        if (event.getData() instanceof Action) onAction((ExecutionEvent<Action>) event);
        else if (event.getData() instanceof Condition) onCondition((ExecutionEvent<Condition>) event);
        else if (event.getData() instanceof RuleSet) onRuleSet((ExecutionEvent<RuleSet>) event);
        else if (event.getData() instanceof Rule) onRule((ExecutionEvent<Rule>) event);
        else if (event.getData() instanceof Function) onFunction((ExecutionEvent<Function<?>>) event);
    }

    default void onAction(ExecutionEvent<Action> event) {

    }

    default void onCondition(ExecutionEvent<Condition> event) {

    }

    default void onRuleSet(ExecutionEvent<RuleSet> event) {

    }

    default void onRule(ExecutionEvent<Rule> event) {

    }

    default void onFunction(ExecutionEvent<Function<?>> event) {

    }
}
