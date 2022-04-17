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

package org.algorithmx.rulii.core.context;

import org.algorithmx.rulii.bind.ScopedBindings;
import org.algorithmx.rulii.bind.match.BindingMatchingStrategy;
import org.algorithmx.rulii.bind.match.ParameterMatch;
import org.algorithmx.rulii.bind.match.ParameterResolver;
import org.algorithmx.rulii.convert.ConverterRegistry;
import org.algorithmx.rulii.core.model.MethodDefinition;
import org.algorithmx.rulii.core.registry.RuleRegistry;
import org.algorithmx.rulii.trace.EventProcessor;
import org.algorithmx.rulii.trace.ExecutionTracker;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.text.MessageFormatter;
import org.algorithmx.rulii.text.MessageResolver;
import org.algorithmx.rulii.util.reflect.ObjectFactory;
import org.algorithmx.rulii.validation.beans.BeanRuleFactory;
import org.algorithmx.rulii.validation.beans.BeanValidator;
import org.algorithmx.rulii.validation.beans.MethodValidator;
import org.algorithmx.rulii.validation.extract.ExtractorRegistry;

import java.time.Clock;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

/**
 * Responsible for state management during Rule execution. This class provides access to everything that is required
 * by the Rule Engine to execute a given set of Rules.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class RuleContext {

    private final String id = UUID.randomUUID().toString();
    private final Date creationTime = new Date();

    private final ScopedBindings bindings;
    private final Locale locale;
    private final ParameterResolver parameterResolver;
    private final MessageResolver messageResolver;
    private final MessageFormatter messageFormatter;
    private final ObjectFactory objectFactory;
    private final ConverterRegistry converterRegistry;
    private final ExtractorRegistry extractorRegistry;
    private final RuleRegistry ruleRegistry;
    private final BeanRuleFactory beanRuleFactory;
    private final BeanValidator beanValidator;
    private final MethodValidator methodValidator;
    private final EventProcessor eventProcessor;
    private final Clock clock;
    private final ExecutionTracker executionContext = new ExecutionTracker();
    private BindingMatchingStrategy matchingStrategy;

    RuleContext(ScopedBindings bindings, Locale locale, BindingMatchingStrategy matchingStrategy,
                       ParameterResolver parameterResolver, MessageResolver messageResolver,
                       MessageFormatter messageFormatter, ObjectFactory objectFactory,
                       EventProcessor eventProcessor, ConverterRegistry converterRegistry,
                       ExtractorRegistry extractorRegistry, RuleRegistry ruleRegistry,
                       BeanRuleFactory beanRuleFactory, BeanValidator beanValidator,
                       MethodValidator methodValidator, Clock clock) {
        super();
        Assert.notNull(bindings, "bindings cannot be null.");
        Assert.notNull(locale, "locale cannot be null.");
        Assert.notNull(matchingStrategy, "matchingStrategy cannot be null.");
        Assert.notNull(parameterResolver, "parameterResolver cannot be null.");
        Assert.notNull(messageFormatter, "messageFormatter cannot be null.");
        Assert.notNull(messageResolver, "messageResolver cannot be null.");
        Assert.notNull(objectFactory, "objectFactory cannot be null.");
        Assert.notNull(eventProcessor, "eventProcessor cannot be null.");
        Assert.notNull(converterRegistry, "converterRegistry cannot be null.");
        Assert.notNull(extractorRegistry, "extractorRegistry cannot be null.");
        Assert.notNull(ruleRegistry, "ruleRegistry cannot be null.");
        Assert.notNull(beanRuleFactory, "beanRuleFactory cannot be null.");
        Assert.notNull(beanValidator, "beanValidator cannot be null.");
        Assert.notNull(methodValidator, "methodValidator cannot be null.");
        Assert.notNull(clock, "clock cannot be null.");
        this.bindings = bindings;
        this.locale = locale;
        this.matchingStrategy = matchingStrategy;
        this.parameterResolver = parameterResolver;
        this.messageFormatter = messageFormatter;
        this.messageResolver = messageResolver;
        this.objectFactory = objectFactory;
        this.eventProcessor = eventProcessor;
        this.converterRegistry = converterRegistry;
        this.extractorRegistry = extractorRegistry;
        this.ruleRegistry = ruleRegistry;
        this.beanRuleFactory = beanRuleFactory;
        this.beanValidator = beanValidator;
        this.methodValidator = methodValidator;
        this.clock = clock;
        eventProcessor.addEventListener(executionContext);
    }

    public static RuleContextBuilderBuilder builder() {
        return RuleContextBuilderBuilder.getInstance();
    }

    public ParameterMatch[] match(MethodDefinition definition) {
        return getParameterResolver().match(definition, getBindings(), getMatchingStrategy(), getObjectFactory());
    }

    public Object[] resolve(ParameterMatch[] matches, MethodDefinition definition) {
        return getParameterResolver().resolve(matches, definition, getBindings(), matchingStrategy, getConverterRegistry(), getObjectFactory());
    }

    public String resolveMessage(String code) {
        return resolveMessage(code, null);
    }

    public String resolveMessage(String code, String defaultMessage) {
        return getMessageResolver().resolve(getLocale(), code, defaultMessage);
    }

    /**
     * Returns the Bindings.
     *
     * @return Bindings. Cannot be null.
     */
    public ScopedBindings getBindings() {
        return bindings;
    }

    /**
     * Returns the matching strategy to be used.
     *
     * @return matching strategy (cannot be null).
     */
    public BindingMatchingStrategy getMatchingStrategy() {
        return matchingStrategy;
    }

    public void setMatchingStrategy(BindingMatchingStrategy matchingStrategy) {
        Assert.notNull(matchingStrategy, "matchingStrategy cannot be null.");
        this.matchingStrategy = matchingStrategy;
    }

    /**
     * Returns the Parameter resolver being used.
     *
     * @return parameter resolver. Cannot be null.
     */
    protected ParameterResolver getParameterResolver() {
        return parameterResolver;
    }

    public MessageResolver getMessageResolver() {
        return messageResolver;
    }

    public MessageFormatter getMessageFormatter() {
        return messageFormatter;
    }

    /**
     * Returns the ObjectFactory being used.
     *
     * @return Object Factory. cannot be null.
     */
    public ObjectFactory getObjectFactory() {
        return objectFactory;
    }

    /**
     * Returns the ConverterRegistry being used.
     *
     * @return Converter Registry. Cannot be null.
     */
    public ConverterRegistry getConverterRegistry() {
        return converterRegistry;
    }

    public ExtractorRegistry getExtractorRegistry() {
        return extractorRegistry;
    }

    public RuleRegistry getRuleRegistry() {
        return ruleRegistry;
    }

    public Locale getLocale() {
        return locale;
    }

    public EventProcessor getEventProcessor() {
        return eventProcessor;
    }

    public BeanRuleFactory getBeanRuleFactory() {
        return beanRuleFactory;
    }

    public BeanValidator getBeanValidator() {
        return beanValidator;
    }

    public MethodValidator getMethodValidator() {
        return methodValidator;
    }

    public Clock getClock() {
        return clock;
    }

    public String getId() {
        return id;
    }

    public Date getCreationTime() {
        return creationTime;
    }

    public ExecutionTracker getExecutionContext() {
        return executionContext;
    }

    @Override
    public String toString() {
        return "RuleContext{" +
                "id='" + id + '\'' +
                ", creationTime=" + creationTime +
                ", bindings=" + bindings.getClass().getSimpleName() +
                ", locale=" + locale +
                ", parameterResolver=" + parameterResolver.getClass().getSimpleName() +
                ", messageResolver=" + messageResolver.getClass().getSimpleName() +
                ", messageFormatter=" + messageFormatter.getClass().getSimpleName() +
                ", objectFactory=" + objectFactory.getClass().getSimpleName() +
                ", converterRegistry=" + converterRegistry.getClass().getSimpleName() +
                ", extractorRegistry=" + extractorRegistry.getClass().getSimpleName() +
                ", ruleRegistry=" + ruleRegistry.getClass().getSimpleName() +
                ", beanRuleFactory=" + beanRuleFactory.getClass().getSimpleName() +
                ", beanValidator=" + beanValidator.getClass().getSimpleName() +
                ", methodValidator=" + methodValidator.getClass().getSimpleName() +
                ", eventProcessor=" + eventProcessor.getClass().getSimpleName() +
                ", clock=" + clock +
                ", executionContext=" + executionContext.getClass().getSimpleName() +
                ", matchingStrategy=" + matchingStrategy.getClass().getSimpleName() +
                '}';
    }
}
