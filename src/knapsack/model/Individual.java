package knapsack.model;

import java.util.BitSet;

public class Individual implements Cloneable {
    public final int n;
    public final BitSet genes;
    public int value;
    public int weight;

    public Individual(int n) {
        this.n = n;
        this.genes = new BitSet(n);
        this.value = -1; this.weight = -1;
    }

    public Individual(BitSet genes, int n) {
        this.n = n; this.genes = (BitSet) genes.clone();
        this.value = -1;
        this.weight = -1;
    }

    public Individual cloneInd() {
        Individual c = new Individual((BitSet) genes.clone(), n);
        c.value = this.value; c.weight = this.weight; return c;
    }

    @Override
    public String toString() {
        return String.format("Ind(v=%d,w=%d)", value, weight);
    }
}
