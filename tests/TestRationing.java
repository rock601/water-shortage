package tests;

import algorithms.Node;
import algorithms.Rationing;
import algorithms.Rationing.AllocationResult;
import java.util.Arrays;
import java.util.List;

public class TestRationing {
    public static void main(String[] args) {
        List<Node> communities = Arrays.asList(
            new Node(5, "Dome Houses", "community", 0, 60, "residential"),
            new Node(4, "Achimota Clinic", "community", 0, 60, "hospital"),
            new Node(6, "Achimota Basic School", "community", 0, 40, "school")
        );

        int availableWater = 110; // Total demand is 160L, only 110L available

        System.out.println("=== FAIR RATIONING TEST (110L Available) ===");
        List<AllocationResult> plan = Rationing.allocateWater(availableWater, communities);

        for (AllocationResult item : plan) {
            System.out.println(
                item.name + " (" + item.priorityType + "): " +
                "Needed " + item.demand + "L | Got " + item.allocated + "L | Shortfall: " + item.shortfall + "L"
            );
        }
    }
}