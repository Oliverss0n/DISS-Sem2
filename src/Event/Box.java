package Event;

public class Box {
    private int id;
    private Customer owner;

    public Box(int id, Customer owner) {
        this.id = id;
        this.owner = owner;
    }

    public int getId() {
        return id;
    }
    public Customer getOwner() {
        return owner;
    }
}