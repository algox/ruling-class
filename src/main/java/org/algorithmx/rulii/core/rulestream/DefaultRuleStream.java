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

import org.algorithmx.rulii.bind.*;
import org.algorithmx.rulii.config.RuliiSystem;
import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.context.RuleContextBuilder;
import org.algorithmx.rulii.core.context.RuleContextOptions;
import org.algorithmx.rulii.core.rule.RuleExecutionException;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.RuleUtils;

public class DefaultRuleStream<T> implements RuleStream<T> {

    private final RuleStreamDefinition definition;
    private final RuleContextOptions options;
    private final Runnable[] ruleStreamItems;

    private final Action preAction;
    private final Condition preCondition;
    private final Action postRunnableAction;
    private final Action postAction;

    public DefaultRuleStream(RuleStreamDefinition definition, RuleContextOptions options,
                             Action preAction, Condition preCondition, Action postRunnableAction, Action postAction,
                             Runnable...ruleStreamItems) {
        super();
        Assert.notNull(definition, "definition cannot be null");
        this.definition = definition;
        this.options = options;
        this.ruleStreamItems = ruleStreamItems != null
                ? ruleStreamItems : new Runnable[0];
        this.preAction = preAction;
        this.preCondition = preCondition;
        this.postRunnableAction = postRunnableAction;
        this.postAction = postAction;
        Assert.notNullArray(ruleStreamItems, "ruleStreamItems");
    }

    @Override
    public T run() throws RuleStreamExecutionException {
        return run((RuleContext) null);
    }

    @Override
    public T run(RuleContext context) throws RuleStreamExecutionException {
        RuleContext ctx = createRuleContext(context);
        return doRun(ctx);
    }

    @Override
    public T run(Bindings bindings) throws RuleExecutionException {
        Assert.notNull(bindings, "bindings cannot be null.");
        RuleContext ctx = createRuleContext(null);
        ctx.getBindings().addScope("ruleStream", bindings);
        return run(ctx);
    }

    @Override
    public T run(BindingDeclaration... params) throws RuleExecutionException {
        RuleContext ctx = createRuleContext(null);
        ctx.getBindings().bind(params);
        return doRun(ctx);
    }

    protected T doRun(RuleContext ctx) throws RuleStreamExecutionException {
        Bindings ruleStreamScope = createRuleStreamScope(ctx);

        RuleStreamResult<T> result;

        try {
            RuleStream.super.run(ctx);
            result = getResult(ctx);
        } finally {
            ctx.getBindings().removeScope(ruleStreamScope);
        }

        return result.getValue();
    }

    protected Bindings createRuleStreamScope(RuleContext context) {
        Bindings result = context.getBindings().addScope(getName() + "-scope");

        if (!(result instanceof PromiscuousBinder)) {
            throw new UnrulyException("IllegalState CurrentScope not PromiscuousBinder");
        }

        ((PromiscuousBinder) result).promiscuousBind(Binding.builder()
                .with(ReservedBindings.RULE_STREAM_STATUS.getName())
                .value(RuleStreamStatus.ACTIVE)
                .build());
        ((PromiscuousBinder) result).promiscuousBind(Binding.builder()
                        .with(ReservedBindings.RULE_STREAM_RESULT.getName())
                        .value(new RuleStreamResult<>())
                        .build());
        return result;
    }

    protected RuleContext createRuleContext(RuleContext ctx) {
        RuleContextBuilder builder = ctx == null
                ? RuleContext.builder().with(RuliiSystem.getInstance().getConfiguration())
                : RuleContext.builder().with(ctx);

        builder.merge(this.options);

        return builder.build();
    }

    @Override
    public String getSignature() {
        return "ruleStream(name = " + getName() + ")";
    }

    public String prettyPrint() {
        StringBuilder result = new StringBuilder();

        result.append("RuleStream : " + getName());
        result.append(System.lineSeparator());
        result.append(RuleUtils.TAB);
        if (getPreCondition() != null) result.append("preAction : " + getPreAction().getSignature());
        result.append(System.lineSeparator());
        result.append(RuleUtils.TAB);
        if (getPreCondition() != null) result.append("preCondition : " + getPreCondition().getSignature());
        result.append(System.lineSeparator());
        result.append(RuleUtils.TAB);
        if (getPostRunnableAction() != null) result.append("postRunnableAction : " + getPostRunnableAction().getSignature());
        result.append(System.lineSeparator());
        result.append(RuleUtils.TAB);
        if (getPostAction() != null) result.append("postAction : " + getPostAction().getSignature());
        result.append("Items");
        result.append(System.lineSeparator());
        for (Runnable runnable : getItems()) {
            result.append(RuleUtils.TAB);
            result.append(RuleUtils.TAB);
            result.append(runnable.getSignature());
            result.append(System.lineSeparator());
        }
        return result.toString();
    }

    @Override
    public RuleStreamDefinition getDefinition() {
        return definition;
    }

    @Override
    public String getName() {
        return getDefinition().getName();
    }

    @Override
    public String getDescription() {
        return getDefinition().getDescription();
    }

    @Override
    public Condition getPreCondition() {
        return preCondition;
    }

    @Override
    public Action getPreAction() {
        return preAction;
    }

    @Override
    public Action getPostRunnableAction() {
        return postRunnableAction;
    }

    @Override
    public Action getPostAction() {
        return postAction;
    }

    @Override
    public boolean requiresScope() {
        return false;
    }

    @Override
    public Runnable[] getItems() {
        return ruleStreamItems;
    }
}
