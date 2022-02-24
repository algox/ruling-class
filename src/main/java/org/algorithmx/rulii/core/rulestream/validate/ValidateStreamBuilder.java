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

package org.algorithmx.rulii.core.rulestream.validate;

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.PromiscuousBinder;
import org.algorithmx.rulii.bind.ReservedBindings;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;
import org.algorithmx.rulii.validation.RuleViolations;
import org.algorithmx.rulii.validation.ValidationException;

import static org.algorithmx.rulii.core.condition.Conditions.condition;

public class ValidateStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, ValidateStreamBuilder<P>> {

    private final Action preAction;
    private final Action postRunnableAction;
    private final Condition errorCondition;

    public ValidateStreamBuilder(P parent, Condition errorCondition) {
        super(parent);
        this.errorCondition = errorCondition;
        this.preAction = createPreAction();
        this.postRunnableAction = createPostRunnableAction(errorCondition);
    }

    @Override
    protected Action getPreAction() {
        return preAction;
    }

    @Override
    protected Action getPostRunnableAction() {
        return postRunnableAction;
    }

    @Override
    protected boolean requiresScope() {
        return true;
    }

    @Override
    protected String getName() {
        return "validate";
    }

    @Override
    protected String getDescription() {
        return "validate(" + (errorCondition != null ? errorCondition.getDescription() : "") + ")";
    }

    public P endValidate() {
        return end();
    }

    @Override
    public ValidateStreamBuilder<P> getBuilder() {
        return this;
    }

    private Action createPreAction() {
        return Action.builder()
                .with((RuleContext ruleContext) -> {
                    ((PromiscuousBinder) (ruleContext.getBindings().getCurrentScope()))
                            .promiscuousBind(Binding.builder()
                                    .with(ReservedBindings.RULE_VIOLATIONS.getName())
                                    .type(RuleViolations.class)
                                    .value(new RuleViolations())
                                    .build());
                })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                    .displayName("validate-pre-action")
                .build();
    }

    private Action createPostRunnableAction(Condition errorCondition) {
        final Condition condition =  errorCondition != null
                ? errorCondition : condition((RuleViolations violations) -> violations != null && violations.hasSevereErrors());

        return Action.builder().with((RuleContext ruleContext, RuleViolations violations) -> {
           if (condition.isTrue(ruleContext)) throw new ValidationException(violations);
        })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                    .displayName("validate-post-action")
                .build();
    }
}
