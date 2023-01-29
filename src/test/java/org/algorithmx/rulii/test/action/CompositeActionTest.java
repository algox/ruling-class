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
import org.algorithmx.rulii.lang.action.Action;
import org.junit.Assert;
import org.junit.Test;

import static org.algorithmx.rulii.lang.action.Actions.*;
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
        })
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
}
