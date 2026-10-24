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

    public GeneticAlgorithm(Problem<T> problem, GAConfig config) {
        this.problem = problem;
        this.config = config;
        this.rng = new Random();
    }

    public ScoredIndividual<T> run() {
        List<T> population = new ArrayList<>();
        for (int i = 0; i < config.popSize; i++) {
            population.add(problem.createChromosome());
        }

        ScoredIndividual<T> bestOverall = null;
        int T = 0;

        while (T < config.generations) {
            List<ScoredIndividual<T>> scoredPopulation = new ArrayList<>();
            for (T chrom : population) {
                double fitness;
                if (!problem.isFeasible(chrom)) {
                    fitness = problem.evaluate(chrom) + 1_000_000.0;
                } else {
                    fitness = problem.evaluate(chrom);
                }
                scoredPopulation.add(new ScoredIndividual<>(fitness, chrom));
            }

            Collections.sort(scoredPopulation);

            ScoredIndividual<T> currentBest = scoredPopulation.get(0);
            if (bestOverall == null || currentBest.fitness < bestOverall.fitness) {
                bestOverall = currentBest;
            }

            List<T> offspringList = new ArrayList<>();
            while (offspringList.size() < config.popSize) {
                T parent1 = Selection.tournamentSelection(scoredPopulation, config, rng);
                T parent2 = Selection.tournamentSelection(scoredPopulation, config, rng);

                T child1;
                T child2;

                if (rng.nextDouble() < config.crossoverRate) {
                    if (parent1 instanceof PermutationChromosome && parent2 instanceof PermutationChromosome) {
                        child1 = (T) Crossover.orderCrossover((PermutationChromosome) parent1, (PermutationChromosome) parent2, rng);
                        child2 = (T) Crossover.orderCrossover((PermutationChromosome) parent2, (PermutationChromosome) parent1, rng);
                    } else if (parent1 instanceof Chromosomes.Chromosome) {
                        List genes1 = ((Chromosomes.Chromosome) parent1).getChromArray();
                        List genes2 = ((Chromosomes.Chromosome) parent2).getChromArray();

                        List<List> childrenGeneLists = Crossover.multiPointCrossover(genes1, genes2, 2, rng);

                        if (parent1 instanceof BinaryChromosome) {
                            child1 = (T) new BinaryChromosome((List<Boolean>) childrenGeneLists.get(0));
                            child2 = (T) new BinaryChromosome((List<Boolean>) childrenGeneLists.get(1));
                        } else if (parent1 instanceof IntegerChromosome) {
                            IntegerChromosome pInt = (IntegerChromosome) parent1;
                            child1 = (T) new IntegerChromosome((List<Integer>) childrenGeneLists.get(0), pInt.getLower(), pInt.getUpper());
                            child2 = (T) new IntegerChromosome((List<Integer>) childrenGeneLists.get(1), pInt.getLower(), pInt.getUpper());
                        } else if (parent1 instanceof FloatChromosome) {
                            FloatChromosome pFloat = (FloatChromosome) parent1;
                            child1 = (T) new FloatChromosome((List<Double>) childrenGeneLists.get(0), pFloat.getLower(), pFloat.getUpper());
                            child2 = (T) new FloatChromosome((List<Double>) childrenGeneLists.get(1), pFloat.getLower(), pFloat.getUpper());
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

                if (child1 instanceof PermutationChromosome) {
                    SwapMutation mutation = new SwapMutation(config.mutationRate, rng);
                    child1 = (T) mutation.mutate((PermutationChromosome) child1);
                } else if (child1 instanceof BinaryChromosome) {
                    BitFlipMutation mutation = new BitFlipMutation(config.mutationRate, rng);
                    child1 = (T) mutation.mutate((BinaryChromosome) child1);
                } else if (child1 instanceof FloatChromosome) {
                    UniformFloatMutation mutation = new UniformFloatMutation(config.mutationRate, rng);
                    child1 = (T) mutation.mutate((FloatChromosome) child1);
                }

                if (child2 instanceof PermutationChromosome) {
                    SwapMutation mutation = new SwapMutation(config.mutationRate, rng);
                    child2 = (T) mutation.mutate((PermutationChromosome) child2);
                } else if (child2 instanceof BinaryChromosome) {
                    BitFlipMutation mutation = new BitFlipMutation(config.mutationRate, rng);
                    child2 = (T) mutation.mutate((BinaryChromosome) child2);
                } else if (child2 instanceof FloatChromosome) {
                    UniformFloatMutation mutation = new UniformFloatMutation(config.mutationRate, rng);
                    child2 = (T) mutation.mutate((FloatChromosome) child2);
                }

                offspringList.add(child1);
                if (offspringList.size() < config.popSize) {
                    offspringList.add(child2);
                }
            }

            int elitismCount = 2;
            List<ScoredIndividual<T>> newScoredPop = Replacement.generationalReplacementWithElitism(
                    scoredPopulation, offspringList, problem, elitismCount
            );

            population.clear();
            for (ScoredIndividual<T> ind : newScoredPop) {
                population.add(ind.chromosome);
            }

            T++;
        }

        return bestOverall;
    }
}