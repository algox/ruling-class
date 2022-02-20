package org.algorithmx.rulii.bind.match;

public final class BindingMatchingStrategyBuilder {

    private BindingMatchingStrategyType type;

    public BindingMatchingStrategyBuilder() {
        this(null);
    }

    public BindingMatchingStrategyBuilder(BindingMatchingStrategyType type) {
        super();
        this.type = type != null ? type : BindingMatchingStrategyType.getDefault();
    }

    public BindingMatchingStrategyBuilder type(BindingMatchingStrategyType type) {
        this.type = type;
        return this;
    }

    public BindingMatchingStrategy build() {
        return type.getStrategy();
    }
}
