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
import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.condition.SimpleCondition;

import java.util.Arrays;
import java.util.Iterator;

/**
 * RuleFlow is a set of Rule related actions.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public interface RuleStream extends Runnable<Void>, Identifiable, Iterable<Runnable> {

    static RuleStreamBuilderBuilder builder() {
        return RuleStreamBuilderBuilder.getInstance();
    }

    Void run() throws RuleStreamExecutionException;

    /**
     * Ruleset name.
     *
     * @return name.
     */
    String getName();

    /**
     * RuleSet description.
     *
     * @return description.
     */
    String getDescription();

    /**
     * Returns the Condition (if one exists) to be met before the execution of the Rules.
     *
     * @return pre-check before execution of the Rules.
     */
    SimpleCondition getPreCondition();

    Runnable[] getItems();

    /**
     * Size of this RuleStream (i.e. number of runnables in this RuleStream)
     *
     * @return number of Runn
     * ables in this RuleStream.
     */
    default int size() {
        return getItems() == null ? 0 : getItems().length;
    }

    default boolean isEmpty() {
        return size() == 0;
    }

    @Override
    default Iterator<Runnable> iterator() {
        return Arrays.stream(getItems()).iterator();
    }

}

