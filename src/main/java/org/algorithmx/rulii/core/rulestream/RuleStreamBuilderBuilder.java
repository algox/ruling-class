package org.algorithmx.rulii.core.rulestream;

import org.algorithmx.rulii.config.RuliiConfiguration;

public final class RuleStreamBuilderBuilder {

    private static final RuleStreamBuilderBuilder instance = new RuleStreamBuilderBuilder();

    private RuleStreamBuilderBuilder() {
        super();
    }

    public static RuleStreamBuilderBuilder getInstance() {
        return instance;
    }

    public RootRuleStreamBuilder with(String name) {
        return new RootRuleStreamBuilder(name);
    }

    public RootRuleStreamBuilder with(String name, String description) {
        return new RootRuleStreamBuilder(name, description);
    }

    public RootRuleStreamBuilder with(String name, String description, RuliiConfiguration configuration) {
        return new RootRuleStreamBuilder(name, description, configuration);
    }
}
