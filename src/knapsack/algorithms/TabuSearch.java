package knapsack.algorithms;

import knapsack.model.Individual;
import knapsack.model.Instance;
import knapsack.util.RepairUtils;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TabuSearch {
    private final int maxSteps;
    private final int tabuTenure;
    private final Random rnd;

    public TabuSearch(int maxSteps, int tabuTenure, long seed) {
        this.maxSteps = maxSteps;
        this.tabuTenure = tabuTenure;
        this.rnd = new Random(seed);
    }

    public Individual run(Instance inst, Individual start) {
        Individual cur = start.cloneInd();
        RepairUtils.evaluate(cur, inst);
        RepairUtils.repairIfNeeded(cur, inst);

        Individual best = cur.cloneInd();
        int n = cur.n;

        int[] tabu = new int[n];

        for (int step = 0; step < maxSteps; step++) {

            List<Integer> indices = IntStream.range(0, n).boxed()
                    .collect(Collectors.toList());
            Collections.shuffle(indices, rnd);

            int sampleSize = Math.max(1, n / 5);

            Individual candidate = null;
            int bestDelta = Integer.MIN_VALUE;
            int flipIdx = -1;

            for (int k = 0; k < sampleSize; k++) {
                int i = indices.get(k);

                Individual nb = cur.cloneInd();
                nb.genes.flip(i);

                RepairUtils.evaluate(nb, inst);
                RepairUtils.repairIfNeeded(nb, inst);

                int delta = nb.value - cur.value;

                boolean allowed = (tabu[i] == 0) || (nb.value > best.value);

                if (allowed && delta > bestDelta) {
                    bestDelta = delta;
                    candidate = nb;
                    flipIdx = i;
                }
            }
            if (candidate == null) break;

            cur = candidate;
            tabu[flipIdx] = tabuTenure;

            if (cur.value > best.value)
                best = cur.cloneInd();

            for (int i = 0; i < n; i++)
                if (tabu[i] > 0) tabu[i]--;
        }
        return best;
    }
}


