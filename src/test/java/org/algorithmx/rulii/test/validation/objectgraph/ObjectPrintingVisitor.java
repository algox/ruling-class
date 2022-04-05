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

import org.algorithmx.rulii.validation.graph.GraphContext;
import org.algorithmx.rulii.validation.graph.GraphNode;
import org.algorithmx.rulii.validation.graph.ObjectVisitor;

public class ObjectPrintingVisitor implements ObjectVisitor {

    public ObjectPrintingVisitor() {
        super();
    }

    @Override
    public boolean visitRoot(GraphNode rootNode, GraphContext context) {
        System.err.println("XXX Root [" + rootNode + "]");
        return true;
    }

    @Override
    public boolean visitCandidateStart(GraphNode node, GraphContext context) {
        System.err.println("XXX Candidate [" + node + "]");
        return true;
    }

    @Override
    public void traversalComplete(GraphContext context) {
        System.err.println("XXX Done");
    }
}
