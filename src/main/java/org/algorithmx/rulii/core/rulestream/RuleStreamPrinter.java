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

import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.lib.spring.util.Assert;

public final class RuleStreamPrinter {

    private RuleStreamPrinter() {
        super();
    }

    public static String prettyPrint(RunnableRuleStream stream) {
        Assert.notNull(stream, "stream cannot be null.");
        return prettyPrint(0, stream);
    }

    public static String prettyPrint(int tabIndex, RunnableRuleStream stream) {
        StringBuilder result = new StringBuilder();

        result.append(print(tabIndex, stream.getDescription()));
        result.append(print(tabIndex, System.lineSeparator()));

        tabIndex++;

        for (int i = 0; i < stream.getItems().length; i++) {
            Runnable runnable = stream.getItems()[i];

            if (runnable instanceof RunnableRuleStream) {
                result.append(prettyPrint(tabIndex, (RunnableRuleStream) runnable));
            } else {
                result.append(print(tabIndex, runnable.getDescription()));
            }

            if (i < stream.getItems().length - 1)
            result.append(print(tabIndex, System.lineSeparator()));
        }

        return result.toString();
    }

    private static String print(int tabIndex, String text) {
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < tabIndex; i++) {
            builder.append("\t");
        }

        builder.append(text);
        return builder.toString();
    }
}
