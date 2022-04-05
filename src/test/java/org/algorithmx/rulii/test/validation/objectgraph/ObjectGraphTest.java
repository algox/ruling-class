/*
 * This software is licensed under the Apache 2 license, quoted below.
 *
 * Copyright (c) 1999-2022, Algorithmx Inc.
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
import org.algorithmx.rulii.annotation.ValidationMarker;
import org.algorithmx.rulii.validation.beans.BeanHolder;
import org.algorithmx.rulii.validation.beans.SourceHolder;
import org.algorithmx.rulii.validation.graph.GraphContext;
import org.algorithmx.rulii.validation.graph.GraphNode;
import org.algorithmx.rulii.validation.graph.ObjectGraph;
import org.algorithmx.rulii.validation.graph.ObjectVisitor;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ObjectGraphTest {

    public ObjectGraphTest() {
        super();
    }

    @Test
    public void test1() {
        GraphNode.resetCounter();

        Person data = Person.createPerson1();
        SourceHolder holder = new BeanHolder(data, TestClass.class, null, true);
        GraphNode node = new GraphNode(data, holder);
        ObjectGraph graph = new ObjectGraph(ValidationMarker.class, Validate.class);
        graph.setFieldComparator(Comparator.comparing(SourceHolder::getName));
        List<GraphNode> nodes = new ArrayList<>();

        graph.traverse(node, GraphContext.empty(), new ObjectVisitor() {
            @Override
            public boolean visitCandidateStart(GraphNode node, GraphContext context) {
                //System.err.println("XXX Node [" + node + "]");
                nodes.add(node);
                return true;
            }
        });

        Assert.assertTrue(nodes.get(0).getId() == 1
                && nodes.get(0).getName().equals("Person") && nodes.get(0).getParent() == null);

        Assert.assertTrue(nodes.get(1).getId() == 2
                && nodes.get(1).getName().equals("address") && nodes.get(1).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(2).getId() == 14
                && nodes.get(2).getName().equals("country") && nodes.get(2).getParent().getId() == 2);
        Assert.assertTrue(nodes.get(3).getId() == 15
                && nodes.get(3).getName().equals("id") && nodes.get(3).getParent().getId() == 2);
        Assert.assertTrue(nodes.get(4).getId() == 16
                && nodes.get(4).getName().equals("streetNumber") && nodes.get(4).getParent().getId() == 2);

        Assert.assertTrue(nodes.get(5).getId() == 3
                && nodes.get(5).getName().equals("attributes") && nodes.get(5).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(6).getId() == 4
                && nodes.get(6).getName().equals("attributes") && nodes.get(6).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(7).getId() == 5
                && nodes.get(7).getName().equals("attributes") && nodes.get(7).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(8).getId() == 6
                && nodes.get(8).getName().equals("attributes") && nodes.get(8).getParent().getId() == 1);

        Assert.assertTrue(nodes.get(9).getId() == 7
                && nodes.get(9).getName().equals("cars") && nodes.get(9).getParent().getId() == 1);

        Assert.assertTrue(nodes.get(10).getId() == 8
                && nodes.get(10).getName().equals("cars") && nodes.get(10).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(11).getId() == 17
                && nodes.get(11).getName().equals("id") && nodes.get(11).getParent().getId() == 8);
        Assert.assertTrue(nodes.get(12).getId() == 18
                && nodes.get(12).getName().equals("make") && nodes.get(12).getParent().getId() == 8);
        Assert.assertTrue(nodes.get(13).getId() == 19
                && nodes.get(13).getName().equals("model") && nodes.get(13).getParent().getId() == 8);
        Assert.assertTrue(nodes.get(14).getId() == 20
                && nodes.get(14).getName().equals("year") && nodes.get(14).getParent().getId() == 8);

        Assert.assertTrue(nodes.get(15).getId() == 9
                && nodes.get(15).getName().equals("cars") && nodes.get(15).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(16).getId() == 21
                && nodes.get(16).getName().equals("id") && nodes.get(16).getParent().getId() == 9);
        Assert.assertTrue(nodes.get(17).getId() == 22
                && nodes.get(17).getName().equals("make") && nodes.get(17).getParent().getId() == 9);
        Assert.assertTrue(nodes.get(18).getId() == 23
                && nodes.get(18).getName().equals("model") && nodes.get(18).getParent().getId() == 9);
        Assert.assertTrue(nodes.get(19).getId() == 24
                && nodes.get(19).getName().equals("year") && nodes.get(19).getParent().getId() == 9);

        Assert.assertTrue(nodes.get(20).getId() == 10
                && nodes.get(20).getName().equals("firstName") && nodes.get(20).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(21).getId() == 11
                && nodes.get(21).getName().equals("id") && nodes.get(21).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(22).getId() == 12
                && nodes.get(22).getName().equals("jobs") && nodes.get(22).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(23).getId() == 13
                && nodes.get(23).getName().equals("lastName") && nodes.get(23).getParent().getId() == 1);
    }
}
