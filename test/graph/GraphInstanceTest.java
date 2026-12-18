package graph;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import org.junit.Test;

public abstract class GraphInstanceTest {

    /*
     * Testing strategy
     *
     * add:      new vertex / duplicate vertex / several vertices
     * set:      new edge / update existing edge / weight 0 on existing edge /
     *           weight 0 on missing edge / missing vertices get added
     * remove:   existing vertex / missing vertex / vertex with in- and out-edges
     * vertices: empty graph / after adds
     * sources:  none / one / many
     * targets:  none / one / many
     * direction: edge a->b must not create b->a
     */

    protected abstract Graph<String> emptyInstance();

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    // ---------- add ----------
    @Test
    public void testAddNewVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertEquals(Collections.singleton("A"), g.vertices());
    }

    @Test
    public void testAddDuplicateVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse(g.add("A"));
        assertEquals(1, g.vertices().size());
    }

    @Test
    public void testAddMultipleVertices() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        g.add("C");
        assertEquals(new HashSet<>(Arrays.asList("A", "B", "C")), g.vertices());
    }

    // ---------- set ----------
    @Test
    public void testSetNewEdgeReturnsZero() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals(0, g.set("A", "B", 5));
        assertEquals(Collections.singletonMap("B", 5), g.targets("A"));
    }

    @Test
    public void testSetAddsMissingVertices() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        assertEquals(new HashSet<>(Arrays.asList("A", "B")), g.vertices());
    }

    @Test
    public void testSetUpdatesWeightReturnsPrevious() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        assertEquals(3, g.set("A", "B", 7));
        assertEquals(Collections.singletonMap("B", 7), g.targets("A"));
    }

    @Test
    public void testSetZeroRemovesEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        assertEquals(3, g.set("A", "B", 0));
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
        assertTrue(g.vertices().contains("A"));
        assertTrue(g.vertices().contains("B"));
    }

    @Test
    public void testSetZeroOnMissingEdge() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals(0, g.set("A", "B", 0));
        assertTrue(g.targets("A").isEmpty());
    }

    @Test
    public void testEdgesAreDirected() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 2);
        assertTrue(g.targets("B").isEmpty());
        assertTrue(g.sources("A").isEmpty());
    }

    // ---------- remove ----------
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
        assertFalse(g.remove("Z"));
        assertEquals(1, g.vertices().size());
    }

    @Test
    public void testRemoveDeletesIncidentEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "C", 2);
        g.set("C", "B", 3);
        assertTrue(g.remove("B"));
        assertEquals(new HashSet<>(Arrays.asList("A", "C")), g.vertices());
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("C").isEmpty());
        assertTrue(g.targets("C").isEmpty());
    }

    // ---------- sources / targets ----------
    @Test
    public void testSourcesAndTargetsEmpty() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.sources("A").isEmpty());
        assertTrue(g.targets("A").isEmpty());
    }

    @Test
    public void testSourcesMany() {
        Graph<String> g = emptyInstance();
        g.set("A", "C", 1);
        g.set("B", "C", 2);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("A", 1);
        expected.put("B", 2);
        assertEquals(expected, g.sources("C"));
    }

    @Test
    public void testTargetsMany() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        g.set("A", "C", 6);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("B", 4);
        expected.put("C", 6);
        assertEquals(expected, g.targets("A"));
    }
}