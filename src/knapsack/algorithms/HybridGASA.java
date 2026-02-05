package knapsack.algorithms;

import knapsack.model.*;
import knapsack.util.RepairUtils;
import java.util.*;

public class HybridGASA {
    private final int popSize;
    private final int generations;
    private final double crossoverProb;
    private final double mutationProb;
    private final double elitismFraction;
    private final double saT0;
    private final double saAlpha;
    private final int saMaxSteps;
    private final Random rnd;

    public HybridGASA(int popSize, int generations, double crossoverProb, double mutationProb,
                      double elitismFraction, double saT0, double saAlpha, int saMaxSteps, long seed) {
        this.popSize = popSize;
        this.generations = generations;
        this.crossoverProb = crossoverProb;
        this.mutationProb = mutationProb;
        this.elitismFraction = elitismFraction;
        this.saT0 = saT0;
        this.saAlpha = saAlpha;
        this.saMaxSteps = saMaxSteps;
        this.rnd = new Random(seed);
    }

    public Individual run(Instance inst) {
        List<Individual> pop = initPopulation(inst);
        int eliteCount = Math.max(1, (int) Math.round(popSize * elitismFraction));
        Individual best = pop.stream().max(Comparator.comparingInt(x -> x.value)).get().cloneInd();

        for (int gen = 0; gen < generations; gen++) {
            pop.sort((i1, i2) -> Integer.compare(i2.value, i1.value));

            List<Individual> next = new ArrayList<>();

            for (int e = 0; e < eliteCount; e++) {
                Individual elite = pop.get(e).cloneInd();
                Individual improved = simulatedAnnealing(inst, elite);
                next.add(improved);
            }

            List<Individual> nonElitePop = pop.subList(eliteCount, pop.size());
            double[] cumulProbNonElite = computeRankProbabilities(nonElitePop);

            while (next.size() < popSize) {
                Individual p1 = rankSelect(nonElitePop, cumulProbNonElite);
                Individual p2 = rankSelect(nonElitePop, cumulProbNonElite);
                Individual c1 = p1.cloneInd();
                Individual c2 = p2.cloneInd();

                if (rnd.nextDouble() < crossoverProb) {
                    Individual[] off = crossover(p1, p2);
                    c1 = off[0];
                    c2 = off[1];
                }

                mutate(c1);
                mutate(c2);

                evaluate(c1, inst);
                evaluate(c2, inst);
                repairIfNeeded(c1, inst);
                repairIfNeeded(c2, inst);

                next.add(c1);
                if (next.size() < popSize) next.add(c2);
            }

            pop = next;

            Individual genBest = pop.stream().max(Comparator.comparingInt(x -> x.value)).get();
            if (genBest.value > best.value) best = genBest.cloneInd();
        }

        return best;
    }

    private List<Individual> initPopulation(Instance inst) {
        List<Individual> pop = new ArrayList<>();
        for (int i = 0; i < popSize; i++) {
            Individual ind = new Individual(inst.n);
            for (int j = 0; j < inst.n; j++)
                if (rnd.nextBoolean()) ind.genes.set(j);
            evaluate(ind, inst);
            repairIfNeeded(ind, inst);
            pop.add(ind);
        }
        return pop;
    }

    private void evaluate(Individual ind, Instance inst) { RepairUtils.evaluate(ind, inst); }
    private void repairIfNeeded(Individual ind, Instance inst) { RepairUtils.repairIfNeeded(ind, inst); }

    private void mutate(Individual ind) {
        for (int i = 0; i < ind.n; i++)
            if (rnd.nextDouble() < mutationProb) ind.genes.flip(i);
    }

    Individual[] crossover(Individual a, Individual b) {
        int n = a.n;
        if (n <= 1) return new Individual[]{a.cloneInd(), b.cloneInd()};

        int p = 1 + rnd.nextInt(n - 1);

        Individual c1 = a.cloneInd();
        Individual c2 = b.cloneInd();

        for (int i = p; i < n; i++) {
            boolean temp = c1.genes.get(i);
            c1.genes.set(i, c2.genes.get(i));
            c2.genes.set(i, temp);
        }

        return new Individual[]{c1, c2};
    }

    private double[] computeRankProbabilities(List<Individual> pop) {
        int N = pop.size();
        double[] cumul = new double[N];
        double sum = N * (N + 1) / 2.0;
        double acc = 0;
        for (int i = 0; i < N; i++) {
            double rankWeight = N - i;
            acc += rankWeight / sum;
            cumul[i] = acc;
        }
        return cumul;
    }

    private Individual rankSelect(List<Individual> pop, double[] cumulProb) {
        double r = rnd.nextDouble();
        int lo = 0, hi = pop.size() - 1;
        while (lo < hi) {
            int mid = (lo + hi) / 2;
            if (r <= cumulProb[mid]) hi = mid;
            else lo = mid + 1;
        }
        return pop.get(lo).cloneInd();
    }

    private Individual simulatedAnnealing(Instance inst, Individual start) {
        Individual cur = start.cloneInd();
        evaluate(cur, inst);
        repairIfNeeded(cur, inst);

        Individual best = cur.cloneInd();
        double T = saT0;

        for (int step = 0; step < saMaxSteps; step++) {
            Individual nb = cur.cloneInd();

            int flip = rnd.nextInt(cur.n);
            nb.genes.flip(flip);

            evaluate(nb, inst);
            if (nb.weight > inst.capacity) repairIfNeeded(nb, inst);

            int delta = nb.value - cur.value;
            if (delta >= 0 || rnd.nextDouble() < Math.exp(delta / Math.max(1e-12, T))) {
                cur = nb;
                if (cur.value > best.value) best = cur.cloneInd();
            }
            T *= saAlpha;
            if (T < 1e-12) break;
        }

        return best;
    }
}


