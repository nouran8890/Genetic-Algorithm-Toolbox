package Core;

import Crossovers.Crossover;
import Mutations.Mutation;
import Replacements.Replacement;
import Selections.Selection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * The GA engine. It knows nothing about any particular problem or chromosome type: the problem and the four
 * operators (selection, crossover, mutation, replacement) are handed to it as objects, and it only calls their
 * interface methods. The engine minimizes fitness. Infeasible solutions are penalized, not discarded.
 */
public class GeneticAlgorithm<T> {
    /** Added to the fitness of every infeasible solution, so any feasible solution beats any infeasible one. */
    public static final double INFEASIBLE_PENALTY = 1_000_000.0;

    private final Problem<T> problem;
    private final GAConfig config;
    private final Selection<T> selection;
    private final Crossover<T> crossover;
    private final Mutation<T> mutation;
    private final Replacement<T> replacement;
    private final Random rng;

    public GeneticAlgorithm(Problem<T> problem, GAConfig config, Selection<T> selection, Crossover<T> crossover,
                            Mutation<T> mutation, Replacement<T> replacement, Random rng) {
        this.problem = Objects.requireNonNull(problem, "problem");
        this.config = Objects.requireNonNull(config, "config");
        this.selection = Objects.requireNonNull(selection, "selection");
        this.crossover = Objects.requireNonNull(crossover, "crossover");
        this.mutation = Objects.requireNonNull(mutation, "mutation");
        this.replacement = Objects.requireNonNull(replacement, "replacement");
        this.rng = Objects.requireNonNull(rng, "rng");
        config.validate();
    }

    /** The single place where fitness is computed: raw cost, plus the penalty if the solution is infeasible. */
    public static <T> double score(Problem<T> problem, T chromosome) {
        double raw = problem.evaluate(chromosome);
        return problem.isFeasible(chromosome) ? raw : raw + INFEASIBLE_PENALTY;
    }

    private List<T> createInitialPopulation() {
        List<T> population = new ArrayList<>(config.popSize);
        for (int i = 0; i < config.popSize; i++) {
            population.add(problem.createChromosome());
        }
        return population;
    }

    private List<ScoredIndividual<T>> scorePopulation(List<T> population) {
        List<ScoredIndividual<T>> scored = new ArrayList<>(population.size());
        for (T chromosome : population) {
            scored.add(new ScoredIndividual<>(score(problem, chromosome), chromosome));
        }
        Collections.sort(scored);
        return scored;
    }

    /** Builds popSize children: pick two parents, cross them with probability crossoverRate, mutate both children. */
    private List<T> createOffspring(List<ScoredIndividual<T>> scoredPopulation) {
        List<T> offspring = new ArrayList<>(config.popSize);
        while (offspring.size() < config.popSize) {
            T parent1 = selection.select(scoredPopulation, rng);
            T parent2 = selection.select(scoredPopulation, rng);

            List<T> children = rng.nextDouble() < config.crossoverRate
                    ? crossover.crossover(parent1, parent2, rng)
                    : Arrays.asList(parent1, parent2);

            offspring.add(mutation.mutate(children.get(0)));
            if (offspring.size() < config.popSize) {
                offspring.add(mutation.mutate(children.get(1)));
            }
        }
        return offspring;
    }

    /** Runs the GA and returns the best individual seen. Check problem.isFeasible() on the result. */
    public ScoredIndividual<T> run() {
        List<ScoredIndividual<T>> scored = scorePopulation(createInitialPopulation());
        ScoredIndividual<T> best = Collections.min(scored);

        for (int gen = 0; gen < config.generations; gen++) {
            List<T> offspring = createOffspring(scored);
            scored = replacement.replace(scored, scorePopulation(offspring));

            ScoredIndividual<T> generationBest = Collections.min(scored);
            if (generationBest.fitness < best.fitness) {
                best = generationBest;
            }

            if (config.verbose) {
                System.err.printf("Gen %d | best of generation = %.6f | best overall = %.6f%n",
                        gen + 1, generationBest.fitness, best.fitness);
            }
        }
        return best;
    }
}