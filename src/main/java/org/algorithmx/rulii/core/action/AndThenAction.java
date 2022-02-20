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

package org.algorithmx.rulii.core.action;

import org.algorithmx.rulii.core.UnrulyException;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.lib.spring.util.Assert;

public class AndThenAction implements Action {

    private final Action firstAction;
    private final Action secondAction;

    public AndThenAction(Action firstAction, Action secondAction) {
        super();
        Assert.notNull(firstAction, "firstAction cannot be null.");
        Assert.notNull(secondAction, "secondAction cannot be null.");
        this.firstAction = firstAction;
        this.secondAction = secondAction;
    }

    @Override
    public Void run(RuleContext context) throws UnrulyException {
        firstAction.run(context);
        secondAction.run(context);
        return null;
    }

    @Override
    public Object getTarget() {
        return this;
    }

    public Action getFirstAction() {
        return firstAction;
    }

    public Action getSecondAction() {
        return secondAction;
    }

    @Override
    public String getName() {
        return "andThen";
    }

    @Override
    public String getDescription() {
        return firstAction.getDescription() + ".andThen(" + secondAction.getDescription() + ")";
    }
}
