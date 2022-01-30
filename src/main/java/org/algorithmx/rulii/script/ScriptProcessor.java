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

package org.algorithmx.rulii.script;

import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.function.Function;

import javax.script.ScriptContext;
import javax.script.ScriptEngine;

public interface ScriptProcessor {

    static ScriptProcessorBuilder builder() {
        return ScriptProcessorBuilder.getInstance();
    }

    default Condition condition(String script) {
            return Condition.builder()
                    .with((RuleContext ruleContext) -> {
                        Object result = evaluate(script, ruleContext.getBindings());

                        if (result == null) throw new UnrulyException("Script Condition excepts a boolean return type. "
                                + "Actual [null]. Script [" + script + "]");
                        if (!(result instanceof Boolean)) throw new UnrulyException("Condition excepts a boolean return type. "
                                + "Actual [" + result + "]. Script [" + script + "]");

                return (Boolean) result;
            })
                        .param(0)
                            .matchUsing(MatchByTypeMatchingStrategy.class)
                        .build()
                    .build();
    }

    default Action action(String script) {
        return Action.builder()
                .with((RuleContext context) -> evaluate(script, context.getBindings()))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();
    }

    default <T> Function<T> function(String script) {
        return Function.builder().with((RuleContext context) -> {
            Object value = evaluate(script, context.getBindings());
            T result;

            try {
                result = (T) value;
            } catch (ClassCastException e) {
                throw new UnrulyException("Function returned an invalid type. "
                        + "Actual [" + value + "]. Script [" + script + "]");
            }

            return result;
        })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();
    }

    ScriptContext createContext(Bindings bindings);

    Object evaluate(String script, Bindings bindings) throws EvaluationException;

    Object evaluate(String script, ScriptContext context) throws EvaluationException;

    ScriptEngine getEngine();
}
