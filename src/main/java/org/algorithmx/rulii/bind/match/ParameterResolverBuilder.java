package org.algorithmx.rulii.bind.match;

public final class ParameterResolverBuilder {

    private boolean autoConvert = true;

    public ParameterResolverBuilder() {
        this(true);
    }

    public ParameterResolverBuilder(boolean autoConvert) {
        super();
        this.autoConvert = autoConvert;
    }

    public ParameterResolverBuilder autoConvert(boolean autoConvert) {
        this.autoConvert = autoConvert;
        return this;
    }

    public ParameterResolver build() {
        return new DefaultParameterResolver(autoConvert);
    }
}
