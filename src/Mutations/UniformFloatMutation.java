package Mutations;
import java.util.Random;
import Chromosomes.FloatChromosome;


public class UniformFloatMutation implements Mutation<FloatChromosome>{
    private final double pm;
    private final Random rand;

    public UniformFloatMutation(double pm, Random rand){
        if (!(pm >= 0 && pm <= 1))
            throw new IllegalArgumentException("Mutation probability must be in [0,1]");
        this.pm = pm;
        this.rand = rand;
    }

    public FloatChromosome mutate(FloatChromosome fl){
        FloatChromosome child = fl.copy();
        double lower = child.getLower();
        double upper = child.getUpper();
        int size = child.size();
        for(int i = 0; i < size; i++){
            if(rand.nextDouble() <= pm){
                double x = child.get(i);
                double moved;
                if (rand.nextDouble() <= 0.5) {
                    moved = x - rand.nextDouble() * (x - lower);   // go left
                } else {
                    moved = x + rand.nextDouble() * (upper - x);   // go right
                }
                // bound check , does nothing when values are already in range
                moved = Math.max(lower, Math.min(upper, moved));
                child.set(i, moved);
            }
        }
        return child;
    }
}
