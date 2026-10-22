package Chromosomes;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;



public class IntegerChromosome extends Chromosome<Integer> {
    final private int lower;
    final private int upper;
    public IntegerChromosome(List<Integer> genes, int lower, int upper){
        super(genes);
        if(lower > upper){
            throw new IllegalArgumentException("Lower bound cannot be greater that upper bound");
        } else {
            this.lower = lower;
            this.upper = upper;
        }
        for (int g : genes) {
            if (g < lower || g > upper)
                throw new IllegalArgumentException("Gene " + g + " outside [" + lower + ", " + upper + "]");
        }
    }

    @Override
    public void set(int i, Integer value) {
        if (value < lower || value > upper)
            throw new IllegalArgumentException("Gene " + value + " outside [" + lower + ", " + upper + "]");
        super.set(i, value);   
    }


    public int getLower() {
        return lower;
    }

    public int getUpper() {
        return upper;
    }

   

    public static IntegerChromosome random(int size, int lower, int upper,  Random rng) {
        List<Integer> genes = new ArrayList<>(size);
        // lower + randomint n where n is the diff
        int n = upper - lower + 1 ;
        for (int i = 0; i < size; i++) {
            genes.add(lower + rng.nextInt(n)); 
        }
        return new IntegerChromosome(genes, lower, upper);
    }

    @Override
    public IntegerChromosome copy() {   // returning the more specific type is allowed in Java
        return new IntegerChromosome(chromArray, lower, upper);
    }


}
 