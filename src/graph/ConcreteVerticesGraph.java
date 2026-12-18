/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = the weighted directed graph whose vertices are the labels
    //     of the Vertex objects in vertices, and which has an edge v -> t with
    //     weight w for every vertex v whose targets map contains t -> w
    // Representation invariant:
    //   - vertices contains no null elements
    //   - no two Vertex objects have the same label
    //   - every target of every vertex is the label of some Vertex in vertices
    //   - every edge weight is > 0 (checked by Vertex)
    // Safety from rep exposure:
    //   - vertices is private final and never returned
    //   - Vertex objects are mutable but never leave this class
    //   - vertices() returns an unmodifiable new Set of (immutable) Strings
    //   - sources() and targets() return new HashMaps

    /** Create an empty graph. */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    /** Check that the rep invariant holds. */
    private void checkRep() {
        Set<String> labels = new HashSet<>();
        for (Vertex vertex : vertices) {
            assert vertex != null : "vertex cannot be null";
            assert labels.add(vertex.getLabel()) : "duplicate vertex label";
        }
        for (Vertex vertex : vertices) {
            for (String target : vertex.getTargets().keySet()) {
                assert labels.contains(target) : "edge target must be a vertex";
            }
        }
    }

    /** @return the Vertex with this label, or null if there is none */
    private Vertex findVertex(String label) {
        for (Vertex vertex : vertices) {
            if (vertex.getLabel().equals(label)) {
                return vertex;
            }
        }
        return null;
    }

    @Override public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex cannot be null");
        }
        if (findVertex(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override public int set(String source, String target, int weight) {
        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("source/target must be non-null and weight non-negative");
        }
        Vertex sourceVertex = findVertex(source);
        if (weight == 0) {
            int previous = (sourceVertex == null) ? 0 : sourceVertex.removeTarget(target);
            checkRep();
            return previous;
        }
        if (sourceVertex == null) {
            sourceVertex = new Vertex(source);
            vertices.add(sourceVertex);
        }
        if (findVertex(target) == null) {
            vertices.add(new Vertex(target));
        }
        int previous = sourceVertex.setTarget(target, weight);
        checkRep();
        return previous;
    }

    @Override public boolean remove(String vertex) {
        Vertex toRemove = findVertex(vertex);
        if (toRemove == null) {
            return false;
        }
        vertices.remove(toRemove);
        for (Vertex other : vertices) {
            other.removeTarget(vertex);
        }
        checkRep();
        return true;
    }

    @Override public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex vertex : vertices) {
            labels.add(vertex.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }

    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex vertex : vertices) {
            Integer weight = vertex.getTargets().get(target);
            if (weight != null) {
                result.put(vertex.getLabel(), weight);
            }
        }
        return result;
    }

    @Override public Map<String, Integer> targets(String source) {
        Vertex sourceVertex = findVertex(source);
        if (sourceVertex == null) {
            return new HashMap<>();
        }
        return sourceVertex.getTargets();
    }

    /**
     * @return a human-readable view of the graph: one line per vertex
     *         with its outgoing edges, e.g. "A -> {B=5}"
     */
    @Override public String toString() {
        StringBuilder sb = new StringBuilder("Graph:");
        for (Vertex vertex : vertices) {
            sb.append("\n  ").append(vertex);
        }
        return sb.toString();
    }
}

/**
 * A mutable vertex with a String label and its outgoing weighted edges.
 * This class is internal to the rep of ConcreteVerticesGraph.
 *
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();

    // Abstraction function:
    //   AF(label, targets) = the vertex named label, with an outgoing edge to
    //     every key t of targets, whose weight is targets.get(t)
    // Representation invariant:
    //   label != null; targets has no null keys or values; every weight > 0
    // Safety from rep exposure:
    //   label is private final and immutable; targets is private final and
    //   getTargets() returns a copy of it

    /**
     * Create a vertex with no outgoing edges.
     *
     * @param label the label of the vertex, not null
     * @throws IllegalArgumentException if label is null
     */
    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label cannot be null");
        }
        this.label = label;
        checkRep();
    }

    /** Check that the rep invariant holds. */
    private void checkRep() {
        assert label != null : "label cannot be null";
        for (Map.Entry<String, Integer> entry : targets.entrySet()) {
            assert entry.getKey() != null : "target cannot be null";
            assert entry.getValue() != null && entry.getValue() > 0 : "weight must be positive";
        }
    }

    /** @return the label of this vertex */
    public String getLabel() {
        return label;
    }

    /** @return a copy of the outgoing edges of this vertex: target label -> weight */
    public Map<String, Integer> getTargets() {
        return new HashMap<>(targets);
    }

    /**
     * Add or update the edge from this vertex to target.
     *
     * @param target label of the target vertex, not null
     * @param weight weight of the edge, must be > 0
     * @return the previous weight of the edge, or 0 if there was none
     * @throws IllegalArgumentException if target is null or weight is not positive
     */
    public int setTarget(String target, int weight) {
        if (target == null || weight <= 0) {
            throw new IllegalArgumentException("target must be non-null and weight positive");
        }
        Integer previous = targets.put(target, weight);
        checkRep();
        return previous == null ? 0 : previous;
    }

    /**
     * Remove the edge from this vertex to target, if there is one.
     *
     * @param target label of the target vertex
     * @return the weight of the removed edge, or 0 if there was none
     */
    public int removeTarget(String target) {
        Integer previous = targets.remove(target);
        checkRep();
        return previous == null ? 0 : previous;
    }

    /** @return this vertex in the form "label -> {target=weight, ...}" */
    @Override public String toString() {
        return label + " -> " + targets;
    }
}
