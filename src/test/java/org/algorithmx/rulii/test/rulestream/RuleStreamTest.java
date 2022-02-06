package org.algorithmx.rulii.test.rulestream;

import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.function.Function;
import org.algorithmx.rulii.core.rule.Rule;
import org.algorithmx.rulii.core.rulestream.RuleStream;
import org.algorithmx.rulii.validation.rules.alpha.AlphaValidationRule;
import org.junit.Test;

public class RuleStreamTest {

    public RuleStreamTest() {
        super();
    }

    @Test
    public void test1() {
        RuleStream<Integer> ruleStream = RuleStream.builder()
                .with("firstRuleStream")
                .bind(a -> 300, b -> 500, c -> "^&*^")
                .iff(Condition.builder().build((Integer a) -> a >= 200))
                    .bind(x -> "aaa")
                    .run(Action.builder().build(() -> System.out.println("XXX Hello!")))
                    .iff(Condition.builder().build((Integer a) -> a >= 300))
                        .value(a-> 100)
                        .run(Action.builder().build(() -> System.out.println("XXX Validate")))
                        .validate()
                            .run(new AlphaValidationRule("c"))
                        .endValidate()
                        .scope("scopeName")
                            .bind(c -> 400)
                        .endScope()
                    .elsee()
                        .bind(z -> 123)
                    .endIff()
                .endIff()
                .returnn(Function.builder().build(b -> b))
                .build();

        try {
            Integer x = ruleStream.run();
            System.err.println(x);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
