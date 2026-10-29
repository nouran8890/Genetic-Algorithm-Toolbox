package Problems;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import Core.Problem;
import Chromosomes.BinaryChromosome;


class OneMaxProblem implements Problem<BinaryChromosome> {
    private final int length;
    private final Random rng = new Random();

    OneMaxProblem(int length) { this.length = length; }

    @Override
    public BinaryChromosome createChromosome() {
        List<Boolean> genes = new ArrayList<>();
        for (int i = 0; i < length; i++) genes.add(rng.nextBoolean());
        return new BinaryChromosome(genes);
    }

    @Override
    public double evaluate(BinaryChromosome chromosome) {
        int ones = 0;
        for (boolean gene : chromosome.getChromArray()) if (gene) ones++;
        return length - ones;
    }

    @Override
    public boolean isFeasible(BinaryChromosome c) {
        return true;
    }
}
