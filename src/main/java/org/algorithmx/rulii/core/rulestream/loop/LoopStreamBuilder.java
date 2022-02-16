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
package org.algorithmx.rulii.core.rulestream.loop;

import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RunnableRuleStream;
import org.algorithmx.rulii.lib.spring.util.Assert;

public class LoopStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, LoopStreamBuilder<P>> {

    private final Condition condition;

    public LoopStreamBuilder(P parent, Condition condition) {
        super(parent);
        Assert.notNull(condition, "condition cannot be null.");
        this.condition = condition;
    }

    @Override
    public LoopStreamBuilder<P> getBuilder() {
        return this;
    }

    @Override
    protected String getSignature() {
        return "loop(condition = " + condition.getSignature() + ")";
    }

    public Condition getCondition() {
        return condition;
    }

    public P endLoop() {
        return end();
    }

    @Override
    protected RunnableRuleStream<Void> build() {
        RunnableRuleStream stream = super.build();

        Action loopAction = Action.builder()
                .with((RuleContext ctx) -> {
                    while (getCondition().run(ctx)) {
                        Bindings scope = ctx.getBindings().addScope();

                        try {
                            stream.run(ctx);
                            if (!stream.isActive(ctx)) break;
                        } finally {
                            ctx.getBindings().removeScope(scope);
                        }
                    }
                })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        return build(getSignature(), null, null, null, null, false, loopAction);
    }
}
