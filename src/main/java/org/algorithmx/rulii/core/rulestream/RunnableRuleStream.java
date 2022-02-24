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

import org.algorithmx.rulii.bind.BindingDeclaration;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.bind.ReservedBindings;
import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.lib.spring.util.Assert;

import java.util.Arrays;
import java.util.Iterator;

public interface RunnableRuleStream<T> extends Runnable<T>, Iterable<Runnable> {

    @Override
    default T run(RuleContext ruleContext) throws UnrulyException {
        if (!isActive(ruleContext)) return null;

        Bindings scope = null;

        if (requiresScope()) scope = ruleContext.getBindings().addScope();

        if (getPreAction() != null) getPreAction().run(ruleContext);
        if (getPreCondition() != null && !getPreCondition().isTrue(ruleContext)) return null;

        try {
            for (Runnable runnable : getItems()) {
                runnable.run(ruleContext);
                if (!isActive(ruleContext)) break;

                if (getPostRunnableAction() != null) {
                    getPostRunnableAction().run(ruleContext);
                    if (!isActive(ruleContext)) break;
                }
            }
        } catch (UnrulyException e) {
            if (!e.isFilled()) e.fillStack(ruleContext.getExecutionContext().getStackTrace());
            throw e;
        } finally {
            if (getPostAction() != null) getPostAction().run(ruleContext);
            if (scope != null) ruleContext.getBindings().removeScope(scope);
        }

        return null;
    }

    default T run(Bindings bindings) throws UnrulyException {
        throw new UnsupportedOperationException();
    }

    default T run(BindingDeclaration...params) throws UnrulyException {
        throw new UnsupportedOperationException();
    }

    Action getPreAction();

    /**
     * Returns the Condition (if one exists) to be met before the execution of the Rules.
     *
     * @return pre-check before execution of the Rules.
     */
    Condition getPreCondition();

    Action getPostRunnableAction();

    Action getPostAction();

    Runnable[] getItems();

    default boolean isActive(RuleContext context) {
        RuleStreamStatus status = getStatus(context);
        return status.isActive();
    }

    default RuleStreamStatus getStatus(RuleContext context) {
        Assert.notNull(context, "context cannot be null.");
        RuleStreamStatus result = context.getBindings().getValue(ReservedBindings.RULE_STREAM_STATUS.getName());

        if (result == null) throw new UnrulyException("Illegal RuleStream State. ruleStreamStatus not defined");

        return result;
    }

    default <T> RuleStreamResult<T> getResult(RuleContext context) {
        Assert.notNull(context, "context cannot be null.");
        return context.getBindings().getValue(ReservedBindings.RULE_STREAM_RESULT.getName());
    }

    /**
     * Size of this RuleStream (i.e. number of runnables in this RuleStream)
     *
     * @return number of Runnables
     * ables in this RuleStream.
     */
    default int size() {
        return getItems() == null ? 0 : getItems().length;
    }

    default boolean isEmpty() {
        return size() == 0;
    }

    default boolean requiresScope() {
        return false;
    }

    @Override
    default Iterator<Runnable> iterator() {
        return Arrays.stream(getItems()).iterator();
    }

    default String prettyPrint() {
        return RuleStreamPrinter.prettyPrint(this);
    }
}
