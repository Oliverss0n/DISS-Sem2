package Event;

public class Box {
    private int id;
    private int weight;
    private int xrayTime;

    public Box(int id, int weight, int xrayTime) {
        this.id = id;
        this.weight = weight;
        this.xrayTime = xrayTime;
    }

    public int getId() {
        return id;
    }

    public int getWeight() {
        return weight;
    }

    public int getXrayTime() {
        return xrayTime;
    }
}
