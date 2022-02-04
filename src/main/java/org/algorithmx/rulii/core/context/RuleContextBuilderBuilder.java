package org.algorithmx.rulii.core.context;

import org.algorithmx.rulii.bind.BindingDeclaration;
import org.algorithmx.rulii.bind.Bindings;
import org.algorithmx.rulii.config.RuliiConfiguration;
import org.algorithmx.rulii.config.RuliiSystem;
import org.algorithmx.rulii.lib.spring.util.Assert;

public class RuleContextBuilderBuilder {

    private static RuleContextBuilderBuilder instance = new RuleContextBuilderBuilder();

    private RuleContextBuilderBuilder() {
        super();
    }

    public static RuleContextBuilderBuilder getInstance() {
        return instance;
    }

    public RuleContextBuilder empty() {
        return new RuleContextBuilder();
    }

    public RuleContextBuilder with(RuliiConfiguration configuration) {
        return new RuleContextBuilder(configuration);
    }

    public RuleContextBuilder with(RuleContext context) {
        return new RuleContextBuilder(context);
    }

    /**
     * Sets the Bindings to use.
     *
     * @param bindings Bindings to use.
     * @return this for fluency.
     */
    public RuleContextBuilder with(Bindings bindings) {
        Assert.notNull(bindings, "bindings cannot be null.");
        RuleContextBuilder result = new RuleContextBuilder(RuliiSystem.getInstance().getConfiguration());
        result.bindings(bindings);
        return result;
    }

    public RuleContextBuilder with(BindingDeclaration...params) {
        Bindings bindings = Bindings.builder().standard();
        if (params != null) bindings.bind(params);
        return with(bindings);
    }

    public RuleContext build() {
        return with(Bindings.builder().standard()).build();
    }

    public RuleContext build(Bindings bindings) {
        return with(bindings).build();
    }

    public RuleContext build(BindingDeclaration...params) {
        return with(params).build();
    }

}
