package org.algorithmx.rulii.core.ruleset;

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

    public static RuleSetBuilder all(String name) {
        return new RuleSetBuilder(name, RuleSetConditions.all());
    }

    public static RuleSetBuilder any(String name) {
        return new RuleSetBuilder(name, RuleSetConditions.any());
    }

    public static RuleSetBuilder none(String name) {
        return new RuleSetBuilder(name, RuleSetConditions.none());
    }

    public static RuleSetBuilder onlyOne(String name) {
        return new RuleSetBuilder(name, RuleSetConditions.onlyOne());
    }
}
