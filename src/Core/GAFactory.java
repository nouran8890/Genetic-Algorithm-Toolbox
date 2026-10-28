package Core;

import Chromosomes.BinaryChromosome;
import Chromosomes.FloatChromosome;
import Chromosomes.IntegerChromosome;
import Chromosomes.PermutationChromosome;
import Crossovers.MultiPointCrossover;
import Crossovers.OrderCrossover;
import Mutations.BitFlipMutation;
import Mutations.IntegerResetMutation;
import Mutations.SwapMutation;
import Mutations.UniformFloatMutation;
import Replacements.GenerationalReplacement;
import Replacements.Replacement;
import Replacements.SteadyStateReplacement;
import Selections.RouletteSelection;
import Selections.Selection;
import Selections.TournamentSelection;
import java.util.Random;

/**
 * Convenience: builds a ready-to-run engine for each chromosome type, picking the default operators and reading
 * the selection and replacement method names from the config. The engine itself contains none of this.
 * To use your own operators, call the GeneticAlgorithm constructor directly instead.
 */
public final class GAFactory {
    private GAFactory() { }

    public static <T> Selection<T> selection(GAConfig config) {
        if (config.selectionMethod.equals("roulette")) return new RouletteSelection<T>();
        return new TournamentSelection<T>(config.tournamentSize);
    }

    public static <T> Replacement<T> replacement(GAConfig config) {
        if (config.replacementMethod.equals("steadyState")) return new SteadyStateReplacement<T>();
        return new GenerationalReplacement<T>(config.elitismCount);
    }

    public static GeneticAlgorithm<PermutationChromosome> forPermutation(
            Problem<PermutationChromosome> problem, GAConfig config, Random rng) {
        return new GeneticAlgorithm<>(problem, config,
                GAFactory.<PermutationChromosome>selection(config),
                new OrderCrossover(),
                new SwapMutation(config.mutationRate, rng),
                GAFactory.<PermutationChromosome>replacement(config), rng);
    }

    public static GeneticAlgorithm<BinaryChromosome> forBinary(
            Problem<BinaryChromosome> problem, GAConfig config, Random rng) {
        return new GeneticAlgorithm<>(problem, config,
                GAFactory.<BinaryChromosome>selection(config),
                MultiPointCrossover.forBinary(config.crossoverPoints),
                new BitFlipMutation(config.mutationRate, rng),
                GAFactory.<BinaryChromosome>replacement(config), rng);
    }

    public static GeneticAlgorithm<IntegerChromosome> forInteger(
            Problem<IntegerChromosome> problem, GAConfig config, Random rng) {
        return new GeneticAlgorithm<>(problem, config,
                GAFactory.<IntegerChromosome>selection(config),
                MultiPointCrossover.forInteger(config.crossoverPoints),
                new IntegerResetMutation(config.mutationRate, rng),
                GAFactory.<IntegerChromosome>replacement(config), rng);
    }

    public static GeneticAlgorithm<FloatChromosome> forFloat(
            Problem<FloatChromosome> problem, GAConfig config, Random rng) {
        return new GeneticAlgorithm<>(problem, config,
                GAFactory.<FloatChromosome>selection(config),
                MultiPointCrossover.forFloat(config.crossoverPoints),
                new UniformFloatMutation(config.mutationRate, rng),
                GAFactory.<FloatChromosome>replacement(config), rng);
    }
}