package Chromosomes;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;



public class FloatChromosome extends Chromosome<Double> {
    final private double lower; 
    final private double upper;
    public FloatChromosome(List<Double> genes, double lower, double upper){
        super(genes);
        if(lower > upper){
            throw new IllegalArgumentException("Lower bound cannot be greater that upper bound");
        } else {
            this.lower = lower;
            this.upper = upper;
        }
        for (double g : genes) {
            if (Double.isNaN(g) || g < lower || g > upper)
                throw new IllegalArgumentException("Gene " + g + " outside [" + lower + ", " + upper + "]");
        }
    }

    @Override
    public void set(int i, Double value) {
        if (value.isNaN() || value < lower || value > upper)
            throw new IllegalArgumentException("Gene " + value + " outside [" + lower + ", " + upper + "]");
        super.set(i, value);
    }

    public double getLower() {
        return lower;
    }

    public double getUpper() {
        return upper;
    }

    public static FloatChromosome random(int size, double lower, double upper, Random rng) {
        List<Double> genes = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            genes.add(lower + rng.nextDouble() * (upper - lower));
        }
        return new FloatChromosome(genes, lower, upper);
    }

    @Override
    public FloatChromosome copy() {   // returning the more specific type is allowed in Java
        return new FloatChromosome(chromArray, lower, upper);
    }
}
