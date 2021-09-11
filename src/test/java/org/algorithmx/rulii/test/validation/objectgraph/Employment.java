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

package org.algorithmx.rulii.test.validation.objectgraph;

import org.algorithmx.rulii.annotation.Validate;
import org.algorithmx.rulii.core.Identifiable;
import org.algorithmx.rulii.validation.rules.notnull.NotNull;

import java.math.BigDecimal;

public class Employment implements Identifiable {

    @NotNull
    private String id;
    private String company;
    private BigDecimal salary;
    @Validate
    private Address address;

    public Employment(String id, String company, BigDecimal salary, Address address) {
        super();
        this.id = id;
        this.company = company;
        this.salary = salary;
        this.address = address;
    }

    @Override
    public String getName() {
        return id;
    }

    public String getCompany() {
        return company;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public Address getAddress() {
        return address;
    }

    @Override
    public String toString() {
        return "Employment{" +
                "id='" + id + '\'' +
                ", company='" + company + '\'' +
                ", salary=" + salary +
                ", address=" + address +
                '}';
    }
}
