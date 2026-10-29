package Replacements;

import Core.ScoredIndividual;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Generational replacement with elitism: the best elitismCount individuals of the current population survive,
 * and the rest of the next generation is the best of the offspring.
 */
public class GenerationalReplacement<T> implements Replacement<T> {
    private final int elitismCount;

    public GenerationalReplacement(int elitismCount) {
        if (elitismCount < 0) throw new IllegalArgumentException("Elitism count cannot be negative");
        this.elitismCount = elitismCount;
    }

    @Override
    public List<ScoredIndividual<T>> replace(List<ScoredIndividual<T>> currentPopulation,
                                             List<ScoredIndividual<T>> offspring) {
        int popSize = currentPopulation.size();
        List<ScoredIndividual<T>> sortedCurrent = new ArrayList<>(currentPopulation);
        List<ScoredIndividual<T>> sortedOffspring = new ArrayList<>(offspring);
        Collections.sort(sortedCurrent);
        Collections.sort(sortedOffspring);

        List<ScoredIndividual<T>> next = new ArrayList<>(popSize);
        int elites = Math.min(elitismCount, popSize);
        for (int i = 0; i < elites; i++) next.add(sortedCurrent.get(i));

        for (int i = 0; next.size() < popSize && i < sortedOffspring.size(); i++)
            next.add(sortedOffspring.get(i));

        // if there were too few offspring, keep the best of the rest of the old population
        for (int i = elites; next.size() < popSize && i < sortedCurrent.size(); i++)
            next.add(sortedCurrent.get(i));

        Collections.sort(next);
        return next;
    }
}

/*

public static <T> List<ScoredIndividual<T>> generationalReplacementWithElitism(
            List<ScoredIndividual<T>> currentScoredPop,
            List<T> offspringChromosomes,
            Problem<T> problem,
            int elitismCount) {

        int popSize = currentScoredPop.size();

        Collections.sort(currentScoredPop);

        List<ScoredIndividual<T>> newScoredPop = new ArrayList<>();

        for (int i = 0; i < Math.min(elitismCount, popSize); i++) {
            newScoredPop.add(currentScoredPop.get(i));
        }

        List<ScoredIndividual<T>> scoredOffspring = new ArrayList<>();
        for (T chrom : offspringChromosomes) {
            double fitness;
            if (!problem.isFeasible(chrom)) {
                fitness = problem.evaluate(chrom) + 1_000_000.0;
            } else {
                fitness = problem.evaluate(chrom);
            }
            scoredOffspring.add(new ScoredIndividual<>(fitness, chrom));
        }

        Collections.sort(scoredOffspring);

        int offspringNeeded = popSize - newScoredPop.size();
        for (int i = 0; i < Math.min(offspringNeeded, scoredOffspring.size()); i++) {
            newScoredPop.add(scoredOffspring.get(i));
        }

        Collections.sort(newScoredPop);
        return newScoredPop;
    }

*/