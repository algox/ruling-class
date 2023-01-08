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
package org.algorithmx.rulii.test.bind.match;

import org.algorithmx.rulii.annotation.Description;
import org.algorithmx.rulii.annotation.Param;
import org.algorithmx.rulii.bind.Binding;
import org.algorithmx.rulii.bind.match.MatchByNameAndTypeMatchingStrategy;
import org.algorithmx.rulii.bind.match.MatchByTypeMatchingStrategy;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.function.TriFunction;
import org.algorithmx.rulii.core.model.ParameterDefinition;
import org.algorithmx.rulii.core.model.SourceDefinition;
import org.algorithmx.rulii.util.reflect.LambdaUtils;
import org.algorithmx.rulii.util.TypeReference;
import org.junit.Assert;
import org.junit.Test;

import java.lang.invoke.SerializedLambda;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Binding ParameterDefinition tests.
 *
 * @author Max Arulananthan
 */
public class ParameterDefinitionTest {

    public ParameterDefinitionTest() {
        super();
    }

    @Test
    public void testParameterTypes() throws NoSuchMethodException {
        Method m = TestClass.class.getDeclaredMethod("testMethod0", String.class, List.class, Binding.class, Map.class);
        ParameterDefinition[] parameters = ParameterDefinition.load(m, false, SourceDefinition.build());

        Assert.assertTrue(parameters[0].getType().equals(String.class));
        Assert.assertTrue(parameters[1].getType().equals(new TypeReference<List<Integer>>(){}.getType()));
        Assert.assertTrue(parameters[2].getType().equals(new TypeReference<Binding<List<Integer>>>(){}.getType()));
        Assert.assertTrue(parameters[2].isBindingType());
        Assert.assertTrue(parameters[3].getType().equals(new TypeReference<Map<?, Long>>(){}.getType()));
    }

    @Test
    public void testBindableParameter1() throws NoSuchMethodException {
        Method m = TestClass.class.getDeclaredMethod("testMethod1", int.class, Map.class);
        ParameterDefinition[] parameters = ParameterDefinition.load(m, false, SourceDefinition.build());
        Assert.assertTrue(!parameters[0].isBindingType() && parameters[0].getType().equals(int.class));
        Assert.assertTrue(!parameters[1].isBindingType());
    }

    @Test
    public void testBindableParameter2() throws NoSuchMethodException {
        Method m = TestClass.class.getDeclaredMethod("testMethod2", Binding.class);
        ParameterDefinition[] parameters = ParameterDefinition.load(m, false, SourceDefinition.build());
        Assert.assertTrue(parameters[0].isBindingType() && parameters[0].getUnderlyingType().equals(Integer.class));
    }

    @Test
    public void testBindableParameter3() throws NoSuchMethodException {
        Method m = TestClass.class.getDeclaredMethod("testMethod3", String.class, Integer.class, Binding.class);
        ParameterDefinition[] parameters = ParameterDefinition.load(m, false, SourceDefinition.build());
        Assert.assertTrue(!parameters[0].isBindingType() && parameters[0].getType().equals(String.class));
        Assert.assertTrue(!parameters[1].isBindingType() && parameters[1].getType().equals(Integer.class));
        Assert.assertTrue(parameters[2].isBindingType() && parameters[2].getUnderlyingType().equals(
                new TypeReference<List<Integer>>() {}.getType()));
    }

    @Test
    public void testBindableParameter4() {
        TriFunction<Boolean, Integer, Binding<List<String>>, Optional<Integer>> condition = ((a, b, x) -> a > 10);
        SerializedLambda lambda = LambdaUtils.getSerializedLambda(condition);
        Class c = LambdaUtils.getImplementationClass(lambda);
        Method m = LambdaUtils.getImplementationMethod(lambda, c);
        ParameterDefinition[] parameters = ParameterDefinition.load(m, true, SourceDefinition.build());
        Assert.assertTrue(!parameters[0].isBindingType() && parameters[0].getType().equals(Integer.class));
        Assert.assertTrue(parameters[1].isBindingType() && parameters[1].getUnderlyingType().equals(Object.class));
    }

