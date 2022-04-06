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

import org.algorithmx.rulii.bind.*;
import org.algorithmx.rulii.bind.match.BindingMatchingStrategy;
import org.algorithmx.rulii.bind.match.BindingMatchingStrategyType;
import org.algorithmx.rulii.bind.match.ParameterResolver;
import org.algorithmx.rulii.convert.ConverterRegistry;
import org.algorithmx.rulii.core.registry.RuleRegistry;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.text.MessageFormatter;
import org.algorithmx.rulii.text.MessageResolver;
import org.algorithmx.rulii.trace.EventProcessor;
import org.algorithmx.rulii.trace.ExecutionListener;
import org.algorithmx.rulii.util.reflect.ObjectFactory;
import org.algorithmx.rulii.validation.beans.BeanRuleFactory;
import org.algorithmx.rulii.validation.beans.BeanValidator;
import org.algorithmx.rulii.validation.beans.MethodValidator;
import org.algorithmx.rulii.validation.extract.ExtractorRegistry;

import java.time.Clock;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

/**
 * Builder class to properly build a RuleContext with the bells and whistles.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class RuleContextBuilder implements RuleContextOptions {

    private Bindings bindings;
    private BindingMatchingStrategy matchingStrategy;
    private ParameterResolver parameterResolver;
    private MessageResolver messageResolver;
    private MessageFormatter messageFormatter;
    private ObjectFactory objectFactory;
    private EventProcessor eventProcessor;
    private ConverterRegistry converterRegistry;
    private ExtractorRegistry extractorRegistry;
    private RuleRegistry ruleRegistry;
    private BeanRuleFactory beanRuleFactory;
    private BeanValidator beanValidator;
    private MethodValidator methodValidator;
    private Clock clock;
    private Locale locale;
    private List<ExecutionListener> listeners = new LinkedList<>();

    RuleContextBuilder() {
        super();
    }

    RuleContextBuilder(RuleContextOptions configuration) {
        super();
        init(configuration);
    }

    RuleContextBuilder(RuleContext context) {
        super();
        Assert.notNull(context, "context cannot be null.");
        this.matchingStrategy = context.getMatchingStrategy();
        this.parameterResolver = context.getParameterResolver();
        this.messageResolver = context.getMessageResolver();
        this.messageFormatter = context.getMessageFormatter();
        this.objectFactory = context.getObjectFactory();
        this.eventProcessor = context.getEventProcessor();
        this.converterRegistry = context.getConverterRegistry();
        this.extractorRegistry = context.getExtractorRegistry();
        this.ruleRegistry = context.getRuleRegistry();
        this.beanRuleFactory = context.getBeanRuleFactory();
        this.beanValidator = context.getBeanValidator();
        this.methodValidator = context.getMethodValidator();
        this.clock = context.getClock();
        this.locale = context.getLocale();
        this.bindings = context.getBindings();
    }

    protected void init(RuleContextOptions configuration) {
        Assert.notNull(configuration, "configuration cannot be null.");
        this.matchingStrategy = configuration.getMatchingStrategy();
        this.parameterResolver = configuration.getParameterResolver();
        this.messageResolver = configuration.getMessageResolver();
        this.messageFormatter = configuration.getMessageFormatter();
        this.objectFactory = configuration.getObjectFactory();
        this.eventProcessor = EventProcessor.builder().build();
        this.converterRegistry = configuration.getConverterRegistry();
        this.extractorRegistry = configuration.getExtractorRegistry();
        this.ruleRegistry = configuration.getRuleRegistry();
        this.beanRuleFactory = configuration.getBeanRuleFactory();
        this.beanValidator = configuration.getBeanValidator();
        this.methodValidator = configuration.getMethodValidator();
        this.clock = configuration.getClock();
        this.locale = configuration.getLocale();
    }

    public RuleContextBuilder merge(RuleContextOptions options) {
        Assert.notNull(options, "options cannot be null.");
        if (options.getMatchingStrategy() != null) this.matchingStrategy = options.getMatchingStrategy();
        if (options.getParameterResolver() != null) this.parameterResolver = options.getParameterResolver();
        if (options.getMessageResolver() != null) this.messageResolver = options.getMessageResolver();
        if (options.getMessageFormatter() != null) this.messageFormatter = options.getMessageFormatter();
        if (options.getObjectFactory() != null) this.objectFactory = options.getObjectFactory();
        if (options.getEventProcessor() != null) this.eventProcessor = options.getEventProcessor();
        if (options.getConverterRegistry() != null) this.converterRegistry = options.getConverterRegistry();
        if (options.getExtractorRegistry() != null) this.extractorRegistry = options.getExtractorRegistry();
        if (options.getRuleRegistry() != null) this.ruleRegistry = options.getRuleRegistry();
        if (options.getBeanRuleFactory() != null) this.beanRuleFactory = options.getBeanRuleFactory();
        if (options.getBeanValidator() != null) this.beanValidator = options.getBeanValidator();
        if (options.getMethodValidator() != null) this.methodValidator = options.getMethodValidator();
        if (options.getClock() != null) this.clock = options.getClock();
        if (options.getLocale() != null) this.locale = options.getLocale();
        if (options.getExecutionListeners() != null && options.getExecutionListeners().length > 0) {
            Arrays.stream(options.getExecutionListeners())
                    .filter(listener -> listener != null)
                    .forEach(listener -> traceUsing(listener));
        }
        return this;
    }

    public RuleContextOptions getOptions() {
        return this;
    }

    public RuleContextBuilder bindings(Bindings bindings) {
        Assert.notNull(bindings, "bindings cannot be null.");
        this.bindings = bindings;
        return this;
    }

    /**
     * Sets the matching strategy to uss.
     *
     * @param type matching strategy type.
     * @return this for fluency.
     */
    public RuleContextBuilder matchUsing(BindingMatchingStrategyType type) {
        Assert.notNull(type, "type cannot be null.");
        this.matchingStrategy = type.getStrategy();
        return this;
    }

    public RuleContextBuilder paramResolver(ParameterResolver parameterResolver) {
        Assert.notNull(objectFactory, "parameterResolver cannot be null.");
        this.parameterResolver = parameterResolver;
        return this;
    }

    public RuleContextBuilder messageResolver(MessageResolver messageResolver) {
        Assert.notNull(messageResolver, "messageResolver cannot be null.");
        this.messageResolver = messageResolver;
        return this;
    }

    public RuleContextBuilder messageResolver(String...baseNames) {
        Assert.notNull(baseNames, "baseNames cannot be null.");
        this.messageResolver = MessageResolver.builder(baseNames).build();
        return this;
    }

    public RuleContextBuilder messageFormatter(MessageFormatter messageFormatter) {
        Assert.notNull(messageFormatter, "messageFormatter cannot be null.");
        this.messageFormatter = messageFormatter;
        return this;
    }

    public RuleContextBuilder objectFactory(ObjectFactory objectFactory) {
        Assert.notNull(objectFactory, "objectFactory cannot be null.");
        this.objectFactory = objectFactory;
        return this;
    }

    public RuleContextBuilder eventProcessor(EventProcessor eventProcessor) {
        Assert.notNull(eventProcessor, "eventProcessor cannot be null.");
        this.eventProcessor = eventProcessor;
        return this;
    }

    public RuleContextBuilder traceUsing(ExecutionListener listener) {
        Assert.notNull(listener, "listener cannot be null.");
        this.listeners.add(listener);
        return this;
    }

    public RuleContextBuilder converterRegistry(ConverterRegistry converterRegistry) {
        Assert.notNull(converterRegistry, "converterRegistry cannot be null.");
        this.converterRegistry = converterRegistry;
        return this;
    }

    public RuleContextBuilder extractorRegistry(ExtractorRegistry extractorRegistry) {
        Assert.notNull(extractorRegistry, "extractorRegistry cannot be null.");
        this.extractorRegistry = extractorRegistry;
        return this;
    }

    public RuleContextBuilder ruleRegistry(RuleRegistry ruleRegistry) {
        Assert.notNull(ruleRegistry, "ruleRegistry cannot be null.");
        this.ruleRegistry = ruleRegistry;
        return this;
    }

    public RuleContextBuilder beanRuleFactory(BeanRuleFactory beanRuleFactory) {
        Assert.notNull(beanRuleFactory, "beanRuleFactory cannot be null.");
        this.beanRuleFactory = beanRuleFactory;
        return this;
    }

    public RuleContextBuilder beanValidator(BeanValidator beanValidator) {
        Assert.notNull(beanValidator, "beanValidator cannot be null.");
        this.beanValidator = beanValidator;
        return this;
    }

    public RuleContextBuilder methodValidator(MethodValidator methodValidator) {
        Assert.notNull(methodValidator, "methodValidator cannot be null.");
        this.methodValidator = methodValidator;
        return this;
    }

    public RuleContextBuilder locale(Locale locale) {
        Assert.notNull(locale, "locale cannot be null.");
        this.locale = locale;
        return this;
    }

    public RuleContextBuilder clock(Clock clock) {
        Assert.notNull(clock, "clock cannot be null.");
        this.clock = clock;
        return this;
    }

    public Bindings getBindings() {
        return bindings;
    }

    @Override
    public BindingMatchingStrategy getMatchingStrategy() {
        return matchingStrategy;
    }

    @Override
    public ParameterResolver getParameterResolver() {
        return parameterResolver;
    }

    @Override
    public MessageResolver getMessageResolver() {
        return messageResolver;
    }

    @Override
    public MessageFormatter getMessageFormatter() {
        return messageFormatter;
    }

    @Override
    public ObjectFactory getObjectFactory() {
        return objectFactory;
    }

    @Override
    public EventProcessor getEventProcessor() {
        return eventProcessor;
    }

    @Override
    public ConverterRegistry getConverterRegistry() {
        return converterRegistry;
    }

    @Override
    public ExtractorRegistry getExtractorRegistry() {
        return extractorRegistry;
    }

    @Override
    public RuleRegistry getRuleRegistry() {
        return ruleRegistry;
    }

    @Override
    public BeanRuleFactory getBeanRuleFactory() {
        return beanRuleFactory;
    }

    @Override
    public BeanValidator getBeanValidator() {
        return beanValidator;
    }

    @Override
    public MethodValidator getMethodValidator() {
        return methodValidator;
    }

    public Clock getClock() {
        return clock;
    }

    public Locale getLocale() {
        return locale;
    }

    public ExecutionListener[] getExecutionListeners() {
        return listeners.toArray(new ExecutionListener[listeners.size()]);
    }

    /**
     * Builds a Rule Context with desired parameters.
     *
     * @return new Rule Context.
     */
    public RuleContext build() {
        ScopedBindings scopedBindings = Bindings.builder().scoped();

        RuleContext result  = new RuleContext(scopedBindings, locale, matchingStrategy, parameterResolver, messageResolver,
                messageFormatter, objectFactory, eventProcessor, converterRegistry, extractorRegistry,
                ruleRegistry, beanRuleFactory, beanValidator, methodValidator, clock);
        // Make the Context avail in the bindings.
        ((PromiscuousBinder) (scopedBindings.getRootScope())).promiscuousBind(Binding.builder()
                .with(ReservedBindings.RULE_CONTEXT.getName())
                    .type(RuleContext.class)
                    .value(result)
                .build());
        scopedBindings.addScope(ScopedBindings.GLOBAL_SCOPE, bindings != null ? bindings : Bindings.builder().standard());
        listeners.stream().forEach(listener -> result.getEventProcessor().addEventListener(listener));

        return result;
    }
}
