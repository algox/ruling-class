/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2021, Algorithmx Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.algorithmx.rulii.test.ruleset;

import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.action.ActionBuilder;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.condition.ConditionBuilder;
import org.algorithmx.rulii.core.rule.Rule;
import org.algorithmx.rulii.core.rule.RuleBuilder;
import org.algorithmx.rulii.core.ruleset.RuleSet;
import org.algorithmx.rulii.core.ruleset.RuleSetBuilder;
import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;

/**
 * Tests for RuleSets.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class RuleSetTest {

    public RuleSetTest() {
        super();
    }

    @Test
    public void test1() {
        Bindings bindings = Bindings.builder().standard();
        bindings.bind("y", String.class, "");
        bindings.bind("a", String.class, "");
        bindings.bind("b", String.class, "hello");
        bindings.bind("c", Integer.class, 20);
        bindings.bind("x", BigDecimal.class, new BigDecimal("100.00"));

        Rule rule6 = Rule.builder()
                .name("Rule6")
                .given(Condition.TRUE())
                .then(Action.builder().build((Binding<Integer> c) -> c.setValue(c.getValue() + 1)))
                .build();

        RuleSet rules = RuleSetBuilder
                .with("RuleSet1", "Test Rule Set")
                .rule(Rule.builder()
                        .name("Rule1")
                            .given(Condition.builder().build((String y) -> y.equals("")))
                            .then(Action.builder().build((Binding<Integer> c) -> c.setValue(0)))
                        .build())
                .rule(Rule.builder()
                        .name("Rule2")
                            .given(Condition.builder().build((String a, BigDecimal x) -> x != null))
                            .then(Action.builder().build((Binding<Integer> c) -> c.setValue(c.getValue() + 1)))
                        .build())
                .rule(Rule.builder()
                        .name("Rule3")
                            .given(Condition.builder().build((String a, String b, Integer c) -> c == 20 && "hello".equals(b)))
                            .then(Action.builder().build((Binding<Integer> c) -> c.setValue(c.getValue() + 1)))
                        .build())
                .rule(rule6)
                .build();

        Rule rule2 = rules.get("Rule2", Rule.class);
        Rule rule3 = rules.get("Rule3", Rule.class);
        rules.run(bindings);

        Assert.assertNotNull(rule2);
        Assert.assertNotNull(rule3);
        Assert.assertTrue(bindings.getValue("c", Integer.class) == 2);
        Assert.assertTrue(((Condition) rule3.getCondition()).isTrue("", "hello", 20));
    }

    @Test
    public void test2() {
        Bindings bindings = Bindings.builder().standard();
        bindings.bind("y", String.class, "");
        bindings.bind("a", String.class, "");
        bindings.bind("b", String.class, "hello");
        bindings.bind("c", Integer.class, 20);
        bindings.bind("x", BigDecimal.class, new BigDecimal("100.00"));

        RuleSet rules = RuleSetBuilder.with("TestRuleSet", "Sample Test RuleSet using a Class")
                .run(Action.builder().build(() -> System.err.println("XXX Better Pre Action")))
                .rule(Rule.builder()
                        .name("Rule1")
                            .given(Condition.builder().build((String y) -> y.equals("")))
                            .then(Action.builder().build((Binding<Integer> c) -> c.setValue(0)))
                        .build())
                .rule(Rule.builder()
                        .name("Rule2")
                            .given(Condition.builder().build((String a, BigDecimal x) -> x != null))
                            .then(Action.builder().build((Binding<Integer> c) -> c.setValue(c.getValue() + 1)))
                        .build())
                .rule(Rule.builder()
                        .name("Rule3")
                            .given(Condition.builder().build((String a, String b, Integer c) -> c == 20 && "hello".equals(b)))
                            .then(Action.builder().build((Binding<Integer> c) -> c.setValue(c.getValue() + 1)))
                        .build())
                .rule(Rule.builder()
                        .name("Rule6")
                            .given(Condition.TRUE())
                            .then(Action.builder().build((Binding<Integer> c) -> c.setValue(c.getValue() + 1)))
                        .build())
                .run(Action.builder().build(() -> System.err.println("XXX Better Post Action")))
                .build();

        Rule rule2 = rules.get("Rule2", Rule.class);
        Rule rule3 = rules.get("Rule3", Rule.class);
        rules.run(bindings);

        Assert.assertNotNull(rule2);
        Assert.assertNotNull(rule3);
        Assert.assertTrue(bindings.getValue("c", Integer.class) == 2);
        Assert.assertTrue(((Condition) rule3.getCondition()).isTrue("", "hello", 20));
    }
}
