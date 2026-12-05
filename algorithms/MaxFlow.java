package algorithms;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class MaxFlow {

    // Holds shortfall details for a single community
    public static class ShortfallInfo {
        public int id;
        public String name;
        public int demand;
        public int received;
        public int shortfall;

        public ShortfallInfo(int id, String name, int demand, int received, int shortfall) {
            this.id = id;
            this.name = name;
            this.demand = demand;
            this.received = received;
            this.shortfall = shortfall;
        }
    }

    // Holds details for a pipe operating at 100% capacity
    public static class BottleneckInfo {
        public int pipeId;
        public String from;
        public String to;
        public int capacity;

        public BottleneckInfo(int pipeId, String from, String to, int capacity) {
            this.pipeId = pipeId;
            this.from = from;
            this.to = to;
            this.capacity = capacity;
        }
    }

    // Combined report returned by analyzeWaterFlow()
    public static class FlowReport {
        public int totalWaterDelivered;
        public List<ShortfallInfo> shortfalls;
        public List<BottleneckInfo> bottlenecks;

        public FlowReport(int totalWaterDelivered, List<ShortfallInfo> shortfalls, List<BottleneckInfo> bottlenecks) {
            this.totalWaterDelivered = totalWaterDelivered;
            this.shortfalls = shortfalls;
            this.bottlenecks = bottlenecks;
        }
    }

    // Breadth-First Search to find any augmenting path with remaining pipe capacity
    private static boolean bfs(Map<String, Map<String, Integer>> residual, Map<String, String> parent, String source, String sink) {
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new ArrayDeque<>();

        visited.add(source);
        queue.add(source);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            Map<String, Integer> neighbors = residual.get(current);
            if (neighbors == null) continue;

            for (Map.Entry<String, Integer> entry : neighbors.entrySet()) {
                String neighbor = entry.getKey();
                int remainingCapacity = entry.getValue();

                if (!visited.contains(neighbor) && remainingCapacity > 0) {
                    visited.add(neighbor);
                    parent.put(neighbor, current);
                    if (neighbor.equals(sink)) {
                        return true;
                    }
                    queue.add(neighbor);
                }
            }
        }
        return false;
    }

    public static FlowReport analyzeWaterFlow(List<Node> nodes, List<Pipe> pipes) {
        String SUPER_SOURCE = "SUPER_SOURCE";
        String SUPER_SINK = "SUPER_SINK";

        // 1. Initialize residual capacity graph
        Map<String, Map<String, Integer>> residual = new HashMap<>();
        Map<Integer, Node> nodeLookup = new HashMap<>();

        residual.put(SUPER_SOURCE, new HashMap<>());
        residual.put(SUPER_SINK, new HashMap<>());

        for (Node n : nodes) {
            residual.put(String.valueOf(n.id), new HashMap<>());
            nodeLookup.put(n.id, n);
        }

        // 2. Add pipes (burst pipes get 0 capacity)
        for (Pipe p : pipes) {
            int cap = "burst".equalsIgnoreCase(p.status) ? 0 : p.capacity;
            String u = String.valueOf(p.fromNode);
            String v = String.valueOf(p.toNode);

            residual.get(u).put(v, residual.get(u).getOrDefault(v, 0) + cap);
            residual.get(v).putIfAbsent(u, 0);
        }

        // 3. Connect Super Source to sources, and communities to Super Sink
        for (Node n : nodes) {
            String nodeKey = String.valueOf(n.id);
            if ("source".equalsIgnoreCase(n.type)) {
                int supply = n.supply > 0 ? n.supply : 999999;
                residual.get(SUPER_SOURCE).put(nodeKey, supply);
                residual.get(nodeKey).put(SUPER_SOURCE, 0);
            } else if ("community".equalsIgnoreCase(n.type)) {
                residual.get(nodeKey).put(SUPER_SINK, n.demand);
                residual.get(SUPER_SINK).put(nodeKey, 0);
            }
        }

        // 4. Push water along augmenting paths using Edmonds-Karp
        Map<String, String> parent = new HashMap<>();
        int totalWaterDelivered = 0;

        while (bfs(residual, parent, SUPER_SOURCE, SUPER_SINK)) {
            int pathFlow = Integer.MAX_VALUE;
            String step = SUPER_SINK;
            while (!step.equals(SUPER_SOURCE)) {
                String prev = parent.get(step);
                pathFlow = Math.min(pathFlow, residual.get(prev).get(step));
                step = prev;
            }

            step = SUPER_SINK;
            while (!step.equals(SUPER_SOURCE)) {
                String prev = parent.get(step);
                residual.get(prev).put(step, residual.get(prev).get(step) - pathFlow);
                residual.get(step).put(prev, residual.get(step).get(prev) + pathFlow);
                step = prev;
            }

            totalWaterDelivered += pathFlow;
            parent.clear();
        }

        // 5. Identify community shortfalls
        List<ShortfallInfo> shortfalls = new ArrayList<>();
        for (Node n : nodes) {
            if ("community".equalsIgnoreCase(n.type)) {
                int unmetDemand = residual.get(String.valueOf(n.id)).get(SUPER_SINK);
                int received = n.demand - unmetDemand;
                if (unmetDemand > 0) {
                    shortfalls.add(new ShortfallInfo(n.id, n.name, n.demand, received, unmetDemand));
                }
            }
        }

        // 6. Identify bottleneck pipes (working pipes at 100% capacity)
        List<BottleneckInfo> bottlenecks = new ArrayList<>();
        for (Pipe p : pipes) {
            if ("ok".equalsIgnoreCase(p.status) && p.capacity > 0) {
                String u = String.valueOf(p.fromNode);
                String v = String.valueOf(p.toNode);
                if (residual.get(u).get(v) == 0) {
                    String fromName = nodeLookup.get(p.fromNode).name;
                    String toName = nodeLookup.get(p.toNode).name;
                    bottlenecks.add(new BottleneckInfo(p.id, fromName, toName, p.capacity));
                }
            }
        }

        return new FlowReport(totalWaterDelivered, shortfalls, bottlenecks);
    }
}
