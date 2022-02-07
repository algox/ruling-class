package org.algorithmx.rulii.test.rulestream;

import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.function.Function;
import org.algorithmx.rulii.core.rulestream.RuleStream;
import org.algorithmx.rulii.validation.rules.alpha.AlphaValidationRule;
import org.junit.Test;

import java.util.Arrays;

public class RuleStreamTest {

    public RuleStreamTest() {
        super();
    }

    @Test
    public void test1() {
        RuleStream<Integer> ruleStream = RuleStream.builder()
                .with("firstRuleStream")
                .bind(a -> 100, b -> 500, c -> "abc")
                .iff(Condition.builder().build((Integer a) -> a >= 200))
                    .bind(x -> "aaa")
                    .bind(values -> Arrays.asList("a", "b", "c", "d", "e"))
                    .run(Action.builder().build(() -> System.out.println("XXX Hello!")))
                    .iff(Condition.builder().build((Integer a) -> a > 300))
                        .value(a-> 100)
                        .run(Action.builder().build(() -> System.out.println("XXX Validate")))
                        .validate()
                            .run(new AlphaValidationRule("c"))
                        .endValidate()
                        .forEach(values -> "value")
                            .run(Action.builder().build(value -> System.err.println("XXX Value [" + value + "]")))
                        .endForEach()
                        .scope("scopeName")
                            .bind(c -> 400)
                        .endScope()
                    .elsee()
                        .run(Action.builder().build(() -> System.out.println("XXX Elsee")))
                        .bind(z -> 123)
                    .endIff()
                .elsee()
                    .run(Action.builder().build(() -> System.out.println("XXX Main Elsee")))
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
