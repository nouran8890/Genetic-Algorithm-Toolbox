import Chromosomes.PermutationChromosome;
import Core.GAConfig;
import Core.GAFactory;
import Core.ScoredIndividual;
import Problems.CVRPProblem;
import java.util.Random;

/**
 * Usage: java -cp bin Main [instance.vrp] [seed] [selection] [replacement]
 *   selection:   tournament | roulette        replacement: generational | steadyState
 * stdout holds only the solution in the required format. Status messages go to stderr.
 */
public class Main {
    public static void main(String[] args) {
        String instancePath = args.length > 0 ? args[0] : "CVRP-multi-vehicle.vrp";

        GAConfig config = new GAConfig();
        config.popSize = 200;
        config.generations = 1000;
        if (args.length > 1) config.seed = Long.parseLong(args[1]);
        if (args.length > 2) config.selectionMethod = args[2];
        if (args.length > 3) config.replacementMethod = args[3];

        Random rng = config.newRandom();                       // one Random shared by everything
        CVRPProblem problem = new CVRPProblem(instancePath, rng);

        ScoredIndividual<PermutationChromosome> best = GAFactory.forPermutation(problem, config, rng).run();

        problem.printSolution(best.chromosome);
        System.err.println(problem.isFeasible(best.chromosome)
                ? "Solution is feasible."
                : "WARNING: the best solution found is NOT feasible.");
    }
}