    @Test
    public void testBindableParameter5() {
        Condition condition = Condition.builder().with((Integer a, Binding<List<String>> b, Integer x) -> a > 10)
                .param(1)
                    .type(new TypeReference<Binding<List<Integer>>>() {}.getType())
                    .build()
                .build();
        ParameterDefinition[] parameters = condition.getDefinition().getParameterDefinitions();
        Assert.assertTrue(!parameters[0].isBindingType() && parameters[0].getType().equals(Integer.class));
        Assert.assertTrue(parameters[1].isBindingType() && parameters[1].getUnderlyingType().equals(new TypeReference<List<Integer>>() {}.getType()));
    }

    @Test
    public void testMethodParamDefinition1() throws NoSuchMethodException {
        Method m = TestClass.class.getDeclaredMethod("testMethod4", Integer.class, Binding.class, Optional.class, String.class);
        ParameterDefinition[] parameters = ParameterDefinition.load(m, false, SourceDefinition.build());
        Assert.assertTrue(parameters[0].getName().equals("arg1"));
        Assert.assertTrue(parameters[0].getType().equals(Integer.class));
        Assert.assertTrue(parameters[0].getDefaultValueText().equals("123"));
    }

    @Test
    public void testMethodParamDefinition2() throws NoSuchMethodException {
        Method m = TestClass.class.getDeclaredMethod("testMethod4", Integer.class, Binding.class, Optional.class, String.class);
        ParameterDefinition[] parameters = ParameterDefinition.load(m, false, SourceDefinition.build());
        Assert.assertTrue(parameters[1].getName().equals("arg2"));
        Assert.assertTrue(parameters[1].getType().equals(new TypeReference<Binding<Integer>>(){}.getType()));
        Assert.assertTrue(parameters[1].getDefaultValueText() == null);
        Assert.assertTrue(parameters[1].isBindingType());
        Assert.assertTrue(parameters[1].getUnderlyingType().equals(Integer.class));
    }

    @Test
    public void testMethodParamDefinition3() throws NoSuchMethodException {
        Method m = TestClass.class.getDeclaredMethod("testMethod4", Integer.class, Binding.class, Optional.class, String.class);
        ParameterDefinition[] parameters = ParameterDefinition.load(m, false, SourceDefinition.build());
        Assert.assertTrue(parameters[2].getName().equals("arg3"));
        Assert.assertTrue(parameters[2].getType().equals(new TypeReference<Optional<String>>(){}.getType()));
        Assert.assertTrue(parameters[2].getDefaultValueText() == null);
        Assert.assertTrue(!parameters[2].isBindingType());
        Assert.assertTrue(parameters[2].isOptionalType());
        Assert.assertTrue(parameters[2].getUnderlyingType().equals(String.class));
        Assert.assertTrue(parameters[2].getMatchUsing() == null);
    }

    @Test
    public void testMethodParamDefinition4() throws NoSuchMethodException {
        Method m = TestClass.class.getDeclaredMethod("testMethod4", Integer.class, Binding.class, Optional.class, String.class);
        ParameterDefinition[] parameters = ParameterDefinition.load(m, false, SourceDefinition.build());
        Assert.assertTrue(parameters[3].getName().equals("arg4"));
        Assert.assertTrue(parameters[3].getType().equals(String.class));
        Assert.assertTrue(parameters[3].getDefaultValueText() == null);
        Assert.assertTrue(!parameters[3].isBindingType());
        Assert.assertTrue(!parameters[3].isOptionalType());
        Assert.assertTrue(parameters[3].getMatchUsing().equals(MatchByNameAndTypeMatchingStrategy.class));
        Assert.assertTrue(parameters[3].getUnderlyingType().equals(String.class));
    }

    @Test
    public void testMethodParamDefinition5() throws NoSuchMethodException {
        Method m = TestClass.class.getDeclaredMethod("testMethod5", BigDecimal.class, BigDecimal.class);
        ParameterDefinition[] parameters = ParameterDefinition.load(m, false, SourceDefinition.build());
        Assert.assertTrue(parameters[0].getName().equals("salary1"));
        Assert.assertTrue(parameters[0].getDescription() == null);
        Assert.assertTrue(parameters[1].getName().equals("salary2"));
        Assert.assertTrue(parameters[1].getDescription().equals("salary 2"));
    }

