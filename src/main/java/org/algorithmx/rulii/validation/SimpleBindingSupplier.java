/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2021, Algorithmx Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.algorithmx.rulii.validation;

import org.algorithmx.rulii.core.context.RuleContext;
import org.algorithmx.rulii.lib.apache.StringUtils;
import org.algorithmx.rulii.lib.spring.util.Assert;

public final class SimpleBindingSupplier implements BindingSupplier {

    private final String bindingName;
    private final String parentBindingName;

    public SimpleBindingSupplier(String bindingName) {
        this(bindingName, null);
    }

    public SimpleBindingSupplier(String bindingName, String parentBindingName) {
        super();
        Assert.isTrue(StringUtils.isNotEmpty(bindingName), "bindingName must have text.");
        this.bindingName = bindingName;
        this.parentBindingName = parentBindingName;
    }

    @Override
    public String getName(RuleContext context) {
        return bindingName;
    }

    @Override
    public String getParentName(RuleContext context) {
        return parentBindingName;
    }

    @Override
    public String toString() {
        return "SimpleBindingSupplier{" +
                "bindingName='" + bindingName + '\'' +
                ", parentBindingName='" + parentBindingName + '\'' +
                '}';
    }
}
