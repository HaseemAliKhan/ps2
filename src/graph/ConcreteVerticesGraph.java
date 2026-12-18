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
    //   AF(vertices) = the weighted directed graph whose vertex labels are the
    //   labels of the Vertex objects in the list, and which has an edge
    //   a -> b with weight w exactly when the Vertex labelled a has b in its
    //   outgoing map with weight w.
    // Representation invariant:
    //   - the list is not null and has no null elements
    //   - no two Vertex objects in the list share the same label
    //   - every target that appears in some Vertex's outgoing edges is also
    //     the label of a Vertex in the list
    // Safety from rep exposure:
    //   - the list is private and final and never returned directly
    //   - vertices() hands out a new unmodifiable set of Strings (immutable)
    //   - sources() / targets() build new maps, nothing internal is shared
    //   - Vertex objects never leave this class
    
    /** Make an empty graph. */
    public ConcreteVerticesGraph() {
        checkRep();
    }
    
    private void checkRep() {
        assert vertices != null;
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null;
            // add() returns false when the label was already there
            boolean unique = labels.add(v.getLabel());
            assert unique;
        }
        for (Vertex v : vertices) {
            for (String t : v.getOutgoing().keySet()) {
                assert labels.contains(t);
            }
        }
    }
    
    // small helper so I don't repeat the same search loop everywhere,
    // returns null if there is no vertex with that label
    private Vertex find(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }
    
    @Override public boolean add(String vertex) {
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }
    
    @Override public int set(String source, String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("weight can't be negative");
        }
        // make sure both ends exist (add() does nothing if they already do)
        add(source);
        add(target);
        
        Vertex from = find(source);
        int previous;
        if (weight == 0) {
            previous = from.removeTarget(target);
        } else {
            previous = from.setTarget(target, weight);
        }
        checkRep();
        return previous;
    }
    
    @Override public boolean remove(String vertex) {
        Vertex gone = find(vertex);
        if (gone == null) {
            return false;
        }
        vertices.remove(gone);
        // other vertices might still point at the removed one
        for (Vertex v : vertices) {
            v.removeTarget(vertex);
        }
        checkRep();
        return true;
    }
    
    @Override public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }
    
    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            Integer w = v.getOutgoing().get(target);
            if (w != null) {
                result.put(v.getLabel(), w);
            }
        }
        return result;
    }
    
    @Override public Map<String, Integer> targets(String source) {
        Vertex v = find(source);
        if (v == null) {
            return new HashMap<>();
        }
        return v.getOutgoing();   // getOutgoing already returns a copy
    }
    
    /**
     * @return one line per vertex, like "A: B(3) C(5)" , so the whole
     *         graph can be read top to bottom
     */
    @Override public String toString() {
        List<Vertex> sorted = new ArrayList<>(vertices);
        Collections.sort(sorted, (a, b) -> a.getLabel().compareTo(b.getLabel()));
        
        StringBuilder sb = new StringBuilder("Graph with " + vertices.size() + " vertices:");
        for (Vertex v : sorted) {
            sb.append("\n  ").append(v.toString());
        }
        return sb.toString();
    }
    
}

/**
 * A vertex of the graph: it has a label and knows the edges that go OUT of
 * it (target label -> weight).
 * Mutable.
 * This class is internal to the rep of ConcreteVerticesGraph.
 * 
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Vertex {
    
    private final String label;
    private final Map<String, Integer> outgoing = new HashMap<>();
    
    // Abstraction function:
    //   AF(label, outgoing) = a vertex called 'label' that has a directed edge
    //   to every key t of outgoing, with weight outgoing.get(t).
    // Representation invariant:
    //   label is not null, outgoing has no null keys and all its weights
    //   are > 0.
    // Safety from rep exposure:
    //   label is a private final immutable String. outgoing is private and
    //   final and getOutgoing() returns a copy, never the map itself.
    
    /**
     * Make a vertex with no outgoing edges.
     * 
     * @param label name of the vertex, not null
     * @throws IllegalArgumentException if label is null
     */
    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label can't be null");
        }
        this.label = label;
        checkRep();
    }
    
    private void checkRep() {
        assert label != null;
        for (Map.Entry<String, Integer> e : outgoing.entrySet()) {
            assert e.getKey() != null;
            assert e.getValue() > 0;
        }
    }
    
    /** @return the label of this vertex */
    public String getLabel() {
        return label;
    }
    
    /** @return a copy of the outgoing edges (target label -> weight) */
    public Map<String, Integer> getOutgoing() {
        return new HashMap<>(outgoing);
    }
    
    /**
     * Add or update the edge from this vertex to target.
     * 
     * @param target label of the target vertex
     * @param weight new weight, must be > 0
     * @return the old weight, or 0 if there was no edge before
     */
    public int setTarget(String target, int weight) {
        assert weight > 0;
        Integer old = outgoing.put(target, weight);
        checkRep();
        return old == null ? 0 : old;
    }
    
    /**
     * Remove the edge from this vertex to target if there is one.
     * 
     * @param target label of the target vertex
     * @return the weight of the removed edge, or 0 if there was none
     */
    public int removeTarget(String target) {
        Integer old = outgoing.remove(target);
        checkRep();
        return old == null ? 0 : old;
    }
    
    /** @return text like "A: B(3) C(5)" , or "A: (no outgoing edges)" */
    @Override public String toString() {
        if (outgoing.isEmpty()) {
            return label + ": (no outgoing edges)";
        }
        List<String> targets = new ArrayList<>(outgoing.keySet());
        Collections.sort(targets);
        StringBuilder sb = new StringBuilder(label + ":");
        for (String t : targets) {
            sb.append(" ").append(t).append("(").append(outgoing.get(t)).append(")");
        }
        return sb.toString();
    }
    
}