package Mutations;

import Chromosomes.Chromosome;

public interface Mutation<C extends Chromosome<?>> {
    C mutate(C chromosome);
}