    @Test
    public void testMethodParamDefinition6() throws NoSuchMethodException {
        Method m = TestClass.class.getDeclaredMethod("testMethod6", BigDecimal.class, Binding.class, Optional.class);
        ParameterDefinition[] parameters = ParameterDefinition.load(m, false, SourceDefinition.build());
        Assert.assertTrue(parameters[0].getName().equals("salary1"));
        Assert.assertTrue(parameters[0].getDefaultValueText().equals("0.00"));
        Assert.assertFalse(parameters[0].isMatchSpecified());
        Assert.assertFalse(parameters[0].isBindingType());
        Assert.assertFalse(parameters[0].isOptionalType());

        Assert.assertTrue(parameters[1].getName().equals("salary2"));
        Assert.assertTrue(parameters[1].getDefaultValueText() == null);
        Assert.assertTrue(parameters[1].isMatchSpecified());
        Assert.assertTrue(parameters[1].isBindingType());
        Assert.assertFalse(parameters[1].isOptionalType());

        Assert.assertTrue(parameters[2].getName().equals("firstName"));
        Assert.assertTrue(parameters[2].getDefaultValueText() == null);
        Assert.assertFalse(parameters[2].isMatchSpecified());
        Assert.assertFalse(parameters[2].isBindingType());
        Assert.assertTrue(parameters[2].isOptionalType());
    }

    @Test
    public void testMethodParamDefinition7() throws NoSuchMethodException {
        Condition condition = Condition.builder().with((@Param(defaultValue = "123") Integer num,
                Binding<Integer> bind, Optional<String> opt,
                @Param(matchUsing = MatchByNameAndTypeMatchingStrategy.class) String match) -> true).build();

        Assert.assertTrue(LambdaUtils.isLambda(condition.getTarget()));
        SerializedLambda lambda = LambdaUtils.getSafeSerializedLambda(condition.getTarget());
        Assert.assertNotNull(lambda);
        Class<?> implClass = LambdaUtils.getImplementationClass(lambda);
        Assert.assertNotNull(implClass);
        Method m = LambdaUtils.getImplementationMethod(lambda, implClass);
        Assert.assertNotNull(m);

        ParameterDefinition[] parameters = ParameterDefinition.load(m, true, SourceDefinition.build());
        Assert.assertTrue(parameters[0].getName().equals("num"));
        Assert.assertTrue(parameters[1].getName().equals("bind"));
        Assert.assertTrue(parameters[2].getName().equals("opt"));
        Assert.assertTrue(parameters[3].getName().equals("match"));
        Assert.assertTrue(parameters[1].isBindingType());
        Assert.assertFalse(parameters[0].isOptionalType());
        Assert.assertTrue(parameters[2].isOptionalType());
    }

    private static class TestClass {

        public boolean testMethod0(String a, List<Integer> b, Binding<List<Integer>> c, Map<?, Long> d) {
            return true;
        }

        public void testMethod1(int a, Map<String, Integer> values) {}

        public boolean testMethod2(Binding<Integer> x) {
            return true;
        }

        public boolean testMethod3(String a, Integer b, Binding<List<Integer>> x) {
            return true;
        }

        public void testMethod4(@Param(defaultValue = "123") Integer arg1,
                                Binding<Integer> arg2, Optional<String> arg3,
                                @Param(matchUsing = MatchByNameAndTypeMatchingStrategy.class) String arg4) {}

        public void testMethod5(@Param("salary1") BigDecimal arg1,
                                @Param(name = "salary2") @Description("salary 2") BigDecimal arg2) {}

        public void testMethod6(@Param(value = "salary1", defaultValue = "0.00") BigDecimal arg1,
                                @Param(value = "salary2", matchUsing = MatchByTypeMatchingStrategy.class) Binding<BigDecimal> arg2,
                                Optional<String> firstName) {}
    }
}
