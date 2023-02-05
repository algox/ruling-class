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
package org.algorithmx.rulii.lang.action;

import org.algorithmx.rulii.lib.spring.util.Assert;

/**
 * Error handler for an Action.
 *
 * @author Max Arulananthan
 * @since 1.0
 * @see Action
 */
public class ActionErrorHandler {

    private final Class<? extends Throwable> type;
    private final String errorBindingName;
    private final Action errorHandler;

    public ActionErrorHandler(Class<? extends Throwable> type, String errorBindingName, Action errorHandler) {
        super();
        Assert.notNull(type, "type cannot be null.");
        Assert.hasText(errorBindingName, "errorBindingName cannot be null.");
        Assert.notNull(errorHandler, "errorHandler cannot be null.");
        this.type = type;
        this.errorBindingName = errorBindingName;
        this.errorHandler = errorHandler;
    }

    public Class<? extends Throwable> getType() {
        return type;
    }

    public String getErrorBindingName() {
        return errorBindingName;
    }

    public Action getErrorHandler() {
        return errorHandler;
    }

    public boolean canProcess(Class<?> c) {
        return type.isAssignableFrom(c);
    }

    @Override
    public String toString() {
        return "ActionErrorHandler{" +
                "type=" + type +
                ", errorHandler=" + errorHandler +
                ", errorBindingName='" + errorBindingName + '\'' +
                '}';
    }
}
