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
package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.core.model.Definition;
import org.algorithmx.rulii.core.model.MethodDefinition;
import org.algorithmx.rulii.core.model.SourceDefinition;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.RuleUtils;

public final class RuleStreamDefinition implements Definition {

    // Name of the RuleStream
    private String name;
    // Description of the RuleStream
    private final String description;
    private final SourceDefinition sourceDefinition;
    // PreCondition method details
    private final MethodDefinition preConditionDefinition;

    public RuleStreamDefinition(String name, String description, SourceDefinition sourceDefinition,
                                MethodDefinition preConditionDefinition) {
        super();
        setName(name);
        this.description = description;
        this.sourceDefinition = sourceDefinition;
        this.preConditionDefinition = preConditionDefinition;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public SourceDefinition getSource() {
        return sourceDefinition;
    }

    public MethodDefinition getPreConditionDefinition() {
        return preConditionDefinition;
    }

    void setName(String name) {
        Assert.isTrue(RuleUtils.isValidName(name), "RuleStream name must match ["
                + RuleUtils.NAME_REGEX + "] Given [" + name + "]");
        this.name = name;
    }

    @Override
    public String toString() {
        return "RuleStreamDefinition{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", preConditionDefinition=" + preConditionDefinition +
                '}';
    }
}
