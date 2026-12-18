package graph;

import java.util.Map;
import java.util.Set;

/**
 * A mutable weighted directed graph with labeled vertices.
 * @param <L> type of vertex labels in this graph, must be immutable
 */
public interface Graph<L> {
    
    /**
     * Create an empty graph.
     * @param <L> type of vertex labels in the graph, must be immutable
     * @return a new empty weighted directed graph
     */
	public static <L> Graph<L> empty() {
        throw new RuntimeException("not implemented");
    }
    public boolean add(L vertex);
    public int set(L source, L target, int weight);
    public boolean remove(L vertex);
    public Set<L> vertices();
    public Map<L, Integer> sources(L target);
    public Map<L, Integer> targets(L source);
}