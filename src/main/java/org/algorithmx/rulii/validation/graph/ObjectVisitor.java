package org.algorithmx.rulii.validation.graph;

public interface ObjectVisitor {

    default boolean visitRoot(GraphNode rootNode) {
        return true;
    }

    default boolean visitCandidate(GraphNode node) { return true; }

    default void traversalComplete() {}
}
