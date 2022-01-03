package org.algorithmx.rulii.test.validation.objectgraph;

import org.algorithmx.rulii.annotation.Validate;
import org.algorithmx.rulii.annotation.ValidationMarker;
import org.algorithmx.rulii.validation.beans.BeanHolder;
import org.algorithmx.rulii.validation.beans.SourceHolder;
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

        graph.traverse(node, new ObjectVisitor() {

            @Override
            public boolean visitCandidateStart(GraphNode node) {
                //System.err.println("XXX Node [" + node + "]");
                nodes.add(node);
                return true;
            }

        });

        /*Assert.assertTrue(nodes.get(0).getId() == 2
                && nodes.get(0).getName().equals("attributes") && nodes.get(0).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(1).getId() == 3
                && nodes.get(1).getName().equals("attributes") && nodes.get(1).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(2).getId() == 4
                && nodes.get(2).getName().equals("attributes") && nodes.get(2).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(3).getId() == 5
                && nodes.get(3).getName().equals("attributes") && nodes.get(3).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(4).getId() == 6
                && nodes.get(4).getName().equals("cars") && nodes.get(4).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(5).getId() == 7
                && nodes.get(5).getName().equals("cars") && nodes.get(5).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(6).getId() == 13
                && nodes.get(6).getName().equals("id") && nodes.get(6).getParent().getId() == 7);
        Assert.assertTrue(nodes.get(7).getId() == 14
                && nodes.get(7).getName().equals("make") && nodes.get(7).getParent().getId() == 7);
        Assert.assertTrue(nodes.get(8).getId() == 15
                && nodes.get(8).getName().equals("model") && nodes.get(8).getParent().getId() == 7);
        Assert.assertTrue(nodes.get(9).getId() == 16
                && nodes.get(9).getName().equals("year") && nodes.get(9).getParent().getId() == 7);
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
                && nodes.get(15).getName().equals("firstName") && nodes.get(15).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(16).getId() == 10
                && nodes.get(16).getName().equals("id") && nodes.get(16).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(17).getId() == 11
                && nodes.get(17).getName().equals("jobs") && nodes.get(17).getParent().getId() == 1);
        Assert.assertTrue(nodes.get(18).getId() == 12
                && nodes.get(18).getName().equals("lastName") && nodes.get(18).getParent().getId() == 1);*/
    }
}
