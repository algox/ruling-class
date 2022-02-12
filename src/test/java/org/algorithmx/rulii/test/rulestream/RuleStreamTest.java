package org.algorithmx.rulii.test.rulestream;

import org.algorithmx.rulii.core.function.Function;
import org.algorithmx.rulii.core.rulestream.RuleStream;
import org.algorithmx.rulii.validation.rules.alpha.AlphaValidationRule;
import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;

import static org.algorithmx.rulii.core.action.Actions.action;
import static org.algorithmx.rulii.core.condition.Conditions.condition;
import static org.algorithmx.rulii.core.function.Functions.function;

public class RuleStreamTest {

    public RuleStreamTest() {
        super();
    }

    @Test
    public void test1() {
        RuleStream<Integer> ruleStream = RuleStream.builder()
                .with("firstRuleStream")
                .bind(a -> 1601, b -> 500, c -> "abc")
                .iff(condition((Integer a) -> a >= 200 && a < 350))
                    .run(action((a) -> System.out.println("XXX Hello1! [" + a + "]")))
                .elseIff(condition((Integer a) -> a > 400 && a < 500))
                    .run(action((a) -> System.out.println("XXX Hello2! [" + a + "]")))
                .elseIff(condition((Integer a) -> a > 600 && a < 700))
                    .run(action((a) -> System.out.println("XXX Hello3! [" + a + "]")))
                .elsee()
                    .run(action((a) -> System.out.println("XXX Hello4! [" + a + "]")))
                .endIff()
                .iff(condition((Integer a) -> a >= 200 && a < 350))
                    .bind(x -> "aaa")
                    .bind(values -> Arrays.asList("a", "b", "c", "d", "e"))
                    .run(action(() -> System.out.println("XXX a > 200 && a < 350!")))
                    .iff(condition((Integer a) -> a > 300))
                        .value(a-> 100)
                        .run(action((Object xx) -> System.out.println("XXX Validate")))
                        .validate()
                            .run(new AlphaValidationRule("c"))
                        .endValidate()
                        .forEach(values -> "value")
                            .run(action(value -> System.err.println("XXX Value [" + value + "]")))
                        .endForEach()
                        .scope()
                            .bind(c -> 400)
                        .endScope()
                    .elsee()
                        .run(action(() -> System.out.println("XXX Elsee")))
                        .bind(z -> 123)
                    .endIff()
                .elseIff(condition((Integer a) -> a > 400))
                    .run(action((a) -> System.out.println("XXX a > 400! [" + a + "]")))
                .elsee()
                    .run(action(() -> System.out.println("XXX Main Elsee")))
                .endIff()
                .tryy()
                    .run(action(() -> System.out.println("XXX Try block")))
                    //.run(Action.builder().build(() -> {throw new RuntimeException("Exception");}))
                .catchh(IOException.class)
                    .run(action((ex) -> System.out.println("XXX Caught 1[" + ex + "]")))
                .catchh(Exception.class)
                    .run(action((ex) -> System.out.println("XXX Caught 2[" + ex + "]")))
                .finallyy()
                    .run(action((ex) -> System.out.println("XXX Finally [" + ex + "]")))
                .endTryy()
                .returnn(function(b -> b))
                .build();

        Integer x = ruleStream.run();
        System.err.println(x);

    }
}
