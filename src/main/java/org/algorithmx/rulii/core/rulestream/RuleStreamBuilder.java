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

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.BindingDeclaration;
import org.algorithmx.rulii.bind.ReservedBindings;
import org.algorithmx.rulii.bind.load.BindingLoader;
import org.algorithmx.rulii.bind.match.BindingMatchingStrategyType;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.function.Function;
import org.algorithmx.rulii.core.rule.Rule;
import org.algorithmx.rulii.core.rulestream.iff.IffElseIfElseBuilder;
import org.algorithmx.rulii.core.rulestream.loop.ForEachStreamBuilder;
import org.algorithmx.rulii.core.rulestream.loop.LoopStreamBuilder;
import org.algorithmx.rulii.core.rulestream.scope.ScopeStreamBuilder;
import org.algorithmx.rulii.core.rulestream.tryy.TryCatchFinallyStreamBuilder;
import org.algorithmx.rulii.core.rulestream.validate.ValidateStreamBuilder;
import org.algorithmx.rulii.trace.ExecutionListener;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.lib.spring.util.StringUtils;
import org.algorithmx.rulii.util.RuleUtils;
import org.algorithmx.rulii.validation.ValidationRule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public interface RuleStreamBuilder<T extends RuleStreamBuilder> {

    T getBuilder();

    default T bind(Binding binding) {
        Assert.notNull("binding", "binding cannot be null.");

        Action bindingAction = Action.builder()
                .with((RuleContext ruleContext) -> ruleContext.getBindings().bind(binding))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("bind")
                .description("bind(" + binding.getName() + " = " + RuleUtils.getSummaryTextValue(binding.getTextValue()) + ")")
                .build();

        run(bindingAction);

        return getBuilder();
    }

    default T bind(BindingDeclaration...bindings) {
        Assert.notNullArray(bindings, "bindings cannot be null/empty.");

        List<String> values = new ArrayList<>();
        Arrays.stream(bindings)
                .filter(b -> b != null)
                .forEach(b -> values.add(RuleUtils.getSummaryTextValue(b.getDescription())));

        Action bindingAction = Action.builder()
                .with((RuleContext ruleContext) -> ruleContext.getBindings().bind(bindings))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("bind")
                .description("bind(" + String.join(", ", values) + ")")
                .build();


        run(bindingAction);

        return getBuilder();
    }

    default T bind(String name, Object value) {
        Assert.isTrue(StringUtils.hasText(name), "name cannot be empty.");

        Action bindingAction = Action.builder()
                .with((RuleContext ruleContext) -> ruleContext.getBindings().bind(
                        Binding.builder().with(name)
                                .value(value)
                                .build()))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("bind")
                .description("bind(" + name + " = " + RuleUtils.getSummaryTextValue(value) + ")")
                .build();

        run(bindingAction);

        return getBuilder();
    }

    default T bind(String name, Function valueFunction) {
        Assert.isTrue(StringUtils.hasText(name), "name cannot be empty.");
        Assert.notNull("valueFunction", "valueFunction cannot be null.");

        Action bindingAction = Action.builder()
                .with((RuleContext ruleContext) -> ruleContext.getBindings().bind(
                        Binding.builder().with(name)
                                .value(valueFunction.run(ruleContext))
                                .build()))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("bind")
                .description("bind(" + name + " = " + valueFunction.getDescription() + ")")
                .build();

        run(bindingAction);

        return getBuilder();
    }

    default T bind(Object bean, BindingLoader loader) {
        Assert.notNull("bean", "bean cannot be null.");
        Assert.notNull("loader", "loader cannot be null.");

        Action bindingAction = Action.builder()
                .with((RuleContext ruleContext) -> {
                    ruleContext.getBindings().bindUsing(loader, bean);})
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("bind")
                .description("bind(bean = " + RuleUtils.getSummaryTextValue(bean) + ", using = " + loader.getClass().getSimpleName() + ")")
                .build();

        run(bindingAction);

        return getBuilder();
    }

    default T bind(Function beanFunction, BindingLoader loader) {
        Assert.notNull(beanFunction, "beanFunction cannot be null.");
        Assert.notNull("loader", "loader cannot be null.");

        Action bindingAction = Action.builder()
                .with((RuleContext ruleContext) -> {
                    ruleContext.getBindings().bindUsing(loader, beanFunction.run(ruleContext));})
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("bind")
                .description("bind(function = " + beanFunction.getDescription() + ", using = " + loader.getClass().getSimpleName() + ")")
                .build();

        run(bindingAction);

        return getBuilder();
    }

    // TODO : nullSafeBind
    /*
     * Value of the Bindings.
     *
     * @param supplier value supplier of the Binding. If supplier.get() throws a NullPointerException then the
     *                 value will be null.
     * @param <T> generic type of the supplier.
     * @return this for fluency.
     public <T> BindingBuilder nullSafeValue(Supplier<T> supplier) {
        return nullSafeValue(supplier, null);
    }

     * Value of the Bindings.
     *
     * @param supplier value supplier of the Binding. If supplier.get() throws a NullPointerException then the
     *                 value will use the defaultValue.
     * @param defaultValue value to use in case if the Supplier throws a NullPointerException.
     * @param <T> generic type of the supplier.
     * @return this for fluency.
    public <T> BindingBuilder nullSafeValue(Supplier<T> supplier, T defaultValue) {
        Assert.notNull(supplier, "supplier cannot be null");

        try {
            value(supplier.get());
        } catch (Exception e) {
            value(defaultValue);
        }

        return this;
    }*/

    default ForEachStreamBuilder<T> forEach(BindingDeclaration declaration) {
        return new ForEachStreamBuilder(getBuilder(), declaration);
    }

    default T global(BindingDeclaration...bindings) {
        Assert.notNullArray(bindings, "bindings cannot be null/empty.");

        List<String> values = new ArrayList<>();
        Arrays.stream(bindings)
                .filter(b -> b != null)
                .forEach(b -> values.add(RuleUtils.getSummaryTextValue(b.getDescription())));

        Action bindingAction = Action.builder()
                .with((RuleContext ruleContext) -> ruleContext.getBindings().getGlobalScope().bind(bindings))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("global")
                .description("global(" + String.join(", ", values) + ")")
                .build();


        run(bindingAction);

        return getBuilder();
    }

    default IffElseIfElseBuilder<T> iff(Condition condition) {
        return new IffElseIfElseBuilder(getBuilder(), condition);
    }

    default LoopStreamBuilder<T> loop(Condition condition) {
        return new LoopStreamBuilder(getBuilder(), condition);
    }

    default T matchUsing(BindingMatchingStrategyType type) {
        Assert.notNull("type", "type cannot be null.");

        Action matchAction = Action.builder()
                .with((RuleContext ruleContext) -> ruleContext.setMatchingStrategy(type.getStrategy()))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("matchUsing")
                .description("matchUsing(type = " + type.name() + ")")
                .build();

        run(matchAction);

        return getBuilder();
    }

    default T mute() {
        Action matchAction = Action.builder()
                .with((RuleContext ruleContext) -> ruleContext.getEventProcessor().setEventsEnabled(false))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("mute")
                .description("mute()")
                .build();

        run(matchAction);

        return getBuilder();
    }

    default T result(Function resultFunction) {
        Assert.notNull("resultFunction", "resultFunction cannot be null.");

        Action resultAction = Action.builder()
                .with((RuleContext ruleContext) -> ruleContext.getBindings()
                        .setValue(ReservedBindings.RULE_STREAM_RESULT.getName(), new RuleStreamResult<>(resultFunction.run(ruleContext))))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("result")
                .description("result (" + (resultFunction != null ? resultFunction.getDescription() : "void") + ")")
                .build();

        run(resultAction);

        return getBuilder();
    }

    default T returnn() {
        return returnn(null);
    }

    default T returnn(Function resultFunction) {

        if (resultFunction != null) result(resultFunction);

        Action returnAction = Action.builder()
                .with((RuleContext ruleContext) -> {
                    ruleContext.getBindings().setValue(ReservedBindings.RULE_STREAM_STATUS.getName(), RuleStreamStatus.IN_ACTIVE);
                    // We have a return call; Circuit break;
                    throw new RuleStreamReturnException();
                })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("returnn")
                .description("returnn (" + (resultFunction != null ? resultFunction.getDescription() : "void") + ")")
                .build();

        run(returnAction);

        return getBuilder();
    }

    T run(Runnable runnable);

    default T runAndBind(Function function, String bindingName) {
        Assert.notNull(function, "function cannot be null.");
        Assert.notNull(bindingName, "bindingName cannot be null.");

        Action runAndBindAction = Action.builder()
                .with((RuleContext ruleContext) -> {
                    Object result = function.run(ruleContext);
                    ruleContext.getBindings().bind(bindingName, result);
                })
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("runAndBind")
                .description("runAndBind (" + function.getDescription() + ", bindingName = " + bindingName + ")")
                .build();

        run(runAndBindAction);

        return getBuilder();
    }

    default T run(ValidationRule validationRule) {
        Assert.notNull(validationRule, "validationRule cannot be null.");
        return run(Rule.builder().with(validationRule).build());
    }

    default T run(Runnable...runnables) {
        Assert.notNullArray(runnables, "runnables cannot be null/empty.");
        run(Arrays.asList(runnables));
        return getBuilder();
    }

    default T run(Collection<Runnable> runnables) {
        Assert.notNull("runnables", "runnables cannot be null.");

        runnables.stream()
                .filter(r -> r != null)
                .forEach(r -> run(r));

        return getBuilder();
    }

    default ScopeStreamBuilder<T> scope() {
        return new ScopeStreamBuilder<>(getBuilder());
    }

    default T trace(ExecutionListener listener) {
        Assert.notNull(listener, "listener cannot be null.");

        Action traceAction = Action.builder()
                .with((RuleContext ruleContext) -> ruleContext.getEventProcessor().addEventListener(listener))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("trace")
                .description("trace (listener = " + RuleUtils.getSummaryTextValue(listener) + ")")
                .build();

        run(traceAction);


        return getBuilder();
    }

    default TryCatchFinallyStreamBuilder<T> tryy() {
        return new TryCatchFinallyStreamBuilder(getBuilder());
    }

    default T unmute() {
        Action matchAction = Action.builder()
                .with((RuleContext ruleContext) -> ruleContext.getEventProcessor().setEventsEnabled(true))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("unmute")
                .description("unmute()")
                .build();

        run(matchAction);

        return getBuilder();
    }

    default T untrace(ExecutionListener listener) {
        Assert.notNull(listener, "listener cannot be null.");

        Action traceAction = Action.builder()
                .with((RuleContext ruleContext) -> ruleContext.getEventProcessor().removeEventListener(listener))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("untrace")
                .description("untrace(listener = " + RuleUtils.getSummaryTextValue(listener) + ")")
                .build();

        run(traceAction);

        return getBuilder();
    }

    default ValidateStreamBuilder<T> validate() {
        return validate(null);
    }

    default ValidateStreamBuilder<T> validate(Condition condition) {
        return new ValidateStreamBuilder(getBuilder(), condition);
    }

    default T value(String name, Object value) {
        Action valueAction = Action.builder()
                .with((RuleContext ruleContext) -> ruleContext.getBindings().setValue(name, value))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("value")
                .description("value (name = " + name + ", value = " + RuleUtils.getSummaryTextValue(value) + ")")
                .build();

        run(valueAction);

        return getBuilder();
    }

    default T value(BindingDeclaration...bindings) {
        Assert.notNullArray(bindings, "bindings cannot be null");

        List<String> values = new ArrayList<>();
        Arrays.stream(bindings)
                .filter(b -> b != null)
                .forEach(b -> values.add(RuleUtils.getSummaryTextValue(b.getDescription())));

        Action valueAction = Action.builder()
                .with((RuleContext ruleContext) -> ruleContext.getBindings().setValues(bindings))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .displayName("value")
                .description("bind(" + String.join(", ", values) + ")")
                .build();

        run(valueAction);

        return getBuilder();
    }
}
