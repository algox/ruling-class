package org.algorithmx.rulii.test.rulestream;

import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.rulestream.RuleStream;
import org.junit.Test;

public class RuleStreamTest {

    public RuleStreamTest() {
        super();
    }

    @Test
    public void test1() {
        RuleStream.builder()
                .with("firstRuleStream")
                .bind((String a) -> 200, (String b) -> 500)
                .iff(Condition.builder().build((Integer a) -> a > 200))
                    .bind(x -> "aaa")
                    .iff(Condition.builder().build((Integer a) -> a > 300))
                        .bind(a-> 100)
                        .scope("scopeName")
                            .bind(c -> 400)
                        .endScope()
                    .elsee()
                        .bind(z -> 123)
                    .endIff()
                .endIff()
                .build();
    }
}
