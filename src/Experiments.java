import Chromosomes.PermutationChromosome;
import Core.GAConfig;
import Core.GAFactory;
import Core.ScoredIndividual;
import Problems.CVRPProblem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Runs CVRP with every combination of selection and replacement method, several seeds each,
 * and prints one results table. Useful for the report.
 *
 * Usage: java -cp bin Experiments [instance.vrp] [runs]
 *
 * To compare more things, add names to the arrays below, or add another loop
 * (for example over mutation rates or population sizes).
 */
public class Experiments {
    public static void main(String[] args) {
        String file = args.length > 0 ? args[0] : "CVRP-multi-vehicle.vrp";
        int runs = args.length > 1 ? Integer.parseInt(args[1]) : 10;

        String[] selections = {"tournament", "roulette"};
        String[] replacements = {"generational", "steadyState"};

        System.out.println("instance " + file + ", " + runs + " seeds per row, costs of feasible runs only");
        System.out.printf("%-12s %-13s %9s %9s %9s %9s%n", "selection", "replacement", "best", "mean", "worst", "feasible");

        for (String selection : selections) {
            for (String replacement : replacements) {
                List<Double> costs = new ArrayList<>();
                for (int seed = 1; seed <= runs; seed++) {
                    GAConfig config = new GAConfig();
                    config.popSize = 200;
                    config.generations = 1000;
                    config.seed = seed;
                    config.selectionMethod = selection;
                    config.replacementMethod = replacement;

                    Random rng = config.newRandom();              // one Random shared by problem, operators and engine
                    CVRPProblem problem = new CVRPProblem(file, rng);
                    ScoredIndividual<PermutationChromosome> result =
                            GAFactory.forPermutation(problem, config, rng).run();
                    if (problem.isFeasible(result.chromosome)) {
                        costs.add(problem.evaluate(result.chromosome));
                    }
                }

                String feasible = costs.size() + "/" + runs;
                if (costs.isEmpty()) {
                    System.out.printf("%-12s %-13s %9s %9s %9s %9s%n", selection, replacement, "-", "-", "-", feasible);
                } else {
                    double sum = 0;
                    for (double c : costs) sum += c;
                    System.out.printf("%-12s %-13s %9.0f %9.1f %9.0f %9s%n", selection, replacement,
                            Collections.min(costs), sum / costs.size(), Collections.max(costs), feasible);
                }
            }
        }
    }
}