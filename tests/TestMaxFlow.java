package tests;

import algorithms.MaxFlow;
import algorithms.MaxFlow.BottleneckInfo;
import algorithms.MaxFlow.FlowReport;
import algorithms.MaxFlow.ShortfallInfo;
import algorithms.Node;
import algorithms.Pipe;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TestMaxFlow {
    public static void main(String[] args) {
        // 1. Normal 5-node Achimota network test
        List<Node> nodes = new ArrayList<>(Arrays.asList(
            new Node(1, "Achimota Reservoir", "source", 100, 0, ""),
            new Node(2, "Junction A", "junction", 0, 0, ""),
            new Node(3, "Junction B", "junction", 0, 0, ""),
            new Node(4, "Achimota Clinic", "community", 0, 60, "hospital"),
            new Node(5, "Dome Houses", "community", 0, 60, "residential")
        ));

        List<Pipe> pipes = Arrays.asList(
            new Pipe(1, 1, 2, 80, "ok"), // Bottleneck pipe (80L max vs 100L supply)
            new Pipe(2, 2, 4, 70, "ok"),
            new Pipe(3, 2, 3, 50, "ok"),
            new Pipe(4, 3, 5, 60, "ok")
        );

        System.out.println("=== TEST 1: NORMAL 5-NODE NETWORK ===");
        FlowReport report = MaxFlow.analyzeWaterFlow(nodes, pipes);
        System.out.println("Total Water Delivered: " + report.totalWaterDelivered + "L");

        for (ShortfallInfo s : report.shortfalls) {
            System.out.println("Shortfall -> " + s.name + ": Needed " + s.demand + "L | Received " + s.received + "L | Shortfall: " + s.shortfall + "L");
        }
        for (BottleneckInfo b : report.bottlenecks) {
            System.out.println("Bottleneck -> Pipe #" + b.pipeId + " (" + b.from + " -> " + b.to + ") max capacity: " + b.capacity + "L");
        }

        // 2. Edge case test: Pipe #3 bursts + disconnected community added
        System.out.println("\n=== TEST 2: BURST PIPE & DISCONNECTED NODE EDGE CASES ===");
        pipes.get(2).status = "burst"; // Mark Pipe #3 (Junction A -> Junction B) as burst
        nodes.add(new Node(6, "Isolated Area", "community", 0, 40, "residential"));

        FlowReport edgeReport = MaxFlow.analyzeWaterFlow(nodes, pipes);
        System.out.println("Total Water Delivered After Burst: " + edgeReport.totalWaterDelivered + "L");
        for (ShortfallInfo s : edgeReport.shortfalls) {
            System.out.println("Shortfall -> " + s.name + ": Needed " + s.demand + "L | Received " + s.received + "L | Shortfall: " + s.shortfall + "L");
        }
    }
}
