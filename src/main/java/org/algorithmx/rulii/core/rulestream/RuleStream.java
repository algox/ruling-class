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

import org.algorithmx.rulii.core.Identifiable;
import org.algorithmx.rulii.core.model.DefinitionAware;

/**
 * RuleFlow is a set of Rule related actions.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public interface RuleStream<T> extends Identifiable, RunnableRuleStream<T>, DefinitionAware<RuleStreamDefinition> {

    static RuleStreamBuilderBuilder builder() {
        return RuleStreamBuilderBuilder.getInstance();
    }

    T run() throws RuleStreamExecutionException;

}

