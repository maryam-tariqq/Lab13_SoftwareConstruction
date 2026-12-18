package graph;

import java.util.*;

/**
 * An implementation of Graph<String> using a list of Vertex objects.
 * Mutable.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = the weighted directed graph whose vertices are the labels of
    //   the Vertex objects, with an edge a->b of weight w iff the Vertex labelled a
    //   has b in its targets map with weight w.
    // Representation invariant:
    //   - vertices non-null, labels are unique
    //   - every target label of every Vertex is the label of some Vertex in the list
    // Safety from rep exposure:
    //   - vertices is private final and never returned
    //   - vertices() returns a new unmodifiable set of Strings
    //   - sources()/targets() return fresh maps; Vertex.getTargets() returns a copy

    public ConcreteVerticesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null;
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert labels.add(v.getLabel()) : "duplicate label";
        }
        for (Vertex v : vertices) {
            for (String t : v.getTargets().keySet()) {
                assert labels.contains(t) : "edge to a missing vertex";
            }
        }
    }

    private Vertex find(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        int previous = 0;
        if (weight > 0) {
            add(source);
            add(target);
            previous = find(source).setTarget(target, weight);
        } else {
            Vertex s = find(source);
            if (s != null) {
                previous = s.removeTarget(target);
            }
        }
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        Vertex v = find(vertex);
        if (v == null) {
            return false;
        }
        vertices.remove(v);
        for (Vertex other : vertices) {
            other.removeTarget(vertex);
        }
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            Integer w = v.getTargets().get(target);
            if (w != null) {
                result.put(v.getLabel(), w);
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Vertex v = find(source);
        return v == null ? new HashMap<>() : v.getTargets();
    }

    /** Format: "Vertices: [a: {b=2}, b: {}]" (vertices in insertion order). */
    @Override
    public String toString() {
        return "Vertices: " + vertices;
    }
}

/**
 * Mutable vertex holding its label and its outgoing edges.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new TreeMap<>();

    // Abstraction function:
    //   AF(label, targets) = a vertex called label with outgoing edges to each key
    //   of targets, with the mapped weight
    // Representation invariant:
    //   label non-null; every weight in targets is > 0; no null keys
    // Safety from rep exposure:
    //   label is an immutable String; targets is private and getTargets() returns a copy

    public Vertex(String label) {
        this.label = label;
        checkRep();
    }

    private void checkRep() {
        assert label != null;
        for (Map.Entry<String, Integer> e : targets.entrySet()) {
            assert e.getKey() != null;
            assert e.getValue() > 0;
        }
    }

    public String getLabel() { return label; }

    /** @return a copy of the outgoing edges (target label -> weight) */
    public Map<String, Integer> getTargets() {
        return new HashMap<>(targets);
    }

    /** Sets edge weight (weight > 0). @return previous weight, or 0 if none */
    public int setTarget(String target, int weight) {
        Integer old = targets.put(target, weight);
        checkRep();
        return old == null ? 0 : old;
    }

    /** Removes the edge to target. @return previous weight, or 0 if none */
    public int removeTarget(String target) {
        Integer old = targets.remove(target);
        checkRep();
        return old == null ? 0 : old;
    }

    /** @return "label: {t1=w1, t2=w2}" */
    @Override
    public String toString() {
        return label + ": " + targets;
    }
}