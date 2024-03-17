package org.rulii.lang.function;

import org.rulii.bind.NamedScope;
import org.rulii.context.RuleContext;
import org.rulii.lib.spring.util.Assert;
import org.rulii.model.UnrulyException;

import java.util.UUID;
public class ComposeWithAfterFunction<V, T> implements Function<T> {

    private final Function<V> mainFunction;
    private final String resultBindingName;
    private final Function<T> after;

    public ComposeWithAfterFunction(Function<V> mainFunction, String resultBindingName, Function<T> after) {
        super();
        Assert.notNull(mainFunction, "mainFunction cannot be null.");
        Assert.hasText(resultBindingName, "resultBindingName cannot be null/empty.");
        Assert.notNull(after, "after cannot be null.");
        this.mainFunction = mainFunction;
        this.resultBindingName = resultBindingName;
        this.after = after;
    }

    @Override
    public T run(RuleContext ruleContext) throws UnrulyException {
        NamedScope scope = ruleContext.getBindings().addScope(getName() + "-" + UUID.randomUUID());

        try {
            V value = mainFunction.apply(ruleContext);
            scope.getBindings().bind(resultBindingName, value);
            return after.apply(ruleContext);
        } finally {
          ruleContext.getBindings().removeScope(scope);
        }
    }

    @Override
    public String getName() {
        return "anonymous-compose-after-function";
    }
}
