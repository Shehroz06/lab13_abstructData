/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = the weighted directed graph whose vertices are the
    //     labels in vertices, and which has an edge from e.getSource() to
    //     e.getTarget() with weight e.getWeight() for every Edge e in edges
    // Representation invariant:
    //   - vertices and edges contain no null elements
    //   - the source and target of every edge are in vertices
    //   - every edge has weight > 0
    //   - no two edges have the same (source, target) pair
    // Safety from rep exposure:
    //   - vertices and edges are private final and never returned directly
    //   - String and Edge are immutable, so sharing them is safe
    //   - vertices() returns an unmodifiable copy of the set
    //   - sources() and targets() return new HashMaps

    /** Create an empty graph. */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    /** Check that the rep invariant holds. */
    private void checkRep() {
        Set<String> seenPairs = new HashSet<>();
        for (String vertex : vertices) {
            assert vertex != null : "vertex cannot be null";
        }
        for (Edge edge : edges) {
            assert edge != null : "edge cannot be null";
            assert vertices.contains(edge.getSource()) : "edge source must be a vertex";
            assert vertices.contains(edge.getTarget()) : "edge target must be a vertex";
            assert edge.getWeight() > 0 : "edge weight must be positive";
            assert seenPairs.add(edge.getSource() + "\0" + edge.getTarget()) : "duplicate edge";
        }
    }

    @Override public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex cannot be null");
        }
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override public int set(String source, String target, int weight) {
        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("source/target must be non-null and weight non-negative");
        }
        int previousWeight = 0;
        Iterator<Edge> iterator = edges.iterator();
        while (iterator.hasNext()) {
            Edge edge = iterator.next();
            if (edge.getSource().equals(source) && edge.getTarget().equals(target)) {
                previousWeight = edge.getWeight();
                iterator.remove();
                break;
            }
        }
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return previousWeight;
    }

    @Override public boolean remove(String vertex) {
        if (!vertices.remove(vertex)) {
            return false;
        }
        Iterator<Edge> iterator = edges.iterator();
        while (iterator.hasNext()) {
            Edge edge = iterator.next();
            if (edge.getSource().equals(vertex) || edge.getTarget().equals(vertex)) {
                iterator.remove();
            }
        }
        checkRep();
        return true;
    }

    @Override public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getTarget().equals(target)) {
                result.put(edge.getSource(), edge.getWeight());
            }
        }
        return result;
    }

    @Override public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getSource().equals(source)) {
                result.put(edge.getTarget(), edge.getWeight());
            }
        }
        return result;
    }

    /**
     * @return a human-readable view of the graph: its vertices, then one line per edge
     */
    @Override public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertices: ").append(vertices).append("\nEdges:");
        for (Edge edge : edges) {
            sb.append("\n  ").append(edge);
        }
        return sb.toString();
    }
}

/**
 * An immutable directed, weighted edge between two String vertex labels.
 * This class is internal to the rep of ConcreteEdgesGraph.
 *
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = the directed edge source -> target
    //     that has the given weight
    // Representation invariant:
    //   source != null, target != null, weight >= 0
    // Safety from rep exposure:
    //   all fields are private final and of immutable types (String, int)

    /**
     * Create a new edge.
     *
     * @param source label of the source vertex, not null
     * @param target label of the target vertex, not null
     * @param weight weight of the edge, must be non-negative
     * @throws IllegalArgumentException if source or target is null or weight is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("source/target must be non-null and weight non-negative");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    /** Check that the rep invariant holds. */
    private void checkRep() {
        assert source != null : "source cannot be null";
        assert target != null : "target cannot be null";
        assert weight >= 0 : "weight cannot be negative";
    }

    /** @return the source vertex of this edge */
    public String getSource() {
        return source;
    }

    /** @return the target vertex of this edge */
    public String getTarget() {
        return target;
    }

    /** @return the weight of this edge */
    public int getWeight() {
        return weight;
    }

    /** @return this edge in the form "source -> target (weight)" */
    @Override public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
