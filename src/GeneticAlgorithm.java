import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import Chromosomes.*;
import Mutations.*;

interface Problem<T> {
    T createChromosome();

    double evaluate(T chromosome);

    boolean isFeasible(T chromosome);
}


class OneMaxProblem implements Problem<BinaryChromosome> {
    private final int length;
    private final Random rng = new Random();

    OneMaxProblem(int length) { this.length = length; }

    @Override
    public BinaryChromosome createChromosome() {
        List<Boolean> genes = new ArrayList<>();
        for (int i = 0; i < length; i++) genes.add(rng.nextBoolean());
        return new BinaryChromosome(genes);
    }

    @Override
    public double evaluate(BinaryChromosome c) {
        // minimize: fewer 1s is worse → use negative count of 1s
        // or maximize by returning -count if your GA minimizes
        int ones = 0;
        for (Boolean b : c.getChromArray()) if (b) ones++;
        return -ones; // GA minimizes → best is all 1s (fitness = -length)
    }

    @Override
    public boolean isFeasible(BinaryChromosome c) {
        return true;
    }
}

class ScoredIndividual<T> implements Comparable<ScoredIndividual<T>> {
    public double fitness;
    public T chromosome;

    public ScoredIndividual(double fitness, T chromosome) {
        this.fitness = fitness;
        this.chromosome = chromosome;
    }

    @Override
    public int compareTo(ScoredIndividual<T> other) {
        return Double.compare(this.fitness, other.fitness);
    }
}

public class GeneticAlgorithm<T> {
    private Problem<T> problem;
    private GAConfig config;
    private Random rng; 

    private SwapMutation swapMutation;
    private BitFlipMutation bitFlipMutation;
    private UniformFloatMutation uniformFloatMutation;
    private IntegerResetMutation integerResetMutation;

    public GeneticAlgorithm(Problem<T> problem, GAConfig config) {
        this.problem = problem;
        this.config = config;
        config.validate();

        if (config.seed >= 0) {
            this.rng = new Random(config.seed);
        } else {
            this.rng = new Random();
        }

        this.swapMutation = new SwapMutation(config.mutationRate, rng);
        this.bitFlipMutation = new BitFlipMutation(config.mutationRate, rng);
        this.uniformFloatMutation = new UniformFloatMutation(config.mutationRate, rng);
        this.integerResetMutation = new IntegerResetMutation(config.mutationRate, rng);
    }

    public static <T> double score(Problem<T> problem, T chromosome) {
        double raw = problem.evaluate(chromosome);
        if (!problem.isFeasible(chromosome)) {
            return raw + 1_000_000.0;
        }
        return raw;
    }

    private ScoredIndividual<T> scoreIndividual(T chrom) {
        return new ScoredIndividual<>(score(problem, chrom), chrom);
    }

    private List<ScoredIndividual<T>> scorePopulation(List<T> population) {
        List<ScoredIndividual<T>> scored = new ArrayList<>(population.size());
        for (T chrom : population) {
            scored.add(scoreIndividual(chrom));
        }
        Collections.sort(scored);
        return scored;
    }

    private T selectParent(List<ScoredIndividual<T>> scoredPopulation) {
        return Selection.tournamentSelection(scoredPopulation, config, rng);
    }

    private List<ScoredIndividual<T>> replace(
            List<ScoredIndividual<T>> scoredPopulation,
            List<T> offspringList) {
    
        return Replacement.generationalReplacementWithElitism(
                scoredPopulation, offspringList, problem, config.elitismCount);
    }


    @SuppressWarnings("unchecked")
    private T mutate(T child) {
        if (child instanceof PermutationChromosome) {
            return (T) swapMutation.mutate((PermutationChromosome) child);
        } else if (child instanceof BinaryChromosome) {
            return (T) bitFlipMutation.mutate((BinaryChromosome) child);
        } else if (child instanceof FloatChromosome) {
            return (T) uniformFloatMutation.mutate((FloatChromosome) child);
        } else if (child instanceof IntegerChromosome) {
            return (T) integerResetMutation.mutate((IntegerChromosome) child);
        }
        return child;
    }


