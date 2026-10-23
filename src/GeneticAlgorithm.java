import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
    public GeneticAlgorithm(Problem<T> problem, GAConfig config) {
        this.problem = problem;
        this.config = config;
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

            //Selection,Crossover,Mutation,Replacement
            // T = T + 1
            T++;
        }

        return bestOverall;
    }
}