package Replacements;

import Core.ScoredIndividual;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
