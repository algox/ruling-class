package org.rulii.lang.chain;

import org.rulii.bind.NamedScope;
import org.rulii.context.RuleContext;
import org.rulii.lang.Runnable;
import org.rulii.lib.spring.util.Assert;
import org.rulii.util.RuleUtils;

public class DefaultChainedRunnableHandler<T> implements ChainedRunnableHandler<T> {

    private final String resultBindingName;
    private final Runnable<T> runnable;

    public DefaultChainedRunnableHandler(String resultBindingName, Runnable<T> runnable) {
        super();
        Assert.notNull(runnable, "runnable cannot be null.");
        RuleUtils.validateName(resultBindingName);
        this.resultBindingName = resultBindingName;
        this.runnable = runnable;
    }

    @Override
    public T process(Object result, RuleContext context) {
        Assert.notNull(context, "context cannot be null.");

        NamedScope scope = context.getBindings().addScope();
        scope.getBindings().bind(getResultBindingName(), result);

        try {
            return getRunnable().run(context);
        } finally {
            // Clean up scope
            context.getBindings().removeScope(scope);
        }
    }

    public String getResultBindingName() {
        return resultBindingName;
    }

    public Runnable<T> getRunnable() {
        return runnable;
    }

    @Override
    public String toString() {
        return "DefaultChainedRunnableHandler{" +
                "resultBindingName='" + resultBindingName + '\'' +
                ", runnable=" + runnable +
                '}';
    }
}
