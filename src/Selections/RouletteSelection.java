package Selections;
 
import Core.ScoredIndividual;
import java.util.List;
import java.util.Random;

public class RouletteSelection<T> implements Selection<T> { 
    @Override
    public T select(List<ScoredIndividual<T>> scoredPopulation, Random rng) {
        int n = scoredPopulation.size();
        if (n == 0) throw new IllegalArgumentException("Cannot select from an empty population");
 
        double worst = Double.NEGATIVE_INFINITY;
        for (ScoredIndividual<T> individual : scoredPopulation) worst = Math.max(worst, individual.fitness);
 
        double[] weight = new double[n];
        double total = 0.0;
        for (int i = 0; i < n; i++) {
            weight[i] = (worst - scoredPopulation.get(i).fitness) + 1e-9;
            total += weight[i];
        }
 
        double spin = rng.nextDouble() * total;
        double cumulative = 0.0;
        for (int i = 0; i < n; i++) {
            cumulative += weight[i];
            if (cumulative >= spin) return scoredPopulation.get(i).chromosome;
        }
        return scoredPopulation.get(n - 1).chromosome;   // only reached through rounding at the very end
    }

}