package graph;

import java.util.*;

/**
 * An implementation of Graph<String> using a set of vertices and a list of edges.
 * Mutable.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = the weighted directed graph whose vertex set is
    //   `vertices` and which has an edge source->target with weight w for each
    //   Edge(source, target, w) in `edges`.
    // Representation invariant:
    //   - vertices and edges are non-null, no null vertex
    //   - every edge's source and target are in vertices
    //   - every edge weight is > 0
    //   - no two edges share the same (source, target) pair
    // Safety from rep exposure:
    //   - all fields are private and final
    //   - Edge is immutable; Strings are immutable
    //   - vertices() returns an unmodifiable copy; sources()/targets() return fresh maps

    public ConcreteEdgesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null;
        assert edges != null;
        Set<String> pairs = new HashSet<>();
        for (Edge e : edges) {
            assert vertices.contains(e.getSource());
            assert vertices.contains(e.getTarget());
            assert e.getWeight() > 0;
            assert pairs.add(e.getSource() + "\u0000" + e.getTarget()) : "duplicate edge";
        }
    }

    @Override
    public boolean add(String vertex) {
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        int previous = 0;
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                previous = e.getWeight();
                it.remove();
                break;
            }
        }
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        if (!vertices.remove(vertex)) {
            return false;
        }
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }

    /** Format: "Vertices: [a, b], Edges: [a -> b (2)]" (vertices sorted alphabetically). */
    @Override
    public String toString() {
        return "Vertices: " + new TreeSet<>(vertices) + ", Edges: " + edges;
    }
}

/**
 * Immutable weighted directed edge.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = a directed edge from source to target with that weight
    // Representation invariant:
    //   source and target non-null, weight >= 0
    // Safety from rep exposure:
    //   all fields private final and of immutable types (String, int)

    /**
     * @throws IllegalArgumentException if source or target is null, or weight is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("invalid edge");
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

    public String getSource() { return source; }

    public String getTarget() { return target; }

    public int getWeight() { return weight; }

    /** @return "source -> target (weight)" */
    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}