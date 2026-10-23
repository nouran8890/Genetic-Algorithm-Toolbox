import java.util.List;
import java.util.Random;

public class Selection {

    public static <T> T tournamentSelection(List<ScoredIndividual<T>> scoredPopulation, GAConfig config, Random rng) {
        int populationSize = scoredPopulation.size();
        int tournamentSize = Math.min(config.tournamentSize, populationSize);

        ScoredIndividual<T> bestCompetitor = scoredPopulation.get(rng.nextInt(populationSize));

        for (int i = 1; i < tournamentSize; i++) {
            ScoredIndividual<T> competitor = scoredPopulation.get(rng.nextInt(populationSize));
            if (competitor.fitness < bestCompetitor.fitness) {
                bestCompetitor = competitor;
            }
        }

        return bestCompetitor.chromosome;
    }

    public static <T> T rouletteWheelSelection(List<ScoredIndividual<T>> scoredPopulation, Random rng) {
        int populationSize = scoredPopulation.size();
        double[] invertedFitness = new double[populationSize];
        double totalFitnessSum = 0.0;

        for (int i = 0; i < populationSize; i++) {
            double rawFitness = scoredPopulation.get(i).fitness;
            double inverted = 1.0 / (Math.abs(rawFitness) + 1e-5);
            invertedFitness[i] = inverted;
            totalFitnessSum += inverted;
        }

        double spinValue = rng.nextDouble() * totalFitnessSum;
        double cumulativeSum = 0.0;

        for (int i = 0; i < populationSize; i++) {
            cumulativeSum += invertedFitness[i];
            if (cumulativeSum >= spinValue) {
                return scoredPopulation.get(i).chromosome;
            }
        }

        return scoredPopulation.get(populationSize - 1).chromosome;
    }
}