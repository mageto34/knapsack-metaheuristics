package knapsack.algorithms;

import knapsack.model.*;
import knapsack.util.RepairUtils;
import java.util.*;

public class GeneticAlgorithm {
    public final int popSize;
    public final int generations;
    public final double crossoverProb;
    public final double mutationProb;
    public final double elitismFraction;
    final Random rnd;


    public GeneticAlgorithm(int popSize, int generations, double crossoverProb, double mutationProb, double elitismFraction, long seed) {
        this.popSize = popSize;
        this.generations = generations;
        this.crossoverProb = crossoverProb;
        this.mutationProb = mutationProb;
        this.elitismFraction = elitismFraction;
        this.rnd = new Random(seed);
    }

    public List<Individual> initPopulation(Instance inst) {
        List<Individual> pop = new ArrayList<>();
        for (int i = 0; i < popSize; i++) {
            Individual ind = new Individual(inst.n);
            for (int j = 0; j < inst.n; j++)
                if (rnd.nextBoolean()) ind.genes.set(j);
            RepairUtils.evaluate(ind, inst);
            RepairUtils.repairIfNeeded(ind, inst);
            pop.add(ind);
        }
        return pop;
    }

    public void evaluate(Individual ind, Instance inst) { RepairUtils.evaluate(ind, inst); }


    public void repairIfNeeded(Individual ind, Instance inst) { RepairUtils.repairIfNeeded(ind, inst); }

    public Individual run(Instance inst) {
        List<Individual> pop = initPopulation(inst);
        int eliteCount = Math.max(1, (int) Math.round(popSize * elitismFraction));
        Individual best = pop.stream().max(Comparator.comparingInt(x -> x.value)).get().cloneInd();

        for (int gen = 0; gen < generations; gen++) {
            pop.sort((i1, i2) -> Integer.compare(i2.value, i1.value));

            List<Individual> next = new ArrayList<>();

            for (int e = 0; e < eliteCount; e++) next.add(pop.get(e).cloneInd());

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
        }

        pop.sort((i1, i2) -> Integer.compare(i2.value, i1.value));
        if (pop.get(0).value > best.value) best = pop.get(0).cloneInd();
        return best;
    }

    double[] computeRankProbabilities(List<Individual> pop) {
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

    Individual rankSelect(List<Individual> pop, double[] cumulProb) {
        double r = rnd.nextDouble();
        int lo = 0, hi = pop.size() - 1;

        while (lo < hi) {
            int mid = (lo + hi) / 2;
            if (r <= cumulProb[mid]) hi = mid;
            else lo = mid + 1;
        }
        return pop.get(lo).cloneInd();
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

    void mutate(Individual ind) {
        for (int i = 0; i < ind.n; i++) if (rnd.nextDouble() < mutationProb) ind.genes.flip(i);
    }
}
