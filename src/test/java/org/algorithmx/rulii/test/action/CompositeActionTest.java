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

import static org.algorithmx.rulii.lang.action.Actions.action;
import static org.algorithmx.rulii.lang.condition.Conditions.condition;
/**
 * CompositeAction related tests.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class CompositeActionTest {

    public CompositeActionTest() {
        super();
    }

    @Test
    public void test1() {
        Action action = Action.builder().with((Binding<String> arg1) -> {
                    Assert.assertEquals("a", arg1.getValue());
                    arg1.setValue("b");
                }).build()
                .andThen(Action.builder().with((Binding<String> arg1) -> {
                    Assert.assertEquals("b", arg1.getValue());
                    arg1.setValue("c");
                }).build())
                .andThen(Action.builder().with((Binding<String> arg1) -> {
                    Assert.assertEquals("c", arg1.getValue());
                    arg1.setValue("d");
                }).build())
                .andThen(action((Binding<String> arg1) -> {
                    Assert.assertEquals("d", arg1.getValue());
                    arg1.setValue("e");
                }))
                .build();

        Bindings bindings = Bindings.builder().standard(arg1 -> "a");
        action.run(bindings);
        Assert.assertEquals("e", bindings.getValue("arg1"));
    }

    @Test
    public void test2() {
        Action action = Action.builder().with((Binding<String> arg1) -> {
                    Assert.assertEquals("a", arg1.getValue());
                    arg1.setValue("b");
                }).build()
                .andThen(Action.builder().with((Binding<String> arg1) -> {
                            Assert.assertEquals("b", arg1.getValue());
                            arg1.setValue("c");
                        }).build().andThen(Action.builder().with((Binding<String> arg1) -> {
                            Assert.assertEquals("c", arg1.getValue());
                            arg1.setValue("d");
                        }).build().andThen(action((Binding<String> arg1) -> {
                            Assert.assertEquals("d", arg1.getValue());
                            arg1.setValue("e");
                        })).build())
                        .build())
                .build();

        Bindings bindings = Bindings.builder().standard(arg1 -> "a");
        action.run(bindings);
        Assert.assertEquals("e", bindings.getValue("arg1"));
    }

    @Test
    public void test3() {
        Action action = Action.builder().with((Binding arg1) -> {
                    Assert.assertEquals("a", arg1.getValue());
                    arg1.setValue(new BigDecimal("100"));
                }).build()
                .onError(InvalidBindingException.class, action((InvalidBindingException ex, Binding arg1) -> arg1.setValue("b")))
                .build();

        Bindings bindings = Bindings.builder().standard(arg1 -> "a");
        action.run(bindings);
        Assert.assertEquals("b", bindings.getValue("arg1"));
    }

    @Test
    public void test4() {
        Action action = Action.builder().with((Binding<Integer> arg1) -> {
                    Assert.assertEquals(0, (int) arg1.getValue());
                    arg1.setValue(200);
                }).build()
                .andThen(condition((Integer arg1) -> arg1 > 10), action((Binding<Integer> arg2) -> arg2.setValue(1)))
                .andThen(condition((Integer arg1) -> arg1 > 100), action((Binding<Integer> arg3) -> arg3.setValue(1)))
                .andThen(condition((Integer arg1) -> arg1 > 200), action((Binding<Integer> arg4) -> arg4.setValue(1)))
                .build();

        Bindings bindings = Bindings.builder().standard(arg1 -> 0, arg2 -> 0, arg3 -> 0, arg4 -> 0);
        action.run(bindings);

        Assert.assertEquals(200, (int) bindings.getValue("arg1"));
        Assert.assertEquals(1, (int) bindings.getValue("arg2"));
        Assert.assertEquals(1, (int) bindings.getValue("arg3"));
        Assert.assertEquals(0, (int) bindings.getValue("arg4"));
    }

    @Test
    public void test5() {
        Action action = action((Binding<Integer> arg1) -> {
            Assert.assertEquals(0, (int) arg1.getValue());
            arg1.setValue(200);
        })
                .andThen(condition((Integer arg1) -> arg1 > 10), action((Binding<Integer> arg2) -> arg2.setValue(1)))
                .andThen(condition((Integer arg1) -> arg1 > 100), action((Binding<Integer> arg3) -> arg3.setValue(1)))
                .andThen(condition((Integer arg1) -> arg1 > 200), action((Binding<Integer> arg4) -> arg4.setValue(1)))
                .build();

        Bindings bindings = Bindings.builder().standard(arg1 -> 0, arg2 -> 0, arg3 -> 0, arg4 -> 0);
        action.run(bindings);

        Assert.assertEquals(200, (int) bindings.getValue("arg1"));
        Assert.assertEquals(1, (int) bindings.getValue("arg2"));
        Assert.assertEquals(1, (int) bindings.getValue("arg3"));
        Assert.assertEquals(0, (int) bindings.getValue("arg4"));
    }

    @Test
    public void test6() {
        Action action = action((Binding<Integer> arg1) -> {
            Assert.assertEquals(0, (int) arg1.getValue());
            arg1.setValue(200);
        }).andThen(action((Binding<Integer> arg1) -> {
            Assert.assertEquals(200, (int) arg1.getValue());
            arg1.setValue(300);
        })).build();

        Bindings bindings = Bindings.builder().standard(arg1 -> 0);
        action.run(bindings);

        Assert.assertEquals(300, (int) bindings.getValue("arg1"));
    }

    @Test(expected = UnrulyException.class)
    public void test7() {
        Action action = action((Binding<Integer> arg1) -> {
            arg1.getValue();
        });

        Bindings bindings = Bindings.builder().standard();
        action.run(bindings);
    }

    @Test()
    public void test8() {
        Action action = action((Binding<Integer> arg1) -> {
            arg1.getValue();
        }).onError(UnrulyException.class, action((RuleContext ruleContext) -> {
            ruleContext.getBindings().getGlobalScope().bind(arg1 -> 200);
        })).build()
                .andThen(action((Integer arg1) -> Assert.assertEquals(200, (int) arg1))).build();

        Bindings bindings = Bindings.builder().standard();
        action.run(bindings);
    }

    @Test()
    public void test9() {
        Action action = action((Binding<Integer> arg1) -> {
            arg1.getValue();
        }).onError(UnrulyException.class, "ex", action((UnrulyException e) -> {
            Assert.assertEquals(e.getCause().getClass(), NullPointerException.class);
        })).build();

        Bindings bindings = Bindings.builder().standard();
        action.run(bindings);
    }

    @Test()
    public void test10() {
        Action action = action((BigDecimal arg1) -> {
            throw new NullPointerException();
        }).onError(ParameterMismatchException.class, "ex", action((Binding<Integer> arg1) -> {
            arg1.setValue(100);
        })).onError(NullPointerException.class, "ex", action((Binding<Integer> arg1) -> {
            arg1.setValue(200);
        })).build();

        Bindings bindings = Bindings.builder().standard(arg1 -> 0);
        action.run(bindings);

        Assert.assertEquals(100, (int) bindings.getValue("arg1"));
    }
}
