import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import Chromosomes.*;

public class Replacement {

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
}