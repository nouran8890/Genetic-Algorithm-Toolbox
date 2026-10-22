package Mutations;
import Chromosomes.BinaryChromosome;
import java.util.Random;

public class BitFlipMutation implements Mutation<BinaryChromosome> {
    private final double pm;
    private final Random randy;
   
    public BitFlipMutation(double pm, Random rand){
        if (!(pm <= 1 && pm >= 0))
            throw new IllegalArgumentException("Mutation Probability can't be outside the range [0,1]");
        else this.pm = pm;
        randy = rand;
    }
    public BinaryChromosome mutate(BinaryChromosome bc){
        BinaryChromosome child = bc.copy();
        int size = bc.size();
        for(int i = 0; i < size; i++){
            double r = randy.nextDouble();
            if(r <= pm){
                boolean val = child.get(i);
                val = !val;
                child.set(i, val);
            }
        }
        return child;
    }
}
