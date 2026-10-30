package Crossovers;

import java.util.List;
import java.util.Random;

public interface Crossover<T> {
    List<T> crossover(T parent1, T parent2, Random rng);
}