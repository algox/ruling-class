package org.algorithmx.rulii.core.stream;

import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.condition.ConditionBuilder;

public interface RuleFlowBuilder extends FlowBuilder {

    default void build() {

    }

    public static void main(String[] args) {
        RuleFlowBuilder builder = null;

        builder.bind(a -> "123")
                .iff(Condition.builder().build((String a) -> a.equals("abc")))
                    .bind(b -> 123)
                .endIff();
    }
}
