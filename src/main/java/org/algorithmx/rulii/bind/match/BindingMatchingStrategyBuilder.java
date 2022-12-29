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
package org.algorithmx.rulii.bind.match;

import org.algorithmx.rulii.lib.spring.util.Assert;

/**
 * BindingMatchingStrategy Builder.
 *
 * @author Max Arulananthan
 * @since 1.0
 * @see BindingMatchingStrategy
 */
public final class BindingMatchingStrategyBuilder {

    private BindingMatchingStrategyType type = BindingMatchingStrategyType.MATCH_BY_NAME_THEN_BY_NON_JVM_TYPE;

    public BindingMatchingStrategyBuilder() {
        this(BindingMatchingStrategyType.getDefault());
    }

    public BindingMatchingStrategyBuilder(BindingMatchingStrategyType type) {
        super();
        Assert.notNull(type, "type cannot be null.");
        this.type = type;
    }

    /**
     * Desired type.
     * @param type matching strategy type.
     * @return this for fluency.
     */
    public BindingMatchingStrategyBuilder type(BindingMatchingStrategyType type) {
        this.type = type;
        return this;
    }

    /**
     * Use match by name strategy.
     *
     * @return this for fluency.
     */
    public BindingMatchingStrategyBuilder matchByName() {
        this.type = BindingMatchingStrategyType.MATCH_BY_NAME;
        return this;
    }

    /**
     * Use match by type strategy.
     *
     * @return this for fluency.
     */
    public BindingMatchingStrategyBuilder matchByType() {
        this.type = BindingMatchingStrategyType.MATCH_BY_TYPE;
        return this;
    }

    /**
     * Use match by name and type strategy.
     *
     * @return this for fluency.
     */
    public BindingMatchingStrategyBuilder matchByNameAndType() {
        this.type = BindingMatchingStrategyType.MATCH_BY_NAME_AND_TYPE;
        return this;
    }

    /**
     * Use match by name first if none are found then use type.
     *
     * @return this for fluency.
     */
    public BindingMatchingStrategyBuilder matchByNameThenByType() {
        this.type = BindingMatchingStrategyType.MATCH_BY_NAME_THEN_BY_TYPE;
        return this;
    }

    /**
     * Use match by name and type first if none are found then use just type.
     *
     * @return this for fluency.
     */
    public BindingMatchingStrategyBuilder matchByNameAndTypeThenByJustType() {
        this.type = BindingMatchingStrategyType.MATCH_BY_NAME_AND_TYPE_THEN_BY_JUST_BY_TYPE;
        return this;
    }

    /**
     * Use match by name first if none are found then use type (for non-primordial classes. Ex: String, Integer, List etc).
     * This is the default strategy used by Rulii.
     *
     * @return this for fluency.
     */
    public BindingMatchingStrategyBuilder matchByNameThenByNonJvmType() {
        this.type = BindingMatchingStrategyType.MATCH_BY_NAME_THEN_BY_NON_JVM_TYPE;
        return this;
    }

    /**
     * Builds the BindingMatchingStrategy.
     * @return BindingMatchingStrategy.
     */
    public BindingMatchingStrategy build() {
        return type.getStrategy();
    }
}
