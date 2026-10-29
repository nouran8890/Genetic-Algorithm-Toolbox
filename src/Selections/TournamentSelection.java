package Selections;
 
import Core.ScoredIndividual;
import java.util.List;
import java.util.Random;

public class TournamentSelection<T> implements Selection<T> {
    private final int tournamentSize;
 
    public TournamentSelection(int tournamentSize) {
        if (tournamentSize < 1)
            throw new IllegalArgumentException("Tournament size must be at least 1");
        this.tournamentSize = tournamentSize;
    }
 
    @Override
    public T select(List<ScoredIndividual<T>> scoredPopulation, Random rng) {
        int n = scoredPopulation.size();
        if (n == 0) throw new IllegalArgumentException("Cannot select from an empty population");
 
        ScoredIndividual<T> best = scoredPopulation.get(rng.nextInt(n));
        for (int i = 1; i < Math.min(tournamentSize, n); i++) {
            ScoredIndividual<T> competitor = scoredPopulation.get(rng.nextInt(n));
            if (competitor.fitness < best.fitness) best = competitor;
        }
        return best.chromosome;
    }
}