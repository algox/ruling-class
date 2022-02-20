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
package org.algorithmx.rulii.event;

import org.algorithmx.rulii.core.Runnable;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.util.RuleUtils;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class ExecutionTracker implements ExecutionListener {

    private final List<String> events = new LinkedList<>();

    public ExecutionTracker() {
        super();
    }

    @Override
    public <T extends Runnable> void onEvent(ExecutionEvent<T> event) {
        Assert.notNull(event, "event cannot be null.");
        System.err.println(createSignature(event));
        events.add(createSignature(event));
    }

    public String[] getEvents() {
        return events.toArray(new String[events.size()]);
    }

    public void clear() {
        this.events.clear();
    }

    private <T extends Runnable> String createSignature(ExecutionEvent<T> event) {
        StringBuilder result = new StringBuilder(event.getData().getDescription());

        if (event.getParameters() != null && event.getParameters().size() > 0) {
            int size = event.getParameters().size();
            int index = 0;

            result.append(" args [");
            for (Map.Entry<String, Object> entry : event.getParameters().entrySet()) {
                result.append(entry.getKey() + " = " + RuleUtils.getSummaryTextValue(entry.getValue()));
                if (index < size - 1) result.append(", ");
                index++;
            }
            result.append("]");
        }

        if (event.getEventType().isPost() && !Action.class.isAssignableFrom(event.getData().getClass())) {
            result.append(" result [" + RuleUtils.getSummaryTextValue(event.getResult()) + "]");
        }

        return result.toString();
    }
}
