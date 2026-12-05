package algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Rationing {

    // Holds the rationing result for one community
    public static class AllocationResult {
        public int id;
        public String name;
        public String priorityType;
        public int demand;
        public int allocated;
        public int shortfall;

        public AllocationResult(int id, String name, String priorityType, int demand, int allocated) {
            this.id = id;
            this.name = name;
            this.priorityType = priorityType;
            this.demand = demand;
            this.allocated = allocated;
            this.shortfall = demand - allocated;
        }
    }

    private static int getPriorityRank(String priorityType) {
        if ("hospital".equalsIgnoreCase(priorityType)) return 1;
        if ("school".equalsIgnoreCase(priorityType)) return 2;
        if ("residential".equalsIgnoreCase(priorityType)) return 3;
        return 4;
    }

    public static List<AllocationResult> allocateWater(int availableWater, List<Node> communities) {
        // 1. Sort communities by urgency (hospital -> school -> residential), then largest demand
        List<Node> sorted = new ArrayList<>(communities);
        sorted.sort(
            Comparator.comparingInt((Node c) -> getPriorityRank(c.priorityType))
                      .thenComparing((Node c) -> -c.demand)
        );

        int remainingWater = availableWater;
        List<AllocationResult> plan = new ArrayList<>();

        // 2. Distribute water sequentially until supply runs out
        for (Node community : sorted) {
            int needed = community.demand;
            int waterGiven = Math.min(remainingWater, needed);
            remainingWater -= waterGiven;

            plan.add(new AllocationResult(
                community.id,
                community.name,
                community.priorityType,
                needed,
                waterGiven
            ));
        }

        return plan;
    }
}