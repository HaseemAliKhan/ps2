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
    //   graph is empty / graph has vertices but no edges / graph has edges
    
    @Test
    public void testToStringEmptyGraph() {
        assertEquals("Graph with 0 vertices: []\nEdges: none",
                new ConcreteEdgesGraph().toString());
    }
    
    @Test
    public void testToStringOnlyVertices() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.add("B");
        g.add("A");
        assertEquals("Graph with 2 vertices: [A, B]\nEdges: none", g.toString());
    }
    
    @Test
    public void testToStringWithEdges() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.set("A", "B", 4);
        g.set("B", "C", 2);
        assertEquals("Graph with 3 vertices: [A, B, C]\nEdges: A -> B (4), B -> C (2)",
                g.toString());
    }
    
    /*
     * Testing Edge...
     */
    
    // Testing strategy for Edge
    //   constructor: valid input / null source / null target / negative weight
    //                (weight 0 is allowed by the spec of the constructor)
    //   getSource, getTarget, getWeight: just compare with what was given
    //   toString: check the "source -> target (weight)" format
    
    @Test
    public void testEdgeGetters() {
        Edge e = new Edge("A", "B", 7);
        assertEquals("A", e.getSource());
        assertEquals("B", e.getTarget());
        assertEquals(7, e.getWeight());
    }
    
    @Test
    public void testEdgeToString() {
        assertEquals("A -> B (7)", new Edge("A", "B", 7).toString());
    }
    
    @Test
    public void testEdgeZeroWeightAllowed() {
        assertEquals(0, new Edge("A", "B", 0).getWeight());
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