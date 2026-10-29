package Replacements;

import Core.ScoredIndividual;
import java.util.List;

/**
 * A replacement (survivor selection) method: decides which individuals form the next generation.
 * The engine scores the offspring once, with the same penalty rule it uses everywhere, and hands over both
 * lists already scored. A lower fitness is better. Implementations must not modify the lists they receive,
 * and must return a population of the same size as the current one.
 */
public interface Replacement<T> {
    List<ScoredIndividual<T>> replace(List<ScoredIndividual<T>> currentPopulation,
                                      List<ScoredIndividual<T>> offspring);
}