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
import org.algorithmx.rulii.bind.load.FieldBindingLoader;
import org.algorithmx.rulii.bind.load.MapBindingLoader;
import org.algorithmx.rulii.bind.load.PropertyBindingLoader;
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
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.lib.spring.util.StringUtils;
import org.algorithmx.rulii.validation.ValidationRule;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;

public interface RuleStreamBuilder<T extends RuleStreamBuilder> {

    T getBuilder();

    default T bind(Binding binding) {
        Assert.notNull("binding", "binding cannot be null.");

        Action bindingAction = Action.builder()
                .with((RuleContext ctx) -> ctx.getBindings().bind(binding))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        run(bindingAction);

        return getBuilder();
    }

    default T bind(BindingDeclaration...bindings) {
        Assert.notNullArray(bindings, "bindings cannot be null/empty.");

        Action bindingAction = Action.builder()
                .with((RuleContext ctx) -> ctx.getBindings().bind(bindings))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        run(bindingAction);

        return getBuilder();
    }

    default T bind(String name, Object value) {
        Assert.isTrue(StringUtils.hasText(name), "name cannot be empty.");

        Action bindingAction = Action.builder()
                .with((RuleContext ctx) -> ctx.getBindings().bind(
                        Binding.builder().with(name)
                                .value(value)
                                .build()))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        run(bindingAction);

        return getBuilder();
    }

    default T bind(String name, Function valueFunction) {
        Assert.isTrue(StringUtils.hasText(name), "name cannot be empty.");
        Assert.notNull("valueFunction", "valueFunction cannot be null.");

        Action bindingAction = Action.builder()
                .with((RuleContext ctx) -> ctx.getBindings().bind(
                        Binding.builder().with(name)
                                .value(valueFunction.run(ctx))
                                .build()))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        run(bindingAction);

        return getBuilder();
    }

    default T bindFields(Object bean, String ignoredFields) {
        FieldBindingLoader loader = new FieldBindingLoader();
        loader.setIgnoreFields(ignoredFields);
        return bindUsing(bean, loader);
    }

    default T bindFields(Function beanFunction, String ignoredFields) {
        FieldBindingLoader loader = new FieldBindingLoader();
        loader.setIgnoreFields(ignoredFields);
        return bindUsing(beanFunction, loader);
    }

    default T bindMap(Map<String, Object> map, String ignoredKeys) {
        MapBindingLoader loader = new MapBindingLoader();
        loader.setIgnoreKeys(ignoredKeys);
        return bindUsing(map, loader);
    }

    default T bindMap(Function mapFunction, String ignoredKeys) {
        MapBindingLoader loader = new MapBindingLoader();
        loader.setIgnoreKeys(ignoredKeys);
        return bindUsing(mapFunction, loader);
    }

    default T bindProperties(Object bean, String ignoredProperties) {
        PropertyBindingLoader loader = new PropertyBindingLoader();
        loader.setIgnoreProperties(ignoredProperties);
        return bindUsing(bean, loader);
    }

    default T bindProperties(Function beanFunction, String ignoredProperties) {
        PropertyBindingLoader loader = new PropertyBindingLoader();
        loader.setIgnoreProperties(ignoredProperties);
        return bindUsing(beanFunction, loader);
    }

    default T bindUsing(Object bean, BindingLoader loader) {
        Assert.notNull("bean", "bean cannot be null.");

        Action bindingAction = Action.builder()
                .with((RuleContext ctx) -> {
                    ctx.getBindings().bindUsing(loader, bean);})
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        run(bindingAction);

        return getBuilder();
    }

    default T bindUsing(Function beanFunction, BindingLoader loader) {
        Assert.notNull(beanFunction, "beanFunction cannot be null.");

        Action bindingAction = Action.builder()
                .with((RuleContext ctx) -> {
                    ctx.getBindings().bindUsing(loader, beanFunction.run(ctx));})
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        run(bindingAction);

        return getBuilder();
    }

    default ForEachStreamBuilder<T> forEach(BindingDeclaration declaration) {
        return new ForEachStreamBuilder(getBuilder(), declaration);
    }

    default IffElseIfElseBuilder<T> iff(Condition condition) {
        return new IffElseIfElseBuilder(getBuilder(), condition);
    }

    default LoopStreamBuilder<T> loop(Condition condition) {
        return new LoopStreamBuilder(getBuilder(), condition);
    }

    default T result(Function resultFunction) {
        Assert.notNull("resultFunction", "resultFunction cannot be null.");

        Action resultAction = Action.builder()
                .with((RuleContext ctx) -> ctx.getBindings().setValue(ReservedBindings.RULE_STREAM_RESULT.getName(), new RuleStreamResult<>(resultFunction.run(ctx))))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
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
                .with((RuleContext ctx) -> ctx.getBindings().setValue(ReservedBindings.RULE_STREAM_STATUS.getName(), RuleStreamStatus.IN_ACTIVE))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        run(returnAction);

        return getBuilder();
    }

    T run(Runnable runnable);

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

    default TryCatchFinallyStreamBuilder<T> tryy() {
        return new TryCatchFinallyStreamBuilder(getBuilder());
    }

    default ValidateStreamBuilder<T> validate() {
        return validate(null);
    }

    default ValidateStreamBuilder<T> validate(Condition condition) {
        return new ValidateStreamBuilder(getBuilder(), condition);
    }

    default T value(String name, Object value) {
        Action valueAction = Action.builder()
                .with((RuleContext ctx) -> ctx.getBindings().setValue(name, value))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        run(valueAction);

        return getBuilder();
    }

    default T value(BindingDeclaration...bindings) {
        Assert.notNullArray(bindings, "bindings cannot be null");
        Action valueAction = Action.builder()
                .with((RuleContext ctx) -> ctx.getBindings().setValues(bindings))
                    .param(0)
                        .matchUsing(MatchByTypeMatchingStrategy.class)
                    .build()
                .build();

        run(valueAction);

        return getBuilder();
    }
}
