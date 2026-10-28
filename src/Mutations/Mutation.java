package Mutations;

import Chromosomes.Chromosome;

public interface Mutation<T> {
    T mutate(T chromosome);
}
