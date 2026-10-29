package Mutations;

import Chromosomes.IntegerChromosome;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class IntegerResetMutation implements Mutation<IntegerChromosome> {
    private final double mutationRate;
    private final Random rng;

    public IntegerResetMutation(double mutationRate, Random rng) {
        this.mutationRate = mutationRate;
        this.rng = rng;
    }

    public IntegerChromosome mutate(IntegerChromosome chrom) {
        List<Integer> genes = new ArrayList<>(chrom.getChromArray());
        int lower = chrom.getLower();
        int upper = chrom.getUpper();
        for (int i = 0; i < genes.size(); i++) {
            if (rng.nextDouble() < mutationRate) {
                genes.set(i, lower + rng.nextInt(upper - lower + 1));
            }
        }
        return new IntegerChromosome(genes, lower, upper);
    }
}