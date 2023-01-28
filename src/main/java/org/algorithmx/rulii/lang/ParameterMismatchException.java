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
package org.algorithmx.rulii.lang;

import org.algorithmx.rulii.lib.apache.reflect.TypeUtils;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.bind.match.ParameterMatch;
import org.algorithmx.rulii.model.UnrulyException;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Thrown if a ClassCastException is thrown during method execution.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class ParameterMismatchException extends UnrulyException {

    private final Method method;
    private final ParameterMatch[] matches;
    private final Object[] args;

    public ParameterMismatchException(Method method, ParameterMatch[] matches, Object[] args, ClassCastException e) {
        super(e);
        Assert.notNull(method, "method cannot be null");
        Assert.notNull(matches, "matches cannot be null");
        Assert.notNull(args, "args cannot be null");
        this.method = method;
        this.matches = matches;
        this.args = args;
    }

    public Method getMethod() {
        return method;
    }

    public ParameterMatch[] getMatches() {
        return matches;
    }

    public Object[] getArgs() {
        return args;
    }

    @Override
    public String getMessage() {
        return "Parameter mismatch trying to execute Action [" + method
                + "] with arguments [" + Arrays.toString(args) + "]" + System.lineSeparator()
                + findMismatches(matches, args);
    }

    private static String findMismatches(ParameterMatch[] matches, Object[] args) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < matches.length; i++) {
            if (i > args.length-1 || args[i] == null || matches[i] == null || !matches[i].isMatched()) continue;

            if (!TypeUtils.isAssignable(args[i].getClass(), matches[i].getDefinition().getType())) {
                result.append("\tparameter mismatch [" + matches[i].getDefinition().getTypeAndName()
                        + "] would not accept [" + args[i].getClass().getSimpleName() + " " + args[i]
                        + "] Matched Binding [" + matches[i].getBinding() + "] "
                        + matches[i].getDescription());
                if (i < matches.length - 1) result.append(System.lineSeparator());
            }
        }

        return result.toString();
    }
}
