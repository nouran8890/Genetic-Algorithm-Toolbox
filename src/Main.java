import Chromosomes.PermutationChromosome;

public class Main {
    public static void main(String[] args) {
        String instancePath = args.length > 0
                ? args[0]
                : "A-n32-k5.vrp";

        CVRPProblem problem = new CVRPProblem(instancePath);

        GAConfig config = new GAConfig();
        config.popSize = 100;
        config.generations = 500;

        GeneticAlgorithm<PermutationChromosome> ga =
                new GeneticAlgorithm<>(problem, config);

        ScoredIndividual<PermutationChromosome> bestResult = ga.run();

        if (bestResult == null || bestResult.chromosome == null) {
            System.out.println("The GA did not return a solution.");
            return;
        }

        problem.printSolution(bestResult.chromosome);
    }
}