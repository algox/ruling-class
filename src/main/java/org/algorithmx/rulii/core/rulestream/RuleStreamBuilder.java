package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.BindingDeclaration;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.function.Function;
import org.algorithmx.rulii.core.rulestream.iff.IffStreamBuilder;
import org.algorithmx.rulii.core.rulestream.loop.ForEachStreamBuilder;
import org.algorithmx.rulii.core.rulestream.loop.LoopStreamBuilder;
import org.algorithmx.rulii.core.rulestream.scope.ScopeStreamBuilder;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.lib.spring.util.StringUtils;

import java.util.Arrays;
import java.util.Collection;

public interface RuleStreamBuilder<T extends RuleStreamBuilder> {

    T getBuilder();

    T run(Runnable runnable);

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

    default IffStreamBuilder<T> iff(Condition condition) {
        return new IffStreamBuilder(getBuilder(), condition);
    }

    default ForEachStreamBuilder<T> forEach(String iterableName, String itemName) {
        return new ForEachStreamBuilder(getBuilder(), iterableName, itemName);
    }

    default ForEachStreamBuilder<T> forEach(Function iterableSupplier, String itemName) {
        return new ForEachStreamBuilder(getBuilder(),
                iterableSupplier, itemName);
    }

    default LoopStreamBuilder<T> loop(Condition condition) {
        return new LoopStreamBuilder(getBuilder(), condition);
    }

    default ScopeStreamBuilder<T> scope(String name) {
        return new ScopeStreamBuilder<>(getBuilder(), name);
    }
}
