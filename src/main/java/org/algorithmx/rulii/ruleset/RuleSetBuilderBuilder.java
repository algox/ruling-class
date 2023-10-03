package org.algorithmx.rulii.ruleset;

public final class RuleSetBuilderBuilder {

    private static final RuleSetBuilderBuilder instance = new RuleSetBuilderBuilder();

    private RuleSetBuilderBuilder() {
        super();
    }

    public static RuleSetBuilderBuilder getInstance() {
        return instance;
    }

    public static RuleSetBuilder with(String name) {
        return new RuleSetBuilder(name);
    }

    public static RuleSetBuilder with(String name, String description) {
        return new RuleSetBuilder(name, description);
    }
}
