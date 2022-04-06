package org.algorithmx.rulii.bind.match;

import org.algorithmx.rulii.lib.spring.util.Assert;

public final class BindingMatchingStrategyBuilder {

    private BindingMatchingStrategyType type;

    public BindingMatchingStrategyBuilder() {
        this(BindingMatchingStrategyType.getDefault());
    }

    public BindingMatchingStrategyBuilder(BindingMatchingStrategyType type) {
        super();
        Assert.notNull(type, "type cannot be null.");
        this.type = type;
    }

    public BindingMatchingStrategyBuilder type(BindingMatchingStrategyType type) {
        this.type = type;
        return this;
    }

    public BindingMatchingStrategyBuilder matchByName() {
        this.type = BindingMatchingStrategyType.MATCH_BY_NAME;
        return this;
    }

    public BindingMatchingStrategyBuilder matchByType() {
        this.type = BindingMatchingStrategyType.MATCH_BY_TYPE;
        return this;
    }

    public BindingMatchingStrategyBuilder matchByNameAndType() {
        this.type = BindingMatchingStrategyType.MATCH_BY_NAME_AND_TYPE;
        return this;
    }

    public BindingMatchingStrategyBuilder matchByNameThenByType() {
        this.type = BindingMatchingStrategyType.MATCH_BY_NAME_THEN_BY_TYPE;
        return this;
    }

    public BindingMatchingStrategyBuilder matchByNameAndTypeThenByJustType() {
        this.type = BindingMatchingStrategyType.MATCH_BY_NAME_AND_TYPE_THEN_BY_JUST_BY_TYPE;
        return this;
    }

    public BindingMatchingStrategyBuilder matchByNameThenByNonJvmType() {
        this.type = BindingMatchingStrategyType.MATCH_BY_NAME_THEN_BY_NON_JVM_TYPE;
        return this;
    }

    public BindingMatchingStrategy build() {
        return type.getStrategy();
    }
}
