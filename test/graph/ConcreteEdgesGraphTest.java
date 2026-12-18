/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 *
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    /*
     * Provide a ConcreteEdgesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    /*
     * Testing ConcreteEdgesGraph...
     */

    // Testing strategy for ConcreteEdgesGraph.toString()
    //   graph is empty / has vertices but no edges / has edges

    @Test
    public void testToStringEmptyGraph() {
        String text = emptyInstance().toString();
        assertTrue(text.contains("Vertices"));
        assertFalse(text.contains("->"));
    }

    @Test
    public void testToStringWithEdges() {
        Graph<String> graph = emptyInstance();
        graph.add("C");
        graph.set("A", "B", 5);
        String text = graph.toString();
        assertTrue("should list every vertex",
                text.contains("A") && text.contains("B") && text.contains("C"));
        assertTrue("should show the edge", text.contains("A -> B (5)"));
    }

    /*
     * Testing Edge...
     */

    // Testing strategy for Edge
    //   constructor: valid input, null source, null target, negative weight, weight 0
    //   getSource(), getTarget(), getWeight(): return the values given to the constructor
    //   toString(): "source -> target (weight)"

    @Test
    public void testEdgeGetters() {
        Edge edge = new Edge("A", "B", 7);
        assertEquals("A", edge.getSource());
        assertEquals("B", edge.getTarget());
        assertEquals(7, edge.getWeight());
    }

    @Test
    public void testEdgeZeroWeightAllowed() {
        assertEquals(0, new Edge("A", "B", 0).getWeight());
    }

    @Test
    public void testEdgeToString() {
        assertEquals("A -> B (7)", new Edge("A", "B", 7).toString());
    }

    @Test(expected=IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "B", 1);
    }

    @Test(expected=IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("A", null, 1);
    }

    @Test(expected=IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("A", "B", -1);
    }
}
