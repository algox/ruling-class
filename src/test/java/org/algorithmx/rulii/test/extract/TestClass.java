package org.algorithmx.rulii.test.extract;

import org.algorithmx.rulii.annotation.Validate;
import org.algorithmx.rulii.validation.rules.notnull.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestClass {

    @Validate
    public Map<@NotNull String, @NotNull Map<@NotNull @Validate ? extends List<@NotNull ?>, @Validate @NotNull ?>> field1 = new HashMap<>();
    public List<@NotNull List<@NotNull String>> field2 = new ArrayList<>();
}
