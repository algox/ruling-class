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

import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.lib.spring.util.Assert;

public class CatchhStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, CatchhStreamBuilder<P>> {

    private final Class<? extends Exception> exceptionClass;
    private final Condition condition;

    public CatchhStreamBuilder(P parent, Class<? extends Exception> exceptionClass) {
        super(parent);
        Assert.notNull(exceptionClass, "exceptionClass cannot be null.");
        this.exceptionClass = exceptionClass;
        this.condition = buildCatchCondition(exceptionClass);
    }

    public CatchhStreamBuilder<P> catchh(Class<? extends Exception> exceptionClass) {
        ((TryCatchFinallyStreamBuilder) getParent()).addChild(build());
        return new CatchhStreamBuilder(getParent(), exceptionClass);
    }

    public FinallyyStreamBuilder<P> finallyy() {
        ((ChildRuleStreamBuilder) getParent()).addChild(build());
        return new FinallyyStreamBuilder(getParent());
    }

    public P endTryy() {
        ((ChildRuleStreamBuilder) getParent()).addChild(build());
        return (P) ((TryCatchFinallyStreamBuilder) getParent()).endTryy();
    }

    public Condition getCondition() {
        return condition;
    }

    @Override
    protected Condition getPreCondition() {
        return condition.and(TryCatchFinallyStreamBuilder.tryConditionCheck());
    }

    @Override
    protected Action getPostRunnableAction() {
        return TryCatchFinallyStreamBuilder.tryyRunnablePostAction();
    }

    @Override
    public CatchhStreamBuilder<P> getBuilder() {
        return this;
    }

    @Override
    protected boolean requiresScope() {
        return true;
    }

    @Override
    protected String getName() {
        return "catch";
    }

    @Override
    protected String getDescription() {
        return "catch(" + exceptionClass.getSimpleName() + ")";
    }

    public Class<? extends Exception> getExceptionClass() {
        return exceptionClass;
    }

    private Condition buildCatchCondition(Class<? extends Exception> exceptionClass) {
        return Condition.builder().with((Exception ex) -> {
            if (ex == null) return false;
            return exceptionClass.isAssignableFrom(ex.getClass());
        })
                .displayName("catch-condition")
                .build();
    }
}
