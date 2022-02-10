package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.function.TriFunction;
import org.algorithmx.rulii.lib.spring.util.Assert;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public abstract class AbstractRuleStreamBuilder<T extends RuleStreamBuilder> implements RuleStreamBuilder<T> {

    private final List<Runnable> items = new LinkedList<>();

    protected AbstractRuleStreamBuilder() {
        super();
    }

    public T run(Runnable runnable) {
        Assert.notNull(runnable, "runnable cannot be null.");
        this.items.add(runnable);
        return getBuilder();
    }

    protected RuleStreamBuilder run(int index, Runnable runnable) {
        Assert.notNull(runnable, "runnable cannot be null.");
        Assert.isTrue(index >= 0, "index must be >= 0.");
        this.items.add(index, runnable);
        return getBuilder();
    }

    protected Runnable[] getItems() {
        return items.toArray(new Runnable[items.size()]);
    }

    protected void setItems(Runnable[] items) {
        Assert.notNullArray(items, "items cannot be null.");
        this.items.clear();
        this.items.addAll(Arrays.asList(items));
    }
}
