# Knapsack Problem – Metaheuristic Optimization (Java)

This project focuses on solving the **0/1 Knapsack Problem** using several optimization techniques.

The goal is to compare solution quality and runtime performance across different algorithms on multiple problem instances.

## Implemented Algorithms
- Greedy heuristic (value-to-weight ratio)
- Genetic Algorithm (GA)
- Simulated Annealing (SA)
- Tabu Search (TS)
- Hybrid GA+SA

## Key Features
- Binary representation of solutions
- Fitness evaluation and constraint handling via a repair mechanism
- Elitism, rank-based selection, crossover and mutation (GA)
- Probabilistic acceptance (SA)
- Tabu list with aspiration criterion (Tabu Search)
- Hybridization of GA population search with SA-based local improvement
- Experimental evaluation with repeated runs and statistical summaries

## Project Structure
```text
src/
 └─ knapsack/
    ├─ algorithms/    // GA, SA, TS, Hybrid GA+SA, Greedy
    ├─ evaluation/    // Statistical evaluation utilities
    ├─ model/         // Problem representation (Instance, Individual, Item)
    ├─ util/          // Instance loader, repair operators
    └─ Main.java      // Experiment runner
```

## Experimental Evaluation
- Each algorithm is evaluated on multiple knapsack instances
- Multiple runs with different random seeds
- Metrics:
  - Best solution value
  - Average solution value
  - Standard deviation
  - Average runtime (ms)
- Results are exported to CSV for further analysis

## Technologies
- Java
- Object-oriented design
- Metaheuristic optimization

## How to Run
```bash
java -cp classes knapsack.Main <instances_directory> <results.csv>
