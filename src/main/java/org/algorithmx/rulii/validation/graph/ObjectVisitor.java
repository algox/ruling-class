package org.algorithmx.rulii.validation.graph;

public interface ObjectVisitor {

    default boolean visitRoot(GraphNode rootNode) {
        return true;
    }

    default boolean visitCandidateStart(GraphNode node) { return true; }

    default boolean visitCandidateEnd(GraphNode node) { return true; }

    default void traversalComplete() {}
}
