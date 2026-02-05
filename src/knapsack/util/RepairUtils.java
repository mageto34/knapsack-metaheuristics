package knapsack.util;

import knapsack.model.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RepairUtils {
    public static void evaluate(Individual ind, Instance inst) {
        int v = 0;
        int w = 0;
        for (int i = 0; i < inst.n; i++) {
            if (ind.genes.get(i)) {
                v += inst.items[i].value;
                w += inst.items[i].weight;
            }
        }
        ind.value = v; ind.weight = w;
    }

    public static void repairIfNeeded(Individual ind, Instance inst) {
        if (ind.weight <= inst.capacity) return;
        List<Integer> chosen = new ArrayList<>();
        for (int i = 0; i < inst.n; i++) if (ind.genes.get(i)) chosen.add(i);
        chosen.sort(Comparator.comparingDouble(i -> (double) inst.items[i].value / inst.items[i].weight));
        for (int idx : chosen) {
            if (ind.weight <= inst.capacity) break;
            ind.genes.clear(idx);
            ind.weight -= inst.items[idx].weight;
            ind.value -= inst.items[idx].value;
        }
        if (ind.weight < 0) ind.weight = 0;
    }
}