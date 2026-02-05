package knapsack;

import knapsack.model.*;
import knapsack.util.*;
import knapsack.algorithms.*;
import knapsack.evaluation.Evaluator;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.out.println("Usage: java -cp classes knapsack.Main <instances_dir> <results.csv>");
            return;
        }

        Path dir = Paths.get(args[0]);
        Path out = Paths.get(args[1]);


        int gaPop = 50; int gaGens = 250; double gaCrossover = 0.9; double gaMutation = 0.1; double elitism = 0.05; long baseSeed = 12345L;
        double saT0 = 2500.0; double saAlpha = 0.995; int saSteps = 1000; int tabuSteps = 1000; int tabuTenure = 7; int repeats = 5;



        List<Evaluator.Result> all = new ArrayList<>();

        try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir, path -> Files.isRegularFile(path))) {
            for (Path p : ds) {
                System.out.println("Processing " + p.getFileName());
                Instance inst;
                try {
                    inst = InstanceLoader.load(p);
                }
                catch (Exception ex) {
                    System.err.println("Can't load " + p + ": " + ex.getMessage());
                    continue;
                }

// Greedy
                Individual greedy = Greedy.run(inst);
                all.add(Evaluator.summarize(inst.name, "Greedy", List.of((double) greedy.value), List.of(0L)));

// GA
                List<Double> gvals = new ArrayList<>(); List<Long> gtimes = new ArrayList<>();
                for (int r = 0; r < repeats; r++) {
                    GeneticAlgorithm ga = new GeneticAlgorithm(gaPop, gaGens, gaCrossover, gaMutation, elitism, baseSeed + r);
                    long t0 = System.currentTimeMillis();
                    Individual best = ga.run(inst);
                    long t1 = System.currentTimeMillis();
                    gvals.add((double) best.value); gtimes.add(t1 - t0);
                }
                all.add(Evaluator.summarize(inst.name, "GA", gvals, gtimes));

// SA
                List<Double> svals = new ArrayList<>(); List<Long> stimes = new ArrayList<>();
                for (int r = 0; r < repeats; r++) {
                    Individual start = new Individual(inst.n);
                    Random rnd = new Random(baseSeed + r);
                    for (int i = 0; i < inst.n; i++) if (rnd.nextBoolean()) start.genes.set(i);
                    SimulatedAnnealing sa = new SimulatedAnnealing(saT0, saAlpha, saSteps, baseSeed + r);
                    long t0 = System.currentTimeMillis();
                    Individual best = sa.run(inst, start);
                    long t1 = System.currentTimeMillis();
                    svals.add((double) best.value); stimes.add(t1 - t0);
                }
                all.add(Evaluator.summarize(inst.name, "SA", svals, stimes));

// Tabu Search
                List<Double> tvals = new ArrayList<>();
                List<Long> ttimes = new ArrayList<>();
                for (int r = 0; r < repeats; r++) {
                    Individual start = new Individual(inst.n);
                    Random rnd = new Random(baseSeed + r);
                    for (int i = 0; i < inst.n; i++) if (rnd.nextBoolean()) start.genes.set(i);

                    TabuSearch ts = new TabuSearch(tabuSteps, tabuTenure, baseSeed + r);
                    long t0 = System.currentTimeMillis();
                    Individual best = ts.run(inst, start);
                    long t1 = System.currentTimeMillis();
                    tvals.add((double) best.value);
                    ttimes.add(t1 - t0);
                }
                all.add(Evaluator.summarize(inst.name, "TabuSearch", tvals, ttimes));

// Hybrid
                List<Double> hvals = new ArrayList<>(); List<Long> htimes = new ArrayList<>();
                for (int r = 0; r < repeats; r++) {
                    HybridGASA hybrid = new HybridGASA(gaPop, gaGens, gaCrossover, gaMutation, elitism, saT0, 0.95, 200, baseSeed + r);
                    long t0 = System.currentTimeMillis();
                    Individual best = hybrid.run(inst);
                    long t1 = System.currentTimeMillis();
                    hvals.add((double) best.value); htimes.add(t1 - t0);
                }
                all.add(Evaluator.summarize(inst.name, "Hybrid_GA+SA", hvals, htimes));
            }
        }

        Locale csvLocale = Locale.forLanguageTag("cs-CZ");

        try (BufferedWriter w = Files.newBufferedWriter(out)) {
            w.write("instance;algorithm;best;avg;stddev;avgTimeMs\n");

            for (Evaluator.Result r : all) {
                w.write(String.format(csvLocale,
                        "%s;%s;%.2f;%.2f;%.2f;%.2f%n",
                        r.instName,
                        r.algo,
                        r.best,
                        r.avg,
                        r.std,
                        r.avgTimeMs));
            }
        }
//        try (BufferedWriter w = Files.newBufferedWriter(out)) {
//            w.write("instance,algorithm,best,avg,stddev,avgTimeMs\n");
//            for (Evaluator.Result r : all) {
//                w.write(String.format(Locale.US, "%s,%s,%.2f,%.2f,%.2f,%.2f\n", r.instName, r.algo, r.best, r.avg, r.std, r.avgTimeMs));
//            }
//        }
        System.out.println("Done. Results -> " + out.toAbsolutePath());
    }
}
