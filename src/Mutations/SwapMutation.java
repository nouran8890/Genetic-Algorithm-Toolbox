package Mutations;
import java.util.Random;
import Chromosomes.PermutationChromosome;


public class SwapMutation implements Mutation<PermutationChromosome>{
    private final double pm;
    private final Random rand;

    public SwapMutation(double pm, Random rand){
        if (!(pm >= 0 && pm <= 1))
            throw new IllegalArgumentException("Mutation probability must be in [0,1]");
        this.pm = pm;
        this.rand = rand;
       
    }

    public PermutationChromosome mutate(PermutationChromosome ic){
        PermutationChromosome child = ic.copy();
        int size = child.size();
        if (size < 2) return child;
        if (rand.nextDouble() <= pm) {      // rate applies once per chromosome
            int i1 = rand.nextInt(size);
            int i2 = rand.nextInt(size - 1);
            if (i2 >= i1) i2++;            // two distinct positions, uniformly
            child.swap(i1, i2);
        }

        return child;
    }
}
