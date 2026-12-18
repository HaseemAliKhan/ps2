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
    //   AF(vertices, edges) = the weighted directed graph whose vertex labels
    //   are the strings in 'vertices' and which has one directed edge
    //   source -> target with the given weight for every Edge in 'edges'.
    // Representation invariant:
    //   - vertices and edges are not null, and no vertex label is null
    //   - every Edge in edges has its source AND target inside vertices
    //   - every edge has weight > 0 (zero weight means "no edge")
    //   - no two Edges in the list have the same (source, target) pair
    // Safety from rep exposure:
    //   - both fields are private and final
    //   - Strings and Edge are immutable so they are safe to share
    //   - vertices() returns an unmodifiable copy, sources() and targets()
    //     build brand new maps every time, so the caller never gets a
    //     reference to our internal set/list
    
    /** Make an empty graph (no vertices, no edges). */
    public ConcreteEdgesGraph() {
        checkRep();
    }
    
    // checks that the rep invariant still holds, called after every mutation
    private void checkRep() {
        assert vertices != null;
        assert edges != null;
        Set<String> seenPairs = new HashSet<>();
        for (String v : vertices) {
            assert v != null;
        }
        for (Edge e : edges) {
            assert e != null;
            assert vertices.contains(e.getSource());
            assert vertices.contains(e.getTarget());
            assert e.getWeight() > 0;
            // the pair must be new, otherwise we have a duplicate edge
            boolean isNew = seenPairs.add(e.getSource() + "\u0000" + e.getTarget());
            assert isNew;
        }
    }
    
    @Override public boolean add(String vertex) {
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }
    
    @Override public int set(String source, String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("weight can't be negative");
        }
        int oldWeight = 0;
        
        // look for an already existing edge between these two vertices
        Edge existing = null;
        for (Edge e : edges) {
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                existing = e;
                break;
            }
        }
        if (existing != null) {
            oldWeight = existing.getWeight();
            edges.remove(existing);   // Edge is immutable so we replace it
        }
        
        if (weight > 0) {
            // set() should also create the vertices if they're not there yet
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return oldWeight;
    }
    
    @Override public boolean remove(String vertex) {
        if (!vertices.contains(vertex)) {
            return false;
        }
        vertices.remove(vertex);
        // throw away every edge that touches this vertex
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(vertex) || e.getTarget().equals(vertex)) {
                it.remove();
            }
        }
        checkRep();
        return true;
    }
    
    @Override public Set<String> vertices() {
        // defensive copy wrapped as unmodifiable
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }
    
    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }
    
    @Override public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }
    
    /**
     * @return a readable description of the graph, for example
     *         "Graph with 3 vertices: [A, B, C]
     *          Edges: A -> B (4), B -> C (2)"
     */
    @Override public String toString() {
        List<String> sortedVertices = new ArrayList<>(vertices);
        Collections.sort(sortedVertices);   // sorted so the output is stable
        
        List<String> edgeStrings = new ArrayList<>();
        for (Edge e : edges) {
            edgeStrings.add(e.toString());
        }
        Collections.sort(edgeStrings);
        
        return "Graph with " + vertices.size() + " vertices: " + sortedVertices
                + "\nEdges: " + (edgeStrings.isEmpty() ? "none" : String.join(", ", edgeStrings));
    }
    
}

/**
 * A single weighted directed edge going from one vertex label to another.
 * Immutable.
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
    //   AF(source, target, weight) = a directed edge that starts at the vertex
    //   labelled source, ends at the vertex labelled target and has the given
    //   weight.
    // Representation invariant:
    //   source and target are not null, weight >= 0
    // Safety from rep exposure:
    //   all fields are private and final, and String/int are immutable, so
    //   returning them from the getters is safe.
    
    /**
     * Make a new edge.
     * 
     * @param source label of the vertex the edge starts at, not null
     * @param target label of the vertex the edge ends at, not null
     * @param weight weight of the edge, must not be negative
     * @throws IllegalArgumentException if source or target is null or if
     *         weight is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target can't be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight can't be negative");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }
    
    private void checkRep() {
        assert source != null;
        assert target != null;
        assert weight >= 0;
    }
    
    /** @return label of the source vertex */
    public String getSource() {
        return source;
    }
    
    /** @return label of the target vertex */
    public String getTarget() {
        return target;
    }
    
    /** @return weight of this edge */
    public int getWeight() {
        return weight;
    }
    
    /** @return the edge as "source -> target (weight)" */
    @Override public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
    
}