package knapsack.algorithms;

import knapsack.model.*;
import knapsack.util.RepairUtils;
import java.util.Random;

public class SimulatedAnnealing {
    public final double T0;
    public final double alpha;
    public final int maxSteps;
    private final Random rnd;


    public SimulatedAnnealing(double T0, double alpha, int maxSteps, long seed) {
        this.T0 = T0;
        this.alpha = alpha;
        this.maxSteps = maxSteps;
        this.rnd = new Random(seed);
    }

    public Individual run(Instance inst, Individual start) {
        Individual cur = start.cloneInd();
        RepairUtils.evaluate(cur, inst);
        RepairUtils.repairIfNeeded(cur, inst);

        Individual best = cur.cloneInd();
        double T = T0;

        for (int step = 0; step < maxSteps; step++) {
            Individual nb = cur.cloneInd();

            int flip = rnd.nextInt(cur.n);
            nb.genes.flip(flip);

            RepairUtils.evaluate(nb, inst);
            if (nb.weight > inst.capacity) RepairUtils.repairIfNeeded(nb, inst);

            int delta = nb.value - cur.value;
            if (delta >= 0 || rnd.nextDouble() < Math.exp(delta / Math.max(1e-12, T))) {
                cur = nb;
                if (cur.value > best.value) best = cur.cloneInd();
            }
            T *= alpha;
            if (T < 1e-12) break;
        }
        return best;
    }
}
