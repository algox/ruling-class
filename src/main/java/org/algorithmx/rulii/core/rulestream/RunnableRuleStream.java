package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.condition.BasicCondition;

import java.util.Arrays;
import java.util.Iterator;

public interface RunnableRuleStream<T> extends Runnable<T>, Iterable<Runnable> {

    /**
     * Returns the Condition (if one exists) to be met before the execution of the Rules.
     *
     * @return pre-check before execution of the Rules.
     */
    BasicCondition getPreCondition();

    Runnable[] getItems();

    /**
     * Size of this RuleStream (i.e. number of runnables in this RuleStream)
     *
     * @return number of Runn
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

}
