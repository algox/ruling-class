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

package org.algorithmx.rulii.core.rulestream.tryy;

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.Bindings;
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

public class TryCatchFinallyStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, TryCatchFinallyStreamBuilder<P>> {

    private RunnableRuleStream finallyyStream = null;

    public TryCatchFinallyStreamBuilder(P parent) {
        super(parent);
    }

    @Override
    public TryCatchFinallyStreamBuilder<P> getBuilder() {
        return this;
    }

    public CatchhStreamBuilder<P> catchh(Class<? extends Exception> exceptionClass) {
        return new CatchhStreamBuilder(getBuilder(), exceptionClass);
    }

    public FinallyyStreamBuilder<P> finallyy() {
        return new FinallyyStreamBuilder(getBuilder());
    }

    public P endTryy() {
        return end();
    }

    protected boolean requiresScope() {
        return true;
    }

    @Override
    protected String getName() {
        return "tryy";
    }

    @Override
    protected String getDescription() {
        return "tryy()";
    }

    void setFinallyyStream(RunnableRuleStream finallyyStream) {
        this.finallyyStream = finallyyStream;
    }

    @Override
    protected RunnableRuleStream<Void> build() {
        return build(getName(), getDescription(), tryyPreAction(), null, null, null,
                true, buildTryyAction());
    }

    private static final Action tryyPreAction() {
        return Action.builder().with((RuleContext ruleContext) -> {

            if (!(ruleContext.getBindings().getCurrentScope() instanceof PromiscuousBinder)) {
                throw new UnrulyException("IllegalState CurrentScope not PromiscuousBinder");
            }

            ((PromiscuousBinder) (ruleContext.getBindings().getCurrentScope()))
                    .promiscuousBind(Binding.builder()
                            .with(ReservedBindings.TRYY_STREAM_STATUS.getName())
                            .value(true)
                            .build());
        })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                    .displayName("tryy-pre-action")
                .build();
    }

    static final Condition tryConditionCheck() {
        return Condition.builder().with((RuleContext ruleContext) -> {
            Binding<Boolean> iffBinding = ruleContext.getBindings().getBinding(ReservedBindings.TRYY_STREAM_STATUS.getName());

            if (iffBinding == null || iffBinding.getValue() == null || !(iffBinding.getValue() instanceof Boolean)) {
                throw new UnrulyException("Illegal Tryy State [" + ReservedBindings.TRYY_STREAM_STATUS.getName() + "] not defined.");
            }

            return iffBinding.getValue();
        })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                    .displayName("tryy-condition-check")
                .build();
    }

    static final Action tryyRunnablePostAction() {
        return Action.builder().with((RuleContext ruleContext) -> {
            Binding<Boolean> iffBinding = ruleContext.getBindings().getBinding(ReservedBindings.TRYY_STREAM_STATUS.getName());

            if (iffBinding == null || iffBinding.getValue() == null || !(iffBinding.getValue() instanceof Boolean)) {
                throw new UnrulyException("Illegal Tryy State [" + ReservedBindings.TRYY_STREAM_STATUS.getName() + "] not defined.");
            }

            iffBinding.setValue(false);
        })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                    .displayName("tryy-post-action")
                .build();
    }

    private Action buildTryyAction() {
        RunnableRuleStream stream = build(getName(), getDescription(), null, null, null, null, false, getItems());

        return Action.builder().with((RuleContext ruleContext) -> {
            try {
                stream.run(ruleContext);
            } catch (Exception ex) {
                Bindings catchScope = ruleContext.getBindings().addScope();

                try {
                    ruleContext.getBindings().bind("ex", ex);
                    build(getName(), getDescription(), tryyPreAction(), null, null, null,
                            false, getChildren()).run(ruleContext);
                } finally {
                    ruleContext.getBindings().removeScope(catchScope);
                }
            } finally {
                if (finallyyStream != null) finallyyStream.run(ruleContext);
            }
        })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                    .displayName("tryy-action")
                .build();
    }
}
