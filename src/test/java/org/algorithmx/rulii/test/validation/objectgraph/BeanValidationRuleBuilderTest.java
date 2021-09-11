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

package org.algorithmx.rulii.test.validation.objectgraph;

import org.algorithmx.rulii.core.action.ActionBuilder;
import org.algorithmx.rulii.core.condition.ConditionBuilder;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.context.RuleContextBuilder;
import org.algorithmx.rulii.core.rule.RuleBuilder;
import org.algorithmx.rulii.core.ruleset.RuleSet;
import org.algorithmx.rulii.core.ruleset.RuleSetBuilder;
import org.algorithmx.rulii.validation.RuleViolationBuilder;
import org.algorithmx.rulii.validation.RuleViolations;
import org.algorithmx.rulii.validation.Severity;
import org.algorithmx.rulii.validation.beans.BeanHolder;
import org.algorithmx.rulii.validation.beans.BeanValidator;
import org.algorithmx.rulii.validation.rules.blank.BlankValidationRule;
import org.algorithmx.rulii.validation.rules.notnull.NotNull;
import org.junit.Test;

import java.math.BigDecimal;

public class BeanValidationRuleBuilderTest {

    public BeanValidationRuleBuilderTest() {
        super();
    }

    //@Test
    public void test1() {
        Person person = TestData.createPerson1();
        RuleContext context = RuleContextBuilder.empty();
        context.getRuleRegistry().register(createAddressRuleSet());

        BeanValidator validator = new BeanValidator();
        RuleViolations violations = validator.validate(context, person, new BeanHolder(person, Person.class));
        System.err.println(violations);
        //Assert.assertTrue(violations.size() == 10);
    }

    @Test
    public void test2() {
        RuleContext context = RuleContextBuilder.empty();
        BeanValidator validator = new BeanValidator();
        Persona person = new Persona();
        person.jobs = new Employment[1];
        person.jobs[0] = new Employment("1", "Uber", new BigDecimal("120000"), null);
        RuleViolations violations = validator.validate(context, person, new BeanHolder(person, Persona.class));
        System.err.println(violations);
    }

    private static class Persona {

        @NotNull
        private String id = "123";
        @Annotation2
        private String firstName = "Michael";
        @Annotation5
        private String lastName = "Jordan";
        //@Annotation1(integer = 4, fraction = 5) //@Validate //@Rules(ruleSet = "jobRules")
        private Employment[] jobs;

    }

    private RuleSet createAddressRuleSet() {
        RuleSet result = RuleSetBuilder.with("addressRules")
                .rule(RuleBuilder
                        .name("rule1")
                        .given(ConditionBuilder.build((String streetNumber) -> streetNumber.length() > 1))
                        .otherwise(ActionBuilder.build((String streetNumber, RuleViolations violations) -> {
                            RuleViolationBuilder builder = RuleViolationBuilder
                                    .with("MinStreetNumberRule")
                                    .errorCode("error.101")
                                    .param("streetNumber", streetNumber);
                            violations.add(builder.build());
                        }))
                        .build())
                .rule(RuleBuilder
                        .name("rule2")
                        .given(ConditionBuilder.build((String city, String state) -> city != null && state != null))
                        .otherwise(ActionBuilder.build((String city, String state, RuleViolations violations) -> {
                            violations.add(RuleViolationBuilder
                                    .with("CityStateCannotBeNullRule")
                                    .errorCode("error.102")
                                    .param("city", city)
                                    .param("state", state)
                                    .build());
                        }))
                        .build())
                .rule(RuleBuilder.with(new BlankValidationRule("country", "error.102",
                        Severity.ERROR, "Country must be blank"))
                        .build())
                .build();

        return result;
    }

    /*@Test
    public void test2() {
        BeanValidationRules rules = BeanValidationRuleBuilder.with(Person.class)
                .loadAnnotatedFields()
                .loadAnnotatedMethods()
                .build();
        System.err.println(rules);
    }

    @Test
    public void test3() throws NoSuchFieldException {
        Field field = TestClass.class.getDeclaredField("field4");

        MergedAnnotations.from(field, MergedAnnotations.SearchStrategy.DIRECT).stream(ValidationRule.class)
                .forEach(a -> System.err.println(a.getMetaSource().synthesize()));
    }

    @Test
    public void test4() throws NoSuchMethodException {
        Method method = Person.class.getDeclaredMethod("add", Car.class);

        Annotation[][] parameterAnnotations = method.getParameterAnnotations();

        for (int i = 0; i < parameterAnnotations.length; i++) {
            MergedAnnotations.from(method, parameterAnnotations[i], RepeatableContainers.standardRepeatables())
                    .stream(ValidationRule.class).forEach(a -> System.err.println(a.getMetaSource().synthesize()));
        }
    }*/
}
