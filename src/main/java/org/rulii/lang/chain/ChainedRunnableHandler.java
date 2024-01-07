package org.rulii.lang.chain;

import org.rulii.context.RuleContext;

@FunctionalInterface
public interface ChainedRunnableHandler<T> {

    T process(Object result, RuleContext context);
}
