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

import org.algorithmx.rulii.bind.BindingDeclaration;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RunnableRuleStream;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.lib.spring.util.StringUtils;

public class ForEachStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, ForEachStreamBuilder<P>> {

    private final BindingDeclaration declaration;

    public ForEachStreamBuilder(P parent, BindingDeclaration declaration) {
        super(parent);
        Assert.notNull(declaration, "declaration cannot be null.");
        Assert.isTrue(declaration.value() instanceof String && StringUtils.hasText((String) declaration.value()),
                "declaration value must a text. Given [" + declaration.value() + "]");
        this.declaration = declaration;
    }

    @Override
    public ForEachStreamBuilder<P> getBuilder() {
        return this;
    }

    public P endForEach() {
        return end();
    }

    @Override
    protected String getName() {
        return "forEach";
    }

    @Override
    protected String getDescription() {
        return "forEach(" + declaration.name() + ")";
    }

    @Override
    protected RunnableRuleStream<Void> build() {
        RunnableRuleStream stream = super.build();

        Action forEachAction = Action.builder()
                .with((RuleContext ruleContext) -> {
                    Object collection = ruleContext.getBindings().getValue(declaration.name());

                    if (!(collection instanceof Iterable)) {
                        throw new UnrulyException("ForEach Action requires an Iterable value. Given [" + collection.getClass() + "]");
                    }

                    for (Object item : (Iterable<? extends Object>) collection) {
                        Bindings scope = ruleContext.getBindings().addScope();

                        try {
                            scope.bind(declaration.value().toString(), item);
                            stream.run(ruleContext);
                            if (!stream.isActive(ruleContext)) break;
                        } finally {
                            ruleContext.getBindings().removeScope(scope);
                        }
                    }

                })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                    .displayName("forEach")
                .build();

        return build(getName(), getDescription(), null, null, null, null, false, forEachAction);
    }
}
