package org.algorithmx.rulii.test.rulestream;

import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.action.ActionExecutionException;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.function.Function;
import org.algorithmx.rulii.core.rulestream.RuleStream;
import org.algorithmx.rulii.validation.rules.alpha.AlphaValidationRule;
import org.junit.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;

public class RuleStreamTest {

    public RuleStreamTest() {
        super();
    }

    @Test
    public void test1() {
        RuleStream<Integer> ruleStream = RuleStream.builder()
                .with("firstRuleStream")
                .bind(a -> 1601, b -> 500, c -> "abc")
                .iff(Condition.builder().build((Integer a) -> a >= 200 && a < 350))
                    .run(Action.builder().build((a) -> System.out.println("XXX Hello1! [" + a + "]")))
                .elseIff(Condition.builder().build((Integer a) -> a > 400 && a < 500))
                    .run(Action.builder().build((a) -> System.out.println("XXX Hello2! [" + a + "]")))
                .elseIff(Condition.builder().build((Integer a) -> a > 600 && a < 700))
                    .run(Action.builder().build((a) -> System.out.println("XXX Hello3! [" + a + "]")))
                .elsee()
                    .run(Action.builder().build((a) -> System.out.println("XXX Hello4! [" + a + "]")))
                .endIff()
                .iff(Condition.builder().build((Integer a) -> a >= 200 && a < 350))
                    .bind(x -> "aaa")
                    .bind(values -> Arrays.asList("a", "b", "c", "d", "e"))
                    .run(Action.builder().build(() -> System.out.println("XXX a > 200 && a < 350!")))
                    .iff(Condition.builder().build((Integer a) -> a > 300))
                        .value(a-> 100)
                        .run(Action.builder().build((Object xx) -> System.out.println("XXX Validate")))
                        .validate()
                            .run(new AlphaValidationRule("c"))
                        .endValidate()
                        .forEach(values -> "value")
                            .run(Action.builder().build(value -> System.err.println("XXX Value [" + value + "]")))
                        .endForEach()
                        .scope()
                            .bind(c -> 400)
                        .endScope()
                    .elsee()
                        .run(Action.builder().build(() -> System.out.println("XXX Elsee")))
                        .bind(z -> 123)
                    .endIff()
                .elseIff(Condition.builder().build((Integer a) -> a > 400))
                    .run(Action.builder().build((a) -> System.out.println("XXX a > 400! [" + a + "]")))
                .elsee()
                    .run(Action.builder().build(() -> System.out.println("XXX Main Elsee")))
                .endIff()
                .tryy()
                    .run(Action.builder().build(() -> System.out.println("XXX Try block")))
                    //.run(Action.builder().build(() -> {throw new RuntimeException("Exception");}))
                .catchh(IOException.class)
                    .run(Action.builder().build((ex) -> System.out.println("XXX Caught 1[" + ex + "]")))
                .catchh(Exception.class)
                    .run(Action.builder().build((ex) -> System.out.println("XXX Caught 2[" + ex + "]")))
                .finallyy()
                    .run(Action.builder().build((ex) -> System.out.println("XXX Finally [" + ex + "]")))
                .endTryy()
                .returnn(Function.builder().build(b -> b))
                .build();

        Integer x = ruleStream.run();
        System.err.println(x);

    }
}
