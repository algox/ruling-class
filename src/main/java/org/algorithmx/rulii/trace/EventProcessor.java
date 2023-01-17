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
package org.algorithmx.rulii.trace;

import org.algorithmx.rulii.bind.match.ParameterMatch;
import org.algorithmx.rulii.model.Runnable;

import java.util.Date;

public interface EventProcessor {

    static EventProcessorBuilder builder() {
        return new EventProcessorBuilder();
    }

    boolean isEventsEnabled();

    void setEventsEnabled(boolean eventsEnabled);

    void addEventListener(ExecutionListener listener);

    void removeEventListener(ExecutionListener listener);

    default <T extends Runnable> void firePreEvent(T data) {
        firePreEvent(data, null, null);
    }

    default <T extends Runnable> void firePreEvent(T data, ParameterMatch[] matches, Object[] values) {
        fireListeners(new ExecutionEvent(EventType.PRE, data, null, new Date(), matches, values));
    }

    default <T extends Runnable> void firePostEvent(T data, Object result) {
        firePostEvent(data, result, null, null);
    }

    default <T extends Runnable> void firePostEvent(T data, Object result, ParameterMatch[] matches, Object[] values) {
        fireListeners(new ExecutionEvent(EventType.POST, data, result, new Date(),matches, values));
    }

    <T extends Runnable> void fireListeners(ExecutionEvent<T> event);
}
