package knapsack.algorithms;

import knapsack.model.Individual;
import knapsack.model.Instance;
import knapsack.util.RepairUtils;

import java.util.Arrays;

public class Greedy {
    public static Individual run(Instance inst) {
        Individual ind = new Individual(inst.n);
        RepairUtils.evaluate(ind, inst);

        Integer[] indices = new Integer[inst.n];
        for (int i = 0; i < inst.n; i++) indices[i] = i;

        Arrays.sort(indices, (i1, i2) -> {
            double r1 = (double) inst.items[i1].value / inst.items[i1].weight;
            double r2 = (double) inst.items[i2].value / inst.items[i2].weight;
            return Double.compare(r2, r1);
        });

        int w = 0, v = 0;
        for (int idx : indices) {
            if (w + inst.items[idx].weight <= inst.capacity) {
                ind.genes.set(idx);
                w += inst.items[idx].weight;
                v += inst.items[idx].value;
            }
        }
        ind.weight = w;
        ind.value = v;
        return ind;
    }
}
