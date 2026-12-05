package algorithms;

public class Pipe {
    public int id;
    public int fromNode;
    public int toNode;
    public int capacity;
    public String status;  // "ok" or "burst"

    public Pipe(int id, int fromNode, int toNode, int capacity, String status) {
        this.id = id;
        this.fromNode = fromNode;
        this.toNode = toNode;
        this.capacity = capacity;
        this.status = status;
    }
}