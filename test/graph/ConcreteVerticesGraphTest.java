/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 *
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    /*
     * Provide a ConcreteVerticesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    /*
     * Testing ConcreteVerticesGraph...
     */

    // Testing strategy for ConcreteVerticesGraph.toString()
    //   graph is empty / has vertices but no edges / has edges

    @Test
    public void testToStringEmptyGraph() {
        String text = emptyInstance().toString();
        assertTrue(text.contains("Graph"));
        assertFalse(text.contains("="));
    }

    @Test
    public void testToStringWithEdges() {
        Graph<String> graph = emptyInstance();
        graph.add("C");
        graph.set("A", "B", 5);
        String text = graph.toString();
        assertTrue("should show the edge", text.contains("A -> {B=5}"));
        assertTrue("should show vertex without edges", text.contains("C -> {}"));
    }

    /*
     * Testing Vertex...
     */

    // Testing strategy for Vertex
    //   constructor: valid label, null label
    //   setTarget(): new target, existing target, weight <= 0
    //   removeTarget(): existing target, missing target
    //   getTargets(): returns a copy, changing it does not change the vertex
    //   toString(): "label -> {target=weight}"

    @Test
    public void testVertexNew() {
        Vertex vertex = new Vertex("A");
        assertEquals("A", vertex.getLabel());
        assertEquals(Collections.emptyMap(), vertex.getTargets());
    }

    @Test(expected=IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex(null);
    }

    @Test
    public void testVertexSetAndRemoveTarget() {
        Vertex vertex = new Vertex("A");
        assertEquals(0, vertex.setTarget("B", 3));
        assertEquals(3, vertex.setTarget("B", 8));
        assertEquals(Collections.singletonMap("B", 8), vertex.getTargets());
        assertEquals(8, vertex.removeTarget("B"));
        assertEquals(0, vertex.removeTarget("B"));
        assertEquals(Collections.emptyMap(), vertex.getTargets());
    }

    @Test(expected=IllegalArgumentException.class)
    public void testVertexSetTargetZeroWeight() {
        new Vertex("A").setTarget("B", 0);
    }

    @Test
    public void testVertexGetTargetsIsCopy() {
        Vertex vertex = new Vertex("A");
        vertex.setTarget("B", 1);
        Map<String, Integer> targets = vertex.getTargets();
        targets.put("C", 2);
        assertEquals(Collections.singletonMap("B", 1), vertex.getTargets());
    }

    @Test
    public void testVertexToString() {
        Vertex vertex = new Vertex("A");
        vertex.setTarget("B", 4);
        assertEquals("A -> {B=4}", vertex.toString());
    }
}
