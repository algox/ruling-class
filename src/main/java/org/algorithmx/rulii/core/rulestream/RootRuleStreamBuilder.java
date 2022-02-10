package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.bind.match.BindingMatchingStrategyType;
import org.algorithmx.rulii.bind.match.ParameterResolver;
import org.algorithmx.rulii.config.RuliiConfiguration;
import org.algorithmx.rulii.config.RuliiSystem;
import org.algorithmx.rulii.convert.ConverterRegistry;
import org.algorithmx.rulii.core.action.Action;
import org.algorithmx.rulii.core.condition.BasicCondition;
import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.core.context.RuleContextBuilder;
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
    private Action preAction;
    private BasicCondition preCondition;
    private Action postRunnableAction;
    private Action postAction;

    private RuleContextBuilder builder = RuleContext.builder().empty();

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

    public RootRuleStreamBuilder pre(Action action) {
        this.preAction = action;
        return this;
    }

    public RootRuleStreamBuilder pre(BasicCondition condition) {
        this.preCondition = condition;
        return this;
    }

    public RootRuleStreamBuilder afterEach(Action action) {
        this.postRunnableAction = action;
        return this;
    }

    public RootRuleStreamBuilder post(Action action) {
        this.postAction = action;
        return this;
    }

    /**
     * Sets the matching strategy to uss.
     *
     * @param type matching strategy type.
     * @return this for fluency.
     */
    public RootRuleStreamBuilder matchUsing(BindingMatchingStrategyType type) {
        builder.matchUsing(type);
        return this;
    }

    public RootRuleStreamBuilder paramResolver(ParameterResolver parameterResolver) {
        builder.paramResolver(parameterResolver);
        return this;
    }

    public RootRuleStreamBuilder messageResolver(MessageResolver messageResolver) {
        builder.messageResolver(messageResolver);
        return this;
    }

    public RootRuleStreamBuilder messageResolver(String...baseNames) {
        builder.messageResolver(baseNames);
        return this;
    }

    public RootRuleStreamBuilder messageFormatter(MessageFormatter messageFormatter) {
        builder.messageFormatter(messageFormatter);
        return this;
    }

    public RootRuleStreamBuilder objectFactory(ObjectFactory objectFactory) {
        builder.objectFactory(objectFactory);
        return this;
    }

    public RootRuleStreamBuilder eventProcessor(EventProcessor eventProcessor) {
        builder.eventProcessor(eventProcessor);
        return this;
    }

    public RootRuleStreamBuilder traceUsing(ExecutionListener listener) {
        builder.traceUsing(listener);
        return this;
    }

    public RootRuleStreamBuilder converterRegistry(ConverterRegistry converterRegistry) {
        builder.converterRegistry(converterRegistry);
        return this;
    }

    public RootRuleStreamBuilder extractorRegistry(ExtractorRegistry extractorRegistry) {
        builder.extractorRegistry(extractorRegistry);
        return this;
    }

    public RootRuleStreamBuilder ruleRegistry(RuleRegistry ruleRegistry) {
        builder.ruleRegistry(ruleRegistry);
        return this;
    }

    public RootRuleStreamBuilder locale(Locale locale) {
        builder.locale(locale);
        return this;
    }

    public RootRuleStreamBuilder clock(Clock clock) {
        builder.clock(clock);
        return this;
    }

    public <T> RuleStream<T> build() {
        RuleStreamDefinition definition = new RuleStreamDefinition(name, description,
                preCondition != null ? preCondition.getDefinition() : null);
        return new DefaultRuleStream(definition, builder.getOptions(), preAction, preCondition, postRunnableAction, postAction, getItems());
    }

}
