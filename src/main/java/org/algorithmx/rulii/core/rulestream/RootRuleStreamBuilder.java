package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.bind.match.BindingMatchingStrategy;
import org.algorithmx.rulii.bind.match.BindingMatchingStrategyType;
import org.algorithmx.rulii.bind.match.ParameterResolver;
import org.algorithmx.rulii.config.RuliiConfiguration;
import org.algorithmx.rulii.config.RuliiSystem;
import org.algorithmx.rulii.convert.ConverterRegistry;
import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.core.context.RuleContextOptions;
import org.algorithmx.rulii.core.registry.RuleRegistry;
import org.algorithmx.rulii.event.EventProcessor;
import org.algorithmx.rulii.event.ExecutionListener;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.text.MessageFormatter;
import org.algorithmx.rulii.text.MessageResolver;
import org.algorithmx.rulii.util.reflect.ObjectFactory;
import org.algorithmx.rulii.validation.extract.ExtractorRegistry;

import java.time.Clock;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

public class RootRuleStreamBuilder extends AbstractRuleStreamBuilder<RootRuleStreamBuilder> implements RuleContextOptions {

    private final String name;
    private String description;
    private BasicCondition preCondition;

    private BindingMatchingStrategy matchingStrategy;
    private ParameterResolver parameterResolver;
    private MessageResolver messageResolver;
    private MessageFormatter messageFormatter;
    private ObjectFactory objectFactory;
    private EventProcessor eventProcessor;
    private ConverterRegistry converterRegistry;
    private ExtractorRegistry extractorRegistry;
    private RuleRegistry ruleRegistry;
    private Clock clock;
    private Locale locale;
    private List<ExecutionListener> listeners = new LinkedList<>();

    RootRuleStreamBuilder(String name) {
        this(name, null);
    }

    RootRuleStreamBuilder(String name, String description) {
        this(name, description, RuliiSystem.getInstance().getConfiguration());
    }

    RootRuleStreamBuilder(String name, String description, RuliiConfiguration configuration) {
        super();
        Assert.notNull(name, "name cannot be null.");
        Assert.notNull(configuration, "configuration cannot be null.");
        this.name = name;
        this.description = description;
    }

    public RootRuleStreamBuilder getBuilder() {
        return this;
    }

    public RootRuleStreamBuilder description(String description) {
        this.description = description;
        return this;
    }

    public RootRuleStreamBuilder pre(BasicCondition condition) {
        this.preCondition = condition;
        return this;
    }

    /**
     * Sets the matching strategy to uss.
     *
     * @param type matching strategy type.
     * @return this for fluency.
     */
    public RootRuleStreamBuilder matchUsing(BindingMatchingStrategyType type) {
        this.matchingStrategy = type.getStrategy();
        return this;
    }

    public RootRuleStreamBuilder paramResolver(ParameterResolver parameterResolver) {
        this.parameterResolver = parameterResolver;
        return this;
    }

    public RootRuleStreamBuilder messageResolver(MessageResolver messageResolver) {
        this.messageResolver = messageResolver;
        return this;
    }

    public RootRuleStreamBuilder messageResolver(String...baseNames) {
        if (baseNames != null && baseNames.length > 0) this.messageResolver = MessageResolver.create(baseNames);
        return this;
    }

    public RootRuleStreamBuilder messageFormatter(MessageFormatter messageFormatter) {
        this.messageFormatter = messageFormatter;
        return this;
    }

    public RootRuleStreamBuilder objectFactory(ObjectFactory objectFactory) {
        this.objectFactory = objectFactory;
        return this;
    }

    public RootRuleStreamBuilder eventProcessor(EventProcessor eventProcessor) {
        this.eventProcessor = eventProcessor;
        return this;
    }

    public RootRuleStreamBuilder traceUsing(ExecutionListener listener) {
        if (listener != null) this.listeners.add(listener);
        return this;
    }

    public RootRuleStreamBuilder converterRegistry(ConverterRegistry converterRegistry) {
        this.converterRegistry = converterRegistry;
        return this;
    }

    public RootRuleStreamBuilder extractorRegistry(ExtractorRegistry extractorRegistry) {
        this.extractorRegistry = extractorRegistry;
        return this;
    }

    public RootRuleStreamBuilder ruleRegistry(RuleRegistry ruleRegistry) {
        this.ruleRegistry = ruleRegistry;
        return this;
    }

    public RootRuleStreamBuilder locale(Locale locale) {
        this.locale = locale;
        return this;
    }

    public RootRuleStreamBuilder clock(Clock clock) {
        this.clock = clock;
        return this;
    }

    public <T> RuleStream<T> build() {
        RuleStreamDefinition definition = new RuleStreamDefinition(name, description,
                preCondition != null ? preCondition.getDefinition() : null);
        return new DefaultRuleStream(definition, preCondition, getItems());
    }

    public BindingMatchingStrategy getMatchingStrategy() {
        return matchingStrategy;
    }

    public ParameterResolver getParameterResolver() {
        return parameterResolver;
    }

    public MessageResolver getMessageResolver() {
        return messageResolver;
    }

    public MessageFormatter getMessageFormatter() {
        return messageFormatter;
    }

    public ObjectFactory getObjectFactory() {
        return objectFactory;
    }

    public EventProcessor getEventProcessor() {
        return eventProcessor;
    }

    public ConverterRegistry getConverterRegistry() {
        return converterRegistry;
    }

    public ExtractorRegistry getExtractorRegistry() {
        return extractorRegistry;
    }

    public RuleRegistry getRuleRegistry() {
        return ruleRegistry;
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

}
