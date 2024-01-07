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

import org.rulii.lang.Runnable;
import org.rulii.lang.action.Action;
import org.rulii.lang.condition.Condition;
import org.rulii.lib.spring.util.Assert;

import java.util.LinkedList;
import java.util.List;

/**
 * Composite Runnable Builder to create chained actions.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class ChainedRunnableBuilder {

    public static final String DEFAULT_RESULT_BINDING_NAME  = "result";
    public static final String DEFAULT_ERROR_BINDING_NAME   = "ex";

    private final Runnable<?> rootRunnable;
    private final List<NextRunnableMapping<?>> thenActionMappings = new LinkedList<>();
    private final List<ChainedErrorMapping> errorMappings = new LinkedList<>();

    public ChainedRunnableBuilder(Runnable<?> rootRunnable) {
        super();
        Assert.notNull(rootRunnable, "root runnable cannot be null.");
        this.rootRunnable = rootRunnable;
    }

    /**
     * Chaining Runnable(s) together. The given runnable will be run if this runnable runs completes without any errors and the given condition is met.
     *
     * @param runnable next runnable.
     * @return ChainedRunnableBuilder for fluency.
     */
    public <T> ChainedRunnableBuilder chain(Runnable<T> runnable) {
        chain(null, DEFAULT_RESULT_BINDING_NAME, runnable);
        return this;
    }

    /**
     * Chaining Runnable(s) together. The given runnable will be run if this runnable runs completes without any errors and the given condition is met.
     *
     * @param condition pre-condition (nullable).
     * @param runnable next runnable.
     * @return ChainedRunnableBuilder for fluency.
     */
    public <T> ChainedRunnableBuilder chain(Condition condition, Runnable<T> runnable) {
        chain(condition, DEFAULT_RESULT_BINDING_NAME, runnable);
        return this;
    }

    /**
     * Chaining Runnable(s) together. The given runnable will be run if this runnable runs completes without any errors and the given condition is met.
     *
     * @param condition pre-condition (nullable).
     * @param resultBindingName name of the binding name for the previous result.
     * @param runnable next runnable.
     * @return ChainedRunnableBuilder for fluency.
     */
    public <T> ChainedRunnableBuilder chain(Condition condition, String resultBindingName, Runnable<T> runnable) {
        thenActionMappings.add(new NextRunnableMapping<T>(condition, new DefaultChainedRunnableHandler<>(resultBindingName, runnable)));
        return this;
    }

    /**
     * Chaining Actions together. The given errorHandler will be run if this action encounters an exception(matching type). A new scope will be
     * defined and the exception will be available via the given "ex".
     *
     * @param type exception type.
     * @param errorHandler error handling action.
     * @return newly chained action.
     */
    public ChainedRunnableBuilder onError(Class<? extends Throwable> type, Action errorHandler) {
        onError(type, DEFAULT_ERROR_BINDING_NAME, errorHandler);
        return this;
    }

    /**
     * Chaining Actions together. The given errorHandler will be run if this action encounters an exception(matching type). A new scope will be
     * defined and the exception will be available via the given errorBindingName.
     *
     * @param type exception type.
     * @param errorBindingName name os the binding name for the exception that occurred.
     * @param errorHandler error handling action.
     * @return newly chained action.
     */
    public ChainedRunnableBuilder onError(Class<? extends Throwable> type, String errorBindingName, Action errorHandler) {
        this.errorMappings.add(new ChainedErrorMapping(type, new DefaultChainedErrorHandler(type, errorBindingName, errorHandler)));
        return this;
    }

    /**
     * Builds a new Action composing of all supplied post actions/error handlers.
     *
      * @return new Composite Action.
     */
    public <T> ChainedRunnable<T> build() {
        return new DefaultChainedRunnable<T>(rootRunnable, thenActionMappings, errorMappings);
    }

}
