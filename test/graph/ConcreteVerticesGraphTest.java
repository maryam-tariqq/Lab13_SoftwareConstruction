package graph;

import static org.junit.Assert.*;
import java.util.Collections;
import org.junit.Test;

public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    /*
     * Testing strategy for toString(): empty graph / graph with an edge
     * Testing strategy for Vertex: getLabel / setTarget new and update /
     *   removeTarget existing and missing / getTargets returns a copy / toString
     */

    @Test
    public void testToStringEmpty() {
        assertEquals("Vertices: []", new ConcreteVerticesGraph().toString());
    }

    @Test
    public void testToStringWithEdge() {
        Graph<String> g = new ConcreteVerticesGraph();
        g.add("a");
        g.add("b");
        g.set("a", "b", 2);
        assertEquals("Vertices: [a: {b=2}, b: {}]", g.toString());
    }

    @Test
    public void testVertexLabel() {
        assertEquals("a", new Vertex("a").getLabel());
    }

    @Test
    public void testVertexSetTarget() {
        Vertex v = new Vertex("a");
        assertEquals(0, v.setTarget("b", 3));
        assertEquals(3, v.setTarget("b", 5));
        assertEquals(Collections.singletonMap("b", 5), v.getTargets());
    }

    @Test
    public void testVertexRemoveTarget() {
        Vertex v = new Vertex("a");
        v.setTarget("b", 3);
        assertEquals(3, v.removeTarget("b"));
        assertEquals(0, v.removeTarget("b"));
        assertTrue(v.getTargets().isEmpty());
    }

    @Test
    public void testVertexGetTargetsIsCopy() {
        Vertex v = new Vertex("a");
        v.setTarget("b", 3);
        v.getTargets().clear();
        assertEquals(1, v.getTargets().size());
    }

    @Test
    public void testVertexToString() {
        Vertex v = new Vertex("a");
        v.setTarget("b", 2);
        assertEquals("a: {b=2}", v.toString());
    }
}