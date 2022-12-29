/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2023, Algorithmx Inc.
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
package org.algorithmx.rulii.bind.load;

import org.algorithmx.rulii.lib.spring.util.Assert;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.function.Predicate;

/**
 * Default Field Filter for FieldBindingLoader. Loads all non-static/no synthetic fields.
 *
 * @author Max Arulananthan
 * @since 1.0
 */
public class DefaultFieldFilter implements Predicate<Field> {

    public DefaultFieldFilter() {
        super();
    }

    @Override
    public boolean test(Field field) {
        Assert.notNull(field, "field cannot be null.");
        return !field.isSynthetic() && !Modifier.isStatic(field.getModifiers());
    }
}
