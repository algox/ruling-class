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

package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.lib.spring.util.Assert;

public class DefaultRunnableRuleStream implements RunnableRuleStream<Void> {

    private final String name;
    private final String description;
    private final Action preAction;
    private final Condition preCondition;
    private final Action postRunnableAction;
    private final Action postAction;
    private final boolean requiresScope;
    private final Runnable[] items;

    public DefaultRunnableRuleStream(String name,
                                     String description,
                                     Action preAction,
                                     Condition preCondition,
                                     Action postRunnableAction,
                                     Action postAction,
                                     boolean requiresScope,
                                     Runnable[] items) {
        super();
        Assert.notNull(name, "name cannot be null.");
        this.name = name;
        this.description = description;
        this.preAction = preAction;
        this.preCondition = preCondition;
        this.postRunnableAction = postRunnableAction;
        this.postAction = postAction;
        this.requiresScope = requiresScope;
        this.items = items != null ? items : new Runnable[0];
    }

    @Override
    public Condition getPreCondition() {
        return preCondition;
    }

    @Override
    public Action getPostRunnableAction() {
        return postRunnableAction;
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
    public boolean requiresScope() {
        return requiresScope;
    }

    @Override
    public Runnable[] getItems() {
        return items;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }
}
