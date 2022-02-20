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

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.PromiscuousBinder;
import org.algorithmx.rulii.bind.ReservedBindings;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RunnableRuleStream;

public class IffElseIfElseBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, IffElseIfElseBuilder<P>> {

    private final Condition condition;

    public IffElseIfElseBuilder(P parent, Condition condition) {
        super(parent);
        this.condition = condition;
    }

    @Override
    public IffElseIfElseBuilder<P> getBuilder() {
        return this;
    }

    public P endIff() {
        return end();
    }

    public ElseIffStreamBuilder<P> elseIff(Condition condition) {
        return new ElseIffStreamBuilder(getBuilder(), condition);
    }

    public ElseeStreamBuilder<P> elsee() {
        return new ElseeStreamBuilder(getBuilder());
    }

    @Override
    protected Action getPreAction() {
        return iffPreAction();
    }

    @Override
    protected Condition getPreCondition() {
        return condition;
    }

    @Override
    protected Action getPostRunnableAction() {
        return iffRunnablePostAction();
    }

    @Override
    protected boolean requiresScope() {
        return true;
    }

    @Override
    protected String getName() {
        return "iff";
    }

    @Override
    protected String getDescription() {
        return "iff(" + condition.getDescription() + ")";
    }

    @Override
    protected RunnableRuleStream<Void> build() {
        addChild(0, build(getName(), getDescription(), null, getPreCondition(), getPostRunnableAction(), null, false, getItems()));
        RunnableRuleStream<Void> result = build(getName(), getDescription(), getPreAction(), null, null, null,
                true, getChildren());
        return result;
    }

    private static final Action iffPreAction() {
        return Action.builder().with((RuleContext ruleContext) -> {

            if (!(ruleContext.getBindings().getCurrentScope() instanceof PromiscuousBinder)) {
                throw new UnrulyException("IllegalState CurrentScope not PromiscuousBinder");
            }

            ((PromiscuousBinder) (ruleContext.getBindings().getCurrentScope()))
                    .promiscuousBind(Binding.builder().with(ReservedBindings.IFF_STREAM_STATUS.getName()).value(true).build());
        })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                    .displayName("iff-pre-action")
                .build();
    }

    static final Condition iffConditionCheck() {
        return Condition.builder().with((RuleContext ruleContext) -> {
            Binding<Boolean> iffBinding = ruleContext.getBindings().getBinding(ReservedBindings.IFF_STREAM_STATUS.getName());

            if (iffBinding == null || iffBinding.getValue() == null || !(iffBinding.getValue() instanceof Boolean)) {
                throw new UnrulyException("Illegal iff State [" + ReservedBindings.IFF_STREAM_STATUS.getName() + "] not defined.");
            }

            return iffBinding.getValue();
        })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                    .displayName("iff-condition-check")
                .build();
    }

    static final Action iffRunnablePostAction() {
        return Action.builder().with((RuleContext ruleContext) -> {
            Binding<Boolean> iffBinding = ruleContext.getBindings().getBinding(ReservedBindings.IFF_STREAM_STATUS.getName());

            if (iffBinding == null || iffBinding.getValue() == null || !(iffBinding.getValue() instanceof Boolean)) {
                throw new UnrulyException("Illegal iff State [" + ReservedBindings.IFF_STREAM_STATUS.getName() + "] not defined.");
            }

            iffBinding.setValue(false);
        })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                    .displayName("iff-post-action")
                .build();
    }
}
