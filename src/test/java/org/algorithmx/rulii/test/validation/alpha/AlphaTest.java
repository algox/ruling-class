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

package org.algorithmx.rulii.test.validation.alpha;

import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.context.RuleContextBuilder;
import org.algorithmx.rulii.validation.RuleViolations;
import org.algorithmx.rulii.validation.beans.BeanHolder;
import org.algorithmx.rulii.validation.beans.BeanValidator;
import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;

public class AlphaTest {

    public AlphaTest() {
        super();
    }

    @Test
    public void test1() {
        RuleContext context = RuleContext.builder().build();
        BeanValidator validator = BeanValidator.create();

        AlphaTestClass1 alphaTest1 = new AlphaTestClass1();
        alphaTest1.setField1("$");
        alphaTest1.setValues(Arrays.asList("$$", "b", "c"));

        RuleViolations violations = validator.validate(context, alphaTest1, new BeanHolder(alphaTest1, AlphaTestClass1.class));
        Assert.assertTrue(violations.size() == 2);
    }
}
