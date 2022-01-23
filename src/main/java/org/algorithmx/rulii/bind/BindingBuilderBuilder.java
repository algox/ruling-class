package org.algorithmx.rulii.bind;

import org.algorithmx.rulii.lib.spring.util.Assert;

public final class BindingBuilderBuilder {

    private static final BindingBuilderBuilder instance = new BindingBuilderBuilder();

    private BindingBuilderBuilder() {
        super();
    }

    public static BindingBuilderBuilder getInstance() {
        return instance;
    }

    /**
     * Creates a new builder with the given name/value function.
     *
     * @param declaration function with name/value.
     * @return new Binding Builder.
     */
    public BindingBuilder with(BindingDeclaration declaration) {
        Assert.notNull(declaration, "declaration cannot be null.");
        BindingBuilder result = new BindingBuilder(declaration.name());
        result.value(declaration.value());
        return result;
    }

    /**
     * Creates a new builder with the Binding name.
     *
     * @param name Binding name.
     * @return new Binding Builder.
     */
    public BindingBuilder with(String name) {
        return new BindingBuilder(name);
    }

}
