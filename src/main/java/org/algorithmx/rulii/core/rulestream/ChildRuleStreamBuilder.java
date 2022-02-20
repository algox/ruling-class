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

import java.util.LinkedList;
import java.util.List;

public abstract class ChildRuleStreamBuilder<P extends RuleStreamBuilder, T extends ChildRuleStreamBuilder<P, ?>> extends AbstractRuleStreamBuilder<T> {

    private final P parent;
    private final List<RunnableRuleStream> children = new LinkedList<>();

    protected ChildRuleStreamBuilder(P parent) {
        super();
        Assert.notNull(parent, "parent cannot be null.");
        this.parent = parent;
    }

    public P getParent() {
        return parent;
    }

    protected P end() {
        getParent().run(build());
        return getParent();
    }

    protected abstract String getName();

    protected abstract String getDescription();

    protected Action getPreAction() {
        return null;
    }

    protected Condition getPreCondition() {
        return null;
    }

    protected Action getPostRunnableAction() {
        return null;
    }

    protected Action getPostAction() {
        return null;
    }

    protected boolean requiresScope() {
        return false;
    }

    public void addChild(int index, RunnableRuleStream child) {
        Assert.notNull(child, "child cannot be null.");
        Assert.isTrue(index >= 0, "index must be >= 0.");
        this.children.add(index, child);
    }

    public void addChild(RunnableRuleStream child) {
        Assert.notNull(child, "child cannot be null.");
        this.children.add(child);
    }

    protected RunnableRuleStream[] getChildren() {
        return children.toArray(new RunnableRuleStream[children.size()]);
    }

    protected RunnableRuleStream<Void> build(String name, String description, Action preAction, Condition preCondition, Action postRunnableAction,
                                             Action postAction, boolean requiresScope, Runnable...items) {
        return new DefaultRunnableRuleStream(name, description, preAction, preCondition, postRunnableAction, postAction, requiresScope, items);
    }

    protected RunnableRuleStream<Void> build() {
        return build(getName(), getDescription(), getPreAction(), getPreCondition(), getPostRunnableAction(), getPostAction(), requiresScope(), getItems());
    }
}
