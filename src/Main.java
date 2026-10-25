import Chromosomes.PermutationChromosome;
import java.util.Random;

/**
 * Usage: java -cp bin Main [instance.vrp] [seed]
 * stdout holds only the solution in the required format. Status messages go to stderr.
 */
public class Main {
    public static void main(String[] args) {
        String instancePath = args.length > 0 ? args[0] : "CVRP-multi-vehicle.vrp";
        long seed = args.length > 1 ? Long.parseLong(args[1]) : -1;

        CVRPProblem problem = seed >= 0
                ? new CVRPProblem(instancePath, new Random(seed))
                : new CVRPProblem(instancePath);

        GAConfig config = new GAConfig();
        config.popSize = 200;
        config.generations = 1000;
        config.seed = seed;

        GeneticAlgorithm<PermutationChromosome> ga = new GeneticAlgorithm<>(problem, config);
        ScoredIndividual<PermutationChromosome> best = ga.run();

        if (best == null || best.chromosome == null) {
            System.err.println("The GA did not return a solution.");
            return;
        }

        problem.printSolution(best.chromosome);
        System.err.println(problem.isFeasible(best.chromosome)
                ? "Solution is feasible."
                : "WARNING: the best solution found is NOT feasible.");
    }
}       