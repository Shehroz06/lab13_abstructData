/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 *
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {

    // Testing strategy
    //
    // add(vertex):
    //   vertex is new / vertex already in graph
    //   graph is empty / graph is non-empty
    //
    // set(source, target, weight):
    //   weight: 0, > 0
    //   edge: does not exist yet / already exists
    //   source and target: both new, one new, both already in graph
    //   source == target (self-loop) / source != target
    //   return value: 0 (no previous edge), > 0 (previous weight)
    //
    // remove(vertex):
    //   vertex not in graph / vertex in graph
    //   vertex has no edges / has outgoing edges / has incoming edges / both
    //
    // vertices():
    //   graph is empty / graph is non-empty
    //   returned set cannot be used to modify the graph
    //
    // sources(target), targets(source):
    //   vertex not in graph / vertex with no edges
    //   vertex with one edge / vertex with several edges
    //   returned map is not linked to the graph (changing it does not change the graph)

    /**
     * Overridden by implementation-specific test classes.
     *
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();

    /* helpers so the tests run on Java 8 as well (no Set.of / Map.of) */
    private static Set<String> setOf(String... items) {
        return new HashSet<>(Arrays.asList(items));
    }

    private static Map<String, Integer> mapOf(Object... keysAndValues) {
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            map.put((String) keysAndValues[i], (Integer) keysAndValues[i + 1]);
        }
        return map;
    }

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // covers: vertices() on empty graph
    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    // covers: add() new vertex to empty and non-empty graph, add() duplicate vertex
    @Test
    public void testAddVerticesAndPreventDuplicates() {
        Graph<String> graph = emptyInstance();
        assertTrue("expected true when adding new vertex A", graph.add("A"));
        assertTrue("expected true when adding new vertex B", graph.add("B"));
        assertFalse("expected false when adding duplicate vertex A", graph.add("A"));
        assertEquals("expected exactly vertices A and B", setOf("A", "B"), graph.vertices());
    }

    // covers: set() new edge with new vertices, update existing edge,
    //         remove edge with weight 0, weight 0 on missing edge
    @Test
    public void testSetAddUpdateDeleteEdge() {
        Graph<String> graph = emptyInstance();

        assertEquals("expected 0 for a new edge", 0, graph.set("A", "B", 5));
        assertEquals("expected set() to add both vertices", setOf("A", "B"), graph.vertices());
        assertEquals(mapOf("B", 5), graph.targets("A"));
        assertEquals(mapOf("A", 5), graph.sources("B"));

        assertEquals("expected previous weight 5", 5, graph.set("A", "B", 10));
        assertEquals("expected updated weight 10", mapOf("B", 10), graph.targets("A"));

        assertEquals("expected previous weight 10", 10, graph.set("A", "B", 0));
        assertEquals("expected edge to be removed", Collections.emptyMap(), graph.targets("A"));
        assertEquals("expected vertices to stay after removing the edge",
                setOf("A", "B"), graph.vertices());

        assertEquals("expected 0 when removing a missing edge", 0, graph.set("A", "B", 0));
    }

    // covers: set() with one existing vertex and one new vertex
    @Test
    public void testSetWithOneExistingVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertEquals(0, graph.set("A", "C", 2));
        assertEquals(setOf("A", "C"), graph.vertices());
    }

    // covers: set() weight 0 on vertices that are not in the graph
    @Test
    public void testSetZeroWeightDoesNotAddVertices() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("X", "Y", 0));
        assertEquals(Collections.emptySet(), graph.vertices());
    }

    // covers: set() self-loop
    @Test
    public void testSetSelfLoop() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "A", 7));
        assertEquals(setOf("A"), graph.vertices());
        assertEquals(mapOf("A", 7), graph.targets("A"));
        assertEquals(mapOf("A", 7), graph.sources("A"));
    }

    // covers: set() edges in both directions are separate edges
    @Test
    public void testSetDirectedEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        graph.set("B", "A", 2);
        assertEquals(mapOf("B", 1), graph.targets("A"));
        assertEquals(mapOf("A", 2), graph.targets("B"));
    }

    // covers: remove() vertex not in graph
    @Test
    public void testRemoveMissingVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertFalse("removing a missing vertex should return false", graph.remove("X"));
        assertEquals(setOf("A"), graph.vertices());
    }

    // covers: remove() vertex with no edges
    @Test
    public void testRemoveIsolatedVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("B");
        assertTrue(graph.remove("A"));
        assertEquals(setOf("B"), graph.vertices());
    }

    // covers: remove() vertex with incoming and outgoing edges
    @Test
    public void testRemoveVertexWithEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        graph.set("B", "C", 4);
        graph.set("C", "A", 5);

        assertTrue("removing vertex B should return true", graph.remove("B"));
        assertEquals("expected A and C to remain", setOf("A", "C"), graph.vertices());
        assertEquals("edge A->B should be gone", Collections.emptyMap(), graph.targets("A"));
        assertEquals("edge B->C should be gone", Collections.emptyMap(), graph.sources("C"));
        assertEquals("edge C->A should remain", mapOf("A", 5), graph.targets("C"));
    }

    // covers: vertices() result cannot change the graph
    @Test
    public void testVerticesCannotModifyGraph() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        Set<String> vertices = graph.vertices();
        try {
            vertices.add("B");
        } catch (UnsupportedOperationException e) {
            // an unmodifiable set is fine
        }
        assertEquals("graph must not change", setOf("A"), graph.vertices());
    }

    // covers: sources()/targets() on missing vertex, isolated vertex,
    //         vertex with one edge and with several edges
    @Test
    public void testSourcesAndTargets() {
        Graph<String> graph = emptyInstance();
        graph.add("Isolated");
        graph.set("A", "B", 2);
        graph.set("C", "B", 6);
        graph.set("A", "D", 4);

        assertEquals(Collections.emptyMap(), graph.sources("Missing"));
        assertEquals(Collections.emptyMap(), graph.targets("Missing"));
        assertEquals(Collections.emptyMap(), graph.sources("Isolated"));
        assertEquals(Collections.emptyMap(), graph.targets("Isolated"));
        assertEquals(mapOf("A", 2, "C", 6), graph.sources("B"));
        assertEquals(mapOf("B", 2, "D", 4), graph.targets("A"));
        assertEquals(mapOf("A", 4), graph.sources("D"));
        assertEquals(Collections.emptyMap(), graph.targets("D"));
    }

    // covers: sources()/targets() results are not linked to the graph
    @Test
    public void testSourcesTargetsCannotModifyGraph() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        try {
            graph.targets("A").put("C", 9);
            graph.sources("B").clear();
        } catch (UnsupportedOperationException e) {
            // an unmodifiable map is fine
        }
        assertEquals(mapOf("B", 1), graph.targets("A"));
        assertEquals(mapOf("A", 1), graph.sources("B"));
        assertEquals(setOf("A", "B"), graph.vertices());
    }
}
