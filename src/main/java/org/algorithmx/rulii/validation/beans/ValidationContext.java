/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2022, Algorithmx Inc.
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

package org.algorithmx.rulii.validation.beans;

import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.validation.RuleViolations;
import org.algorithmx.rulii.validation.graph.GraphContext;

import java.util.HashMap;
import java.util.Map;

public class ValidationContext implements GraphContext {

    private final Map<Integer, Bindings> beanScopes = new HashMap<>();
    private final RuleContext ruleContext;
    private final RuleViolations violations;

    public ValidationContext(RuleContext ruleContext, RuleViolations violations) {
        super();
        Assert.notNull(ruleContext, "ruleContext cannot be null.");
        Assert.notNull(violations, "violations cannot be null.");
        this.ruleContext = ruleContext;
        this.violations = violations;
    }

    public Map<Integer, Bindings> getBeanScopes() {
        return beanScopes;
    }

    public RuleContext getRuleContext() {
        return ruleContext;
    }

    public RuleViolations getViolations() {
        return violations;
    }

    @Override
    public String toString() {
        return "ValidationContext{" +
                "beanScopes=" + beanScopes +
                ", ruleContext=" + ruleContext +
                ", violations=" + violations +
                '}';
    }
}
