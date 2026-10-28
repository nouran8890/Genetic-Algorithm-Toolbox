package Crossovers;

import java.util.List;
import java.util.Random;

/**
 * A crossover method: combines two parents into two children.
 * The engine decides whether a pair is crossed at all (the crossover rate); when it is asked to,
 * the operator always produces two new children and never changes its parents.
 */
public interface Crossover<T> {
    /** Returns exactly two children. */
    List<T> crossover(T parent1, T parent2, Random rng);
}