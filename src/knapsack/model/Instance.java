package knapsack.model;

public class Instance {
    public final String name;
    public final int n;
    public final int capacity;
    public final Item[] items;

    public Instance(String name, int n, int capacity, Item[] items) {
        this.name = name; this.n = n; this.capacity = capacity; this.items = items.clone();
    }

    @Override
    public String toString() {
        return String.format("Instance[name=%s,n=%d,capacity=%d]", name, n, capacity);
    }
}