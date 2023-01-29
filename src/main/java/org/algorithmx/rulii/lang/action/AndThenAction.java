/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2023, Algorithmx Inc.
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
package org.algorithmx.rulii.lang.action;

import org.algorithmx.rulii.lang.condition.Condition;
import org.algorithmx.rulii.lib.spring.util.Assert;

/**
 * Chained Actions. Action is to be fired if the condition is met.
 *
 * @author Max Arulananthan
 * @since 1.0
 * @see Action
 */
public class AndThenAction {

    private final Condition condition;
    private final Action action;

    public AndThenAction(Condition condition, Action action) {
        super();
        Assert.notNull(action, "action cannot be null.");
        this.condition = condition;
        this.action = action;
    }

    public Condition getCondition() {
        return condition;
    }

    public Action getAction() {
        return action;
    }

    @Override
    public String toString() {
        return "AndThenAction{" +
                "condition=" + condition +
                ", action=" + action +
                '}';
    }
}
