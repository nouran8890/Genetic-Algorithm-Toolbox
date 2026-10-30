package Replacements;

import Core.ScoredIndividual;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
        int minElitismCnt = Math.min(elitismCount, popSize);
        for (int i = 0; i < minElitismCnt; i++) next.add(sortedCurrent.get(i));

        for (int i = 0; next.size() < popSize && i < sortedOffspring.size(); i++)
            next.add(sortedOffspring.get(i));

        for (int i = minElitismCnt; next.size() < popSize && i < sortedCurrent.size(); i++)
            next.add(sortedCurrent.get(i));

        Collections.sort(next);
        return next;
    }
}