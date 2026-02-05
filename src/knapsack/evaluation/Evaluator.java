package knapsack.evaluation;

import java.util.*;

public class Evaluator {
    public static class Result {
        public final String instName;
        public final String algo;
        public final double best;
        public final double avg;
        public final double std;
        public final double avgTimeMs;
        public Result(String instName, String algo, double best, double avg, double std, double avgTimeMs) {
            this.instName = instName;
            this.algo = algo;
            this.best = best;
            this.avg = avg;
            this.std = std;
            this.avgTimeMs = avgTimeMs;
        }
    }


    public static Result summarize(String instName, String algo, List<Double> values, List<Long> times) {
        double best = values.stream().mapToDouble(d -> d).max().orElse(0);
        double avg = values.stream().mapToDouble(d -> d).average().orElse(0);

        int n = values.size();
        double var = 0;
        if (n > 1) {
            double sumSq = values.stream()
                    .mapToDouble(d -> (d - avg) * (d - avg))
                    .sum();
            var = sumSq / (n - 1);
        }
        double std = Math.sqrt(var);

        double avgTime = times.stream().mapToLong(l -> l).average().orElse(0);
        return new Result(instName, algo, best, avg, std, avgTime);
    }
}
