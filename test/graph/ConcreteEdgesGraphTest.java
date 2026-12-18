package graph;

import static org.junit.Assert.*;
import org.junit.Test;

public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    /*
     * Testing strategy for ConcreteEdgesGraph.toString()
     *   empty graph / graph with one edge
     * Testing strategy for Edge
     *   getters / toString / null source / null target / negative weight
     */

    @Test
    public void testToStringEmpty() {
        assertEquals("Vertices: [], Edges: []", new ConcreteEdgesGraph().toString());
    }

    @Test
    public void testToStringWithEdge() {
        Graph<String> g = new ConcreteEdgesGraph();
        g.set("a", "b", 2);
        assertEquals("Vertices: [a, b], Edges: [a -> b (2)]", g.toString());
    }

    @Test
    public void testEdgeGetters() {
        Edge e = new Edge("a", "b", 4);
        assertEquals("a", e.getSource());
        assertEquals("b", e.getTarget());
        assertEquals(4, e.getWeight());
    }

    @Test
    public void testEdgeToString() {
        assertEquals("a -> b (4)", new Edge("a", "b", 4).toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "b", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("a", null, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("a", "b", -1);
    }
}