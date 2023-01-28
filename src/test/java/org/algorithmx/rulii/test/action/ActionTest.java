/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2023, Algorithmx Inc.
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
package org.algorithmx.rulii.test.action;

import org.algorithmx.rulii.annotation.Order;
import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.bind.InvalidBindingException;
import org.algorithmx.rulii.context.RuleContext;
import org.algorithmx.rulii.lang.ParameterMismatchException;
import org.algorithmx.rulii.lang.action.Action;
import org.algorithmx.rulii.model.UnrulyException;
import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.algorithmx.rulii.lang.action.Actions.action;

/**
 * Action related tests.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class ActionTest {

    public ActionTest() {
        super();
    }

    @Test
    public void test1() {
        Action action = Action.builder().with((String arg1, String arg2) -> {
            Assert.assertNull(arg1);
            Assert.assertNull(arg2);
        }).build();
        action.run();
    }

    @Test
    public void test2() {
        Action action = Action.builder().with((String arg1, String arg2) -> {
            Assert.assertEquals("a", arg1);
            Assert.assertEquals("b", arg2);
        }).build();

        action.run(arg1 -> "a", arg2 -> "b");
    }

    @Test(expected = ParameterMismatchException.class)
    public void test3() {
        Action action = Action.builder().with((String arg1, String arg2) -> {}).build();
        action.run(arg1 -> 123, arg2 -> 12);
    }

    @Test
    public void test4() {
        Action action = action((String var1, Optional<String> var2, Optional<BigDecimal> var3) -> {
            Assert.assertEquals(var1, "a");
            Assert.assertEquals(var2, Optional.empty());
            Assert.assertEquals(var3.get(), new BigDecimal("10.00"));
        });

        action.run(RuleContext.builder().with(var1 -> "a", var3 -> new BigDecimal("10.00")).build());
    }

    @Test
    public void test5() {
        Action action = action((Byte var1, Boolean var2, Character var3, Double var4, Float var5, Integer var6, Long var7, Short var8) -> {
            Assert.assertTrue(var1 == 2);
            Assert.assertEquals(var2, true);
            Assert.assertTrue(var3 == 'c');
            Assert.assertTrue(var4 == 100.100);
            Assert.assertTrue(var5 == 10.10f);
            Assert.assertTrue(var6 == 10);
            Assert.assertTrue(var7 == 10000788);
            Assert.assertTrue(var8 == 200);
        });


        action.run(RuleContext.builder().with(var1 -> "2", var2-> "true", var3 -> 'c', var4 -> "100.100",
                var5 -> "10.10", var6 -> "10", var7 -> "10000788", var8 -> "200").build());
    }

    @Test
    public void test6() {
        Action[] actions = Action.builder().build(new ActionContainer());

        actions[0].run();
        actions[1].run(RuleContext.builder().with(var3 -> new BigDecimal("10.00")).build());
        actions[2].run(arg1 -> "a", arg2 -> "b");
        actions[3].run();
    }

    @Test(expected = ParameterMismatchException.class)
    public void test7() {
        Action[] actions = Action.builder().build(new ActionContainer());

        actions[3].run(arg1 -> 123, arg2 -> 12);
    }

    @Test
    public void test8() {
        Action[] actions = Action.builder().build(new ActionContainer());
        // Test Order
        Assert.assertTrue(actions[0].getName().equals("action4"));
        Assert.assertTrue(actions[1].getName().equals("action3"));
        Assert.assertTrue(actions[2].getName().equals("action2"));
        Assert.assertTrue(actions[3].getName().equals("action1"));
    }

    @Test(expected = UnrulyException.class)
    public void test9() {
        Action[] actions = Action.builder().build(new ActionContainer());
        actions[4].run();
    }

    @Test
    public void test10() {
        Action[] actions = Action.builder().build(new ActionContainer());
        Bindings bindings = Bindings.builder().standard(var9 -> new BigDecimal("0.00"));
        actions[4].run(bindings);
        Assert.assertEquals(bindings.getValue("var9"), new BigDecimal("400.00"));
    }

    @Test(expected = InvalidBindingException.class)
    public void test11() {
        Action[] actions = Action.builder().build(new ActionContainer());
        Bindings bindings = Bindings.builder().standard();
        bindings.bind(Binding.builder().constant("arg9", new BigDecimal("0.00")));
        actions[4].run(bindings);
    }

    private static class ActionContainer {

        public ActionContainer() {
            super();
        }

        @org.algorithmx.rulii.annotation.Action @Order(4)
        public void action1(String arg1, String arg2) {
            Assert.assertNull(arg1);
            Assert.assertNull(arg2);
        }

        @org.algorithmx.rulii.annotation.Action @Order(3)
        public void action2(String arg1, String arg2, Integer arg3) {
            Assert.assertEquals("a", arg1);
            Assert.assertEquals("b", arg2);
        }

        @org.algorithmx.rulii.annotation.Action @Order(2)
        public void action3(int var1, Optional<String> var2, Optional<BigDecimal> var3) {
            Assert.assertEquals(var1, 0);
            Assert.assertEquals(var2, Optional.empty());
            Assert.assertEquals(var3.get(), new BigDecimal("10.00"));
        }

        @org.algorithmx.rulii.annotation.Action @Order(1)
        public void action4(byte var1, boolean var2, char var3, double var4, float var5, int var6, long var7, short var8) {
            Assert.assertTrue(var1 == 0);
            Assert.assertEquals(var2, false);
            Assert.assertTrue(var4 == 0);
            Assert.assertTrue(var5 == 0f);
            Assert.assertTrue(var6 == 0);
            Assert.assertTrue(var7 == 0l);
            Assert.assertTrue(var8 == 0);
        }

        @org.algorithmx.rulii.annotation.Action
        public void action5(Binding<BigDecimal> var9) {
            var9.setValue(new BigDecimal("400.00"));
        }
    }
}
