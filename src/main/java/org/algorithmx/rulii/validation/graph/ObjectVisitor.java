package org.algorithmx.rulii.validation.graph;

public interface ObjectVisitor<T extends GraphContext> {

    default boolean visitRoot(GraphNode rootNode, T context) {
        return true;
    }

    default boolean visitCandidateStart(GraphNode node, T context) { return true; }

    default boolean visitCandidateEnd(GraphNode node, T context) { return true; }

    default void traversalComplete(T context) {}
}