    @SuppressWarnings({"unchecked", "rawtypes"})
    private T[] crossover(T parent1, T parent2) {
        T child1;
        T child2;

        if (rng.nextDouble() < config.crossoverRate) {
            if (parent1 instanceof PermutationChromosome && parent2 instanceof PermutationChromosome) {
                child1 = (T) Crossover.orderCrossover(
                        (PermutationChromosome) parent1, (PermutationChromosome) parent2, rng);
                child2 = (T) Crossover.orderCrossover(
                        (PermutationChromosome) parent2, (PermutationChromosome) parent1, rng);
            } else if (parent1 instanceof Chromosomes.Chromosome) {
                List genes1 = ((Chromosomes.Chromosome) parent1).getChromArray();
                List genes2 = ((Chromosomes.Chromosome) parent2).getChromArray();

                List<List> childrenGeneLists = Crossover.multiPointCrossover(
                        genes1, genes2, config.crossoverPoints, rng);

                if (parent1 instanceof BinaryChromosome) {
                    child1 = (T) new BinaryChromosome((List<Boolean>) childrenGeneLists.get(0));
                    child2 = (T) new BinaryChromosome((List<Boolean>) childrenGeneLists.get(1));
                } else if (parent1 instanceof IntegerChromosome) {
                    IntegerChromosome pInt = (IntegerChromosome) parent1;
                    child1 = (T) new IntegerChromosome(
                            (List<Integer>) childrenGeneLists.get(0), pInt.getLower(), pInt.getUpper());
                    child2 = (T) new IntegerChromosome(
                            (List<Integer>) childrenGeneLists.get(1), pInt.getLower(), pInt.getUpper());
                } else if (parent1 instanceof FloatChromosome) {
                    FloatChromosome pFloat = (FloatChromosome) parent1;
                    child1 = (T) new FloatChromosome(
                            (List<Double>) childrenGeneLists.get(0), pFloat.getLower(), pFloat.getUpper());
                    child2 = (T) new FloatChromosome(
                            (List<Double>) childrenGeneLists.get(1), pFloat.getLower(), pFloat.getUpper());
                } else {
                    child1 = parent1;
                    child2 = parent2;
                }
            } else {
                child1 = parent1;
                child2 = parent2;
            }
        } else {
            child1 = parent1;
            child2 = parent2;
        }

        return (T[]) new Object[]{child1, child2};
    }

    public ScoredIndividual<T> run() {
        List<T> population = new ArrayList<>();
        for (int i = 0; i < config.popSize; i++) {
            population.add(problem.createChromosome());
        }

        ScoredIndividual<T> bestOverall = null;
      

        for (int gen = 0; gen < config.generations; gen++) {
            List<ScoredIndividual<T>> scoredPopulation = scorePopulation(population);

            ScoredIndividual<T> currentBest = scoredPopulation.get(0);
            if (bestOverall == null || currentBest.fitness < bestOverall.fitness) {
                bestOverall = currentBest;
            }

            if (config.verbose) {
                System.out.printf(
                        "Gen %d | best=%.6f | overall=%.6f%n",
                        gen, currentBest.fitness, bestOverall.fitness);
            }

            List<T> offspringList = new ArrayList<>();
            while (offspringList.size() < config.popSize) {
                T parent1 = selectParent(scoredPopulation);
                T parent2 = selectParent(scoredPopulation);

                T[] children = crossover(parent1, parent2);
                T child1 = mutate(children[0]);
                T child2 = mutate(children[1]);

                offspringList.add(child1);
                if (offspringList.size() < config.popSize) {
                    offspringList.add(child2);
                }
            }

            List<ScoredIndividual<T>> newScoredPop = replace(scoredPopulation, offspringList);

            population.clear();
            for (ScoredIndividual<T> ind : newScoredPop) {
                population.add(ind.chromosome);
            }

            // Update best from the new population (covers last generation)
            ScoredIndividual<T> bestInNew = Collections.min(newScoredPop);
            if (bestOverall == null || bestInNew.fitness < bestOverall.fitness) {
                bestOverall = bestInNew;
            }
        }

        // Final score of last population (safety net if replacement didn't rescore)
        List<ScoredIndividual<T>> finalScored = scorePopulation(population);
        ScoredIndividual<T> finalBest = finalScored.get(0);
        if (bestOverall == null || finalBest.fitness < bestOverall.fitness) {
            bestOverall = finalBest;
        }

        if (config.verbose) {
            System.out.printf("Finished | overall best=%.6f%n", bestOverall.fitness);
        }

        return bestOverall;
    }

    public static void main(String[] args) {
        GAConfig config = new GAConfig(20, 50, 0.7, 0.05, 2);
        config.seed = 42;                 // reproducible
        config.verbose = true;            // per-gen log
        config.elitismCount = 2;
        config.crossoverPoints = 2;
        config.selectionMethod = "tournament";   // or "roulette"
        config.replacementMethod = "generational"; // or "steadyState"
        config.validate();

        // Pick ONE problem to test first
        Problem<BinaryChromosome> problem = new OneMaxProblem(30); // implement this
        GeneticAlgorithm<BinaryChromosome> ga = new GeneticAlgorithm<>(problem, config);

        ScoredIndividual<BinaryChromosome> best = ga.run();
        System.out.println("Best fitness: " + best.fitness);
        System.out.println("Best chrom:   " + best.chromosome);
        System.out.println("Ones: " + (int)(-best.fitness) + " / 30");
    }
}