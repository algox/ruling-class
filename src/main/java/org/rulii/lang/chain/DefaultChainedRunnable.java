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
package org.rulii.lang.chain;

import org.rulii.context.RuleContext;
import org.rulii.lang.Runnable;
import org.rulii.lib.spring.util.Assert;
import org.rulii.model.UnrulyException;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Default implementation of a Chained Runnable.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class DefaultChainedRunnable<T> implements ChainedRunnable<T> {

    private final Runnable<?> mainRunnable;
    private final List<NextRunnableMapping<?>> nextRunnableMappings = new LinkedList<>();
    private final List<ChainedErrorMapping> errorMappings = new LinkedList<>();

    public DefaultChainedRunnable(Runnable<?> mainRunnable,
                                  List<NextRunnableMapping<?>> nextRunnableMappings,
                                  List<ChainedErrorMapping> errorMappings) {
        super();
        Assert.notNull(mainRunnable, "mainRunnable cannot be null.");
        this.mainRunnable = mainRunnable;

        if (nextRunnableMappings != null) {
            this.nextRunnableMappings.addAll(nextRunnableMappings.stream()
                    .filter(Objects::nonNull).collect(Collectors.toList()));
        }

        if (errorMappings != null) {
            this.errorMappings.addAll(errorMappings.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList()));
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public T run(RuleContext context) throws UnrulyException {
        Assert.notNull(context, "context cannot be null.");

        Object result =  null;
        try {
            result = mainRunnable.run(context);
        } catch (Throwable e) {
            boolean handled = false;

            // Run any matching error handlers
            for (ChainedErrorMapping mapping : errorMappings) {
                if (mapping.canProcess(e)) {
                    mapping.getErrorHandler().handleError(e, context);
                    handled = true;
                    break;
                }
            }

            // Could not find a handler; re-throw the exception.
            if (!handled) throw e;
        }

        // Run any chained runnable(s)
        for (NextRunnableMapping<?> nextMapping : nextRunnableMappings) {
            if (nextMapping.isApplicable(context)) {
                result = nextMapping.getHandler().process(result, context);
            }
        }

        return (T) result;
    }

    @Override
    public Runnable<?> getMainRunnable() {
        return mainRunnable;
    }

    @Override
    public String getName() {
        return "ChainedRunnable(" + mainRunnable.getName() + ")";
    }

    @Override
    public String getDescription() {
        return "ChainedRunnable(" + mainRunnable.getDescription() + ")";
    }

    @Override
    public List<NextRunnableMapping<?>> getNextRunnableMappings() {
        return Collections.unmodifiableList(nextRunnableMappings);
    }

    @Override
    public List<ChainedErrorMapping> getErrorMappings() {
        return Collections.unmodifiableList(errorMappings);
    }

    @Override
    public String toString() {
        return getDescription();
    }
}
