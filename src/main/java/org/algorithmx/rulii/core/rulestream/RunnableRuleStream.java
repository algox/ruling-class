package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.bind.ReservedBindings;
import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.lib.spring.util.Assert;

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

}
