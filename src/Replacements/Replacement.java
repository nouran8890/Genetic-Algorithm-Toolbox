package Replacements;

import Core.ScoredIndividual;
import java.util.List;

public interface Replacement<T> {
    List<ScoredIndividual<T>> replace(List<ScoredIndividual<T>> currentPopulation,
                                      List<ScoredIndividual<T>> offspring);
}