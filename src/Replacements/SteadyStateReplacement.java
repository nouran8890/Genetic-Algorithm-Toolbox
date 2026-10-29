package Replacements;

import Core.ScoredIndividual;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Steady-state (replace-worst) replacement: each offspring replaces the current worst individual if it is better.
 * The best individual can never be lost. When the engine hands over a whole generation of offspring at once,
 * this behaves like a (mu + lambda) strategy, so the population converges faster and keeps less diversity.
 */
public class SteadyStateReplacement<T> implements Replacement<T> {

    @Override
    public List<ScoredIndividual<T>> replace(List<ScoredIndividual<T>> currentPopulation,
                                             List<ScoredIndividual<T>> offspring) {
        List<ScoredIndividual<T>> next = new ArrayList<>(currentPopulation);
        if (next.isEmpty()) return next;

        for (ScoredIndividual<T> child : offspring) {
            int worst = 0;
            for (int i = 1; i < next.size(); i++)
                if (next.get(i).fitness > next.get(worst).fitness) worst = i;
            if (child.fitness < next.get(worst).fitness) next.set(worst, child);
        }

        Collections.sort(next);
        return next;
    }
}
/*

 public static <T> List<ScoredIndividual<T>> steadyStateReplacement(
            List<ScoredIndividual<T>> currentScoredPop,
            List<T> offspringChromosomes,
            Problem<T> problem) {

        List<ScoredIndividual<T>> newPop = new ArrayList<>(currentScoredPop);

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

        for (ScoredIndividual<T> offspring : scoredOffspring) {
            newPop.sort(Collections.reverseOrder());
            if (offspring.fitness < newPop.get(0).fitness) {
                newPop.set(0, offspring);
            }
        }

        Collections.sort(newPop);
        return newPop;
    }

*/