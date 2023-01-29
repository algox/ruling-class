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

import org.algorithmx.rulii.lang.RunnableBuilder;
import org.algorithmx.rulii.lang.condition.Condition;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.model.MethodDefinition;

import java.util.LinkedList;
import java.util.List;

/**
 * Builder class for Actions.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public final class ActionBuilder extends RunnableBuilder<ActionBuilder> {

    private static final String DEFAULT_ERROR_BINDING_NAME = "ex";

    public static ActionBuilderBuilder builder() {
        return ActionBuilderBuilder.getInstance();
    }

    private List<AndThenAction> thenActions = new LinkedList<>();
    private List<ActionErrorHandler> errorHandlers = new LinkedList<>();
    private String name;

    ActionBuilder(Object target, MethodDefinition definition) {
        super(target, definition);
    }

    /**
     * Provide a name for the action.
     *
     * @param name action name.
     * @return ActionBuilder for fluency.
     */
    public ActionBuilder name(String name) {
        Assert.notNull(name, "name cannot be null.");
        getDefinition().setName(name);
        this.name = name;
        return this;
    }

    /**
     * Provide a description for the Action.
     *
     * @param description description of the Action.
     * @return ActionBuilder for fluency.
     */
    public ActionBuilder description(String description) {
        getDefinition().setDescription(description);
        return this;
    }

    /**
     * Chaining Actions together. The given action will be run if this actions runs completes without any errors.
     *
     * @param nextAction next action.
     * @return ActionBuilder for fluency.
     */
    public ActionBuilder andThen(Action nextAction) {
        andThen(null, nextAction);
        return this;
    }

    /**
     * Chaining Actions together. The given actions will be run if this actions runs completes without any errors and the given condition is met.
     *
     * @param condition pre-condition.
     * @param nextAction next action.
     * @return ActionBuilder for fluency.
     */
    public ActionBuilder andThen(Condition condition, Action nextAction) {
        thenActions.add(new AndThenAction(condition, nextAction));
        return this;
    }

    /**
     * Chaining Actions together. The given actions will be run if this action encounters an error. A new scope will be
     * defined and the exception will be available via BindingName "ex".
     *
     * @param type exception type.
     * @param errorHandler error handling action.
     * @return newly chained action.
     */
    public ActionBuilder onError(Class<? extends Throwable> type, Action errorHandler) {
        this.errorHandlers.add(new ActionErrorHandler(type, errorHandler, DEFAULT_ERROR_BINDING_NAME));
        return this;
    }

    /**
     * Chaining Actions together. The given actions will be run if this action encounters an error. A new scope will be
     * defined and the exception will be available via the given errorBindingName.
     *
     * @param type exception type.
     * @param errorHandler error handling action.
     * @param errorBindingName name os the binding name for the exception that occurred.
     * @return newly chained action.
     */
    public ActionBuilder onError(Class<? extends Throwable> type, Action errorHandler, String errorBindingName) {
        this.errorHandlers.add(new ActionErrorHandler(type, errorHandler, errorBindingName));
        return this;
    }

    public String getName() {
        return name;
    }

    /**
     * Builds the Action based on the set properties.
     *
     * @return a new Action.
     */
    public Action build() {
        return (!thenActions.isEmpty() || !errorHandlers.isEmpty()) ? buildCompositeAction() : buildAction();
    }

    private Action buildAction() {
        getDefinition().createParameterNameIndex();
        getDefinition().validate();
        return new DefaultAction(getTarget(), name, getDefinition());
    }

    private CompositeAction buildCompositeAction() {
        Action mainAction = buildAction();
        return new DefaultCompositeAction(mainAction, thenActions.toArray(new AndThenAction[thenActions.size()]),
                errorHandlers.toArray(new ActionErrorHandler[errorHandlers.size()]));
    }
}
