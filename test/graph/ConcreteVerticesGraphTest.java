/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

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
    //   graph is empty / has a vertex with no edges / has vertices with edges
    
    @Test
    public void testToStringEmptyGraph() {
        assertEquals("Graph with 0 vertices:", new ConcreteVerticesGraph().toString());
    }
    
    @Test
    public void testToStringOneLonelyVertex() {
        ConcreteVerticesGraph g = new ConcreteVerticesGraph();
        g.add("A");
        assertEquals("Graph with 1 vertices:\n  A: (no outgoing edges)", g.toString());
    }
    
    @Test
    public void testToStringWithEdges() {
        ConcreteVerticesGraph g = new ConcreteVerticesGraph();
        g.set("A", "B", 3);
        g.set("A", "C", 5);
        assertEquals("Graph with 3 vertices:\n  A: B(3) C(5)"
                + "\n  B: (no outgoing edges)\n  C: (no outgoing edges)",
                g.toString());
    }
    
    /*
     * Testing Vertex...
     */
    
    // Testing strategy for Vertex
    //   constructor: valid label / null label
    //   setTarget: new target / existing target (update)
    //   removeTarget: existing target / target that isn't there
    //   getOutgoing: must be a copy, changing it must not change the Vertex
    //   toString: no edges / edges
    
    @Test
    public void testVertexLabelAndNoEdges() {
        Vertex v = new Vertex("A");
        assertEquals("A", v.getLabel());
        assertTrue(v.getOutgoing().isEmpty());
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex(null);
    }
    
    @Test
    public void testVertexSetTargetNewAndUpdate() {
        Vertex v = new Vertex("A");
        assertEquals(0, v.setTarget("B", 4));
        assertEquals(4, v.setTarget("B", 8));
        assertEquals(Integer.valueOf(8), v.getOutgoing().get("B"));
    }
    
    @Test
    public void testVertexRemoveTarget() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 4);
        assertEquals(4, v.removeTarget("B"));
        assertEquals("nothing left to remove", 0, v.removeTarget("B"));
        assertTrue(v.getOutgoing().isEmpty());
    }
    
    @Test
    public void testVertexGetOutgoingIsACopy() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 1);
        v.getOutgoing().put("C", 100);   // should only change the copy
        assertEquals(1, v.getOutgoing().size());
    }
    
    @Test
    public void testVertexToString() {
        Vertex v = new Vertex("A");
        assertEquals("A: (no outgoing edges)", v.toString());
        v.setTarget("C", 2);
        v.setTarget("B", 1);
        assertEquals("A: B(1) C(2)", v.toString());
    }
    
}