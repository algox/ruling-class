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

package org.algorithmx.rulii.core.rulestream.iff;

import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.lib.spring.util.Assert;

public class ElseIffStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, ElseIffStreamBuilder<P>> {

    private final Condition condition;

    public ElseIffStreamBuilder(P parent, Condition condition) {
        super(parent);
        Assert.notNull(condition, "condition cannot be null.");
        this.condition = condition;
    }

    @Override
    public ElseIffStreamBuilder<P> getBuilder() {
        return this;
    }

    public Condition getCondition() {
        return condition;
    }

    @Override
    protected Condition getPreCondition() {
        return condition.and(IffElseIfElseBuilder.iffConditionCheck());
    }

    @Override
    protected Action getPostRunnableAction() {
        return IffElseIfElseBuilder.iffRunnablePostAction();
    }

    @Override
    protected String getName() {
        return "elseIff";
    }

    @Override
    protected String getDescription() {
        return "elseIff(" + condition.getDescription() + ")";
    }

    public ElseIffStreamBuilder<P> elseIff(Condition condition) {
        ((IffElseIfElseBuilder) getParent()).addChild(build());
        return new ElseIffStreamBuilder(getParent(), condition);
    }

    public ElseeStreamBuilder<P> elsee() {
        ((IffElseIfElseBuilder) getParent()).addChild(build());
        return new ElseeStreamBuilder(getParent());
    }

    public P endIff() {
        ((IffElseIfElseBuilder) getParent()).addChild(build());
        return (P) ((IffElseIfElseBuilder) getParent()).endIff();
    }
}
