import java.util.*;

final class Reachability {
    /** Breadth-first layers in discovery order, excluding the origin. */
    static Map<Station, Integer> within(MetroGraph graph, Station origin, int limit) {
        Map<Station, Integer> hops = new LinkedHashMap<>();
        Queue<Station> queue = new ArrayDeque<>();
        hops.put(origin, 0);
        queue.add(origin);
        while (!queue.isEmpty()) {
            Station at = queue.remove();
            int depth = hops.get(at);
            if (depth >= limit) break;
            for (Connection edge : graph.getConnections(at)) {
                if (edge.isOperational() && hops.putIfAbsent(edge.getTo(), depth + 1) == null) {
                    queue.add(edge.getTo());
                }
            }
        }
        hops.remove(origin);
        return hops;
    }
}
