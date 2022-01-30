package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.bind.match.BindingMatchingStrategyType;
import org.algorithmx.rulii.bind.match.ParameterResolver;
import org.algorithmx.rulii.config.RuliiConfiguration;
import org.algorithmx.rulii.config.RuliiSystem;
import org.algorithmx.rulii.convert.ConverterRegistry;
import org.algorithmx.rulii.core.condition.Condition;
import org.algorithmx.rulii.core.condition.SimpleCondition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.context.RuleContextBuilder;
import org.algorithmx.rulii.core.context.RuleContextBuilderBuilder;
import org.algorithmx.rulii.core.model.DefinitionAware;
import org.algorithmx.rulii.core.model.MethodDefinition;
import org.algorithmx.rulii.core.registry.RuleRegistry;
import org.algorithmx.rulii.event.EventProcessor;
import org.algorithmx.rulii.event.ExecutionListener;
import org.algorithmx.rulii.lib.spring.util.Assert;
import org.algorithmx.rulii.text.MessageFormatter;
import org.algorithmx.rulii.text.MessageResolver;
import org.algorithmx.rulii.util.reflect.ObjectFactory;
import org.algorithmx.rulii.validation.extract.ExtractorRegistry;

import java.time.Clock;
import java.util.Locale;

public class RootRuleStreamBuilder extends AbstractRuleStreamBuilder<RootRuleStreamBuilder> {

    private final String name;
    private String description;
    private SimpleCondition preCondition;

    private RuleContextBuilder contextBuilder;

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
        this.contextBuilder = RuleContextBuilderBuilder.getInstance().with(configuration);
    }

    public RootRuleStreamBuilder getBuilder() {
        return this;
    }

    public RootRuleStreamBuilder description(String description) {
        this.description = description;
        return this;
    }

    public RootRuleStreamBuilder pre(SimpleCondition condition) {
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
        contextBuilder.matchUsing(type);
        return this;
    }

    public RootRuleStreamBuilder paramResolver(ParameterResolver parameterResolver) {
        contextBuilder.paramResolver(parameterResolver);
        return this;
    }

    public RootRuleStreamBuilder messageResolver(MessageResolver messageResolver) {
        contextBuilder.messageResolver(messageResolver);
        return this;
    }

    public RootRuleStreamBuilder messageResolver(String...baseNames) {
        contextBuilder.messageResolver(baseNames);
        return this;
    }

    public RootRuleStreamBuilder messageFormatter(MessageFormatter messageFormatter) {
        contextBuilder.messageFormatter(messageFormatter);
        return this;
    }

    public RootRuleStreamBuilder objectFactory(ObjectFactory objectFactory) {
        contextBuilder.objectFactory(objectFactory);
        return this;
    }

    public RootRuleStreamBuilder eventProcessor(EventProcessor eventProcessor) {
        contextBuilder.eventProcessor(eventProcessor);
        return this;
    }

    public RootRuleStreamBuilder traceUsing(ExecutionListener listener) {
        contextBuilder.traceUsing(listener);
        return this;
    }

    public RootRuleStreamBuilder converterRegistry(ConverterRegistry converterRegistry) {
        contextBuilder.converterRegistry(converterRegistry);
        return this;
    }

    public RootRuleStreamBuilder extractorRegistry(ExtractorRegistry extractorRegistry) {
        contextBuilder.extractorRegistry(extractorRegistry);
        return this;
    }

    public RootRuleStreamBuilder ruleRegistry(RuleRegistry ruleRegistry) {
        contextBuilder.ruleRegistry(ruleRegistry);
        return this;
    }

    public RootRuleStreamBuilder locale(Locale locale) {
        contextBuilder.locale(locale);
        return this;
    }

    public RootRuleStreamBuilder clock(Clock clock) {
        contextBuilder.clock(clock);
        return this;
    }

    public RuleStream build() {
        MethodDefinition preConditionDefinition = null;

        if (preCondition != null && preCondition instanceof DefinitionAware) {
            preConditionDefinition = ((DefinitionAware<MethodDefinition>) preCondition).getDefinition();
        }

        RuleStreamDefinition definition = new RuleStreamDefinition(name, description, preConditionDefinition);
        RuleContext context = contextBuilder.build();
        return new DefaultRuleStream(definition, preCondition, getItems());
    }
}
