package algorithms;

public class Node {
    public int id;
    public String name;
    public String type;          // "source", "junction", or "community"
    public int supply;           // Used if type is "source"
    public int demand;           // Used if type is "community"
    public String priorityType;  // "hospital", "school", or "residential"

    public Node(int id, String name, String type, int supply, int demand, String priorityType) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.supply = supply;
        this.demand = demand;
        this.priorityType = priorityType;
    }
}