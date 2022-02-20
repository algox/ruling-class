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

package org.algorithmx.rulii.core.rulestream.scope;

import org.algorithmx.rulii.core.rulestream.ChildRuleStreamBuilder;
import org.algorithmx.rulii.core.rulestream.RuleStreamBuilder;

public class ScopeStreamBuilder<P extends RuleStreamBuilder> extends ChildRuleStreamBuilder<P, ScopeStreamBuilder<P>> {

    public ScopeStreamBuilder(P parent) {
        super(parent);
    }

    @Override
    public ScopeStreamBuilder<P> getBuilder() {
        return this;
    }

    public P endScope() {
        return end();
    }

    @Override
    protected boolean requiresScope() {
        return true;
    }

    @Override
    protected String getName() {
        return "scope";
    }

    @Override
    protected String getDescription() {
        return "scope()";
    }
}
