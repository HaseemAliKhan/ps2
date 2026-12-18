/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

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
    //   add(vertex):
    //     graph state: empty graph / graph that already has the vertex /
    //                  graph that has other vertices but not this one
    //     return value: true (new vertex) / false (duplicate)
    //   set(source, target, weight):
    //     weight: 0 / positive
    //     edge already exists: yes / no
    //     vertices already exist: both / none (set must create them)
    //     return value: 0 for a new edge, old weight for an update/removal
    //     special case: weight 0 on an edge that doesn't exist
    //   remove(vertex):
    //     vertex exists / doesn't exist
    //     vertex has no edges / has outgoing edges / has incoming edges
    //   vertices():
    //     empty graph / graph with several vertices
    //     returned set must not change the graph if modified
    //   sources(target):
    //     no incoming edges / one incoming / many incoming
    //     label that is not in the graph at all
    //   targets(source):
    //     no outgoing edges / one outgoing / many outgoing
    //     label that is not in the graph at all
    //   direction matters: an edge a->b must not show up as b->a
    
    /**
     * Overridden by implementation-specific test classes.
     * 
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }
    
    /* ---------------- add() ---------------- */
    
    @Test
    public void testAddNewVertex() {
        Graph<String> g = emptyInstance();
        assertTrue("adding a new vertex should return true", g.add("A"));
        assertEquals(Collections.singleton("A"), g.vertices());
    }
    
    @Test
    public void testAddDuplicateVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse("adding the same vertex twice should return false", g.add("A"));
        assertEquals("duplicate should not change the graph",
                1, g.vertices().size());
    }
    
    @Test
    public void testAddSeveralVertices() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertTrue(g.add("B"));
        assertTrue(g.add("C"));
        Set<String> expected = new HashSet<>();
        expected.add("A");
        expected.add("B");
        expected.add("C");
        assertEquals(expected, g.vertices());
    }
    
    /* ---------------- set() ---------------- */
    
    @Test
    public void testSetNewEdgeReturnsZero() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals("no edge before so previous weight is 0",
                0, g.set("A", "B", 5));
        assertEquals(Integer.valueOf(5), g.targets("A").get("B"));
    }
    
    @Test
    public void testSetCreatesMissingVertices() {
        Graph<String> g = emptyInstance();
        g.set("X", "Y", 3);   // neither X nor Y was added before
        Set<String> expected = new HashSet<>();
        expected.add("X");
        expected.add("Y");
        assertEquals("set should add the missing vertices", expected, g.vertices());
    }
    
    @Test
    public void testSetUpdateExistingEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 2);
        assertEquals("should return the old weight", 2, g.set("A", "B", 9));
        assertEquals(Integer.valueOf(9), g.targets("A").get("B"));
        assertEquals("still only one edge", 1, g.targets("A").size());
    }
    
    @Test
    public void testSetZeroRemovesEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        assertEquals("removing should return the old weight", 4, g.set("A", "B", 0));
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
        assertTrue("vertices must stay in the graph",
                g.vertices().contains("A") && g.vertices().contains("B"));
    }
    
    @Test
    public void testSetZeroOnMissingEdge() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals(0, g.set("A", "B", 0));
        assertEquals(2, g.vertices().size());
        assertTrue(g.targets("A").isEmpty());
    }
    
    @Test
    public void testSetSelfLoop() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "A", 7));
        assertEquals(Integer.valueOf(7), g.targets("A").get("A"));
        assertEquals(Integer.valueOf(7), g.sources("A").get("A"));
    }
    
    /* ---------------- remove() ---------------- */
    
    @Test
    public void testRemoveExistingVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.remove("A"));
        assertTrue(g.vertices().isEmpty());
    }
    
    @Test
    public void testRemoveMissingVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse("A graph without Z can't remove Z", g.remove("Z"));
        assertEquals(1, g.vertices().size());
    }
    
    @Test
    public void testRemoveVertexAlsoRemovesItsEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);   // A -> B
        g.set("B", "C", 2);   // B -> C
        g.set("C", "B", 3);   // C -> B
        assertTrue(g.remove("B"));
        
        assertFalse(g.vertices().contains("B"));
        assertTrue("edge A->B should be gone", g.targets("A").isEmpty());
        assertTrue("edge C->B should be gone", g.targets("C").isEmpty());
        assertTrue("edge B->C should be gone", g.sources("C").isEmpty());
    }
    
    @Test
    public void testRemoveThenAddAgainHasNoOldEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.remove("B");
        assertTrue(g.add("B"));
        assertTrue("old edge must not come back", g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
    }
    
    /* ---------------- vertices() ---------------- */
    
    @Test
    public void testVerticesReflectsGraph() {
        Graph<String> g = emptyInstance();
        g.add("one");
        g.add("two");
        assertEquals(2, g.vertices().size());
        assertTrue(g.vertices().contains("one"));
        assertTrue(g.vertices().contains("two"));
    }
    
    @Test
    public void testVerticesCannotBeUsedToChangeGraph() {
        Graph<String> g = emptyInstance();
        g.add("A");
        try {
            g.vertices().add("hacked");   // may throw, that is fine
        } catch (UnsupportedOperationException e) {
            // expected for an unmodifiable set
        }
        assertEquals("graph must not be affected", 1, g.vertices().size());
        assertFalse(g.vertices().contains("hacked"));
    }
    
    /* ---------------- sources() / targets() ---------------- */
    
    @Test
    public void testSourcesEmptyWhenNoIncomingEdges() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertEquals(Collections.emptyMap(), g.sources("A"));
    }
    
    @Test
    public void testTargetsEmptyWhenNoOutgoingEdges() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertEquals(Collections.emptyMap(), g.targets("A"));
    }
    
    @Test
    public void testSourcesAndTargetsOfUnknownLabel() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.sources("nope").isEmpty());
        assertTrue(g.targets("nope").isEmpty());
    }
    
    @Test
    public void testSourcesWithManyIncomingEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "T", 1);
        g.set("B", "T", 2);
        g.set("C", "T", 3);
        g.set("T", "A", 99);   // outgoing from T, must not appear in sources
        
        Map<String, Integer> expected = new HashMap<>();
        expected.put("A", 1);
        expected.put("B", 2);
        expected.put("C", 3);
        assertEquals(expected, g.sources("T"));
    }
    
    @Test
    public void testTargetsWithManyOutgoingEdges() {
        Graph<String> g = emptyInstance();
        g.set("S", "A", 10);
        g.set("S", "B", 20);
        g.set("C", "S", 99);   // incoming to S, must not appear in targets
        
        Map<String, Integer> expected = new HashMap<>();
        expected.put("A", 10);
        expected.put("B", 20);
        assertEquals(expected, g.targets("S"));
    }
    
    @Test
    public void testEdgeDirectionMatters() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 6);
        assertEquals(Integer.valueOf(6), g.targets("A").get("B"));
        assertEquals(Integer.valueOf(6), g.sources("B").get("A"));
        assertTrue("no edge from B to A", g.targets("B").isEmpty());
        assertTrue("no edge into A", g.sources("A").isEmpty());
    }
    
    @Test
    public void testTwoEdgesBetweenSameVerticesInBothDirections() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "A", 2);
        assertEquals(Integer.valueOf(1), g.targets("A").get("B"));
        assertEquals(Integer.valueOf(2), g.targets("B").get("A"));
    }
    
}