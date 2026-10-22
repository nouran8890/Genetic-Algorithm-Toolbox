package Chromosomes;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;



public class PermutationChromosome extends Chromosome<Integer> {
    final private int lower;
    final private int upper;
    public PermutationChromosome(List<Integer> genes, int lower, int upper){
        super(genes);
        if(lower > upper){
            throw new IllegalArgumentException("Lower bound cannot be greater that upper bound");
        } else {
            this.lower = lower;
            this.upper = upper;
        }
        if(genes.size() != (upper - lower +1)){
            throw new IllegalArgumentException("chromosome size"+ genes.size() + " is not correct");
        }
        for (int g : genes) {
            if (g < lower || g > upper)
                throw new IllegalArgumentException("Gene " + g + " outside [" + lower + ", " + upper + "]");
        }
        Set<Integer> genesSet = new HashSet<>(genes);
        if(genesSet.size() != genes.size()){
            throw new IllegalArgumentException("Repated genes are not allowed in permutation chromosome");
        }

    }

    @Override
    public void set(int i, Integer value) {
        throw new UnsupportedOperationException(
            "A single-gene write breaks the permutation. Use swap(i, j) instead.");
    }

    public void swap(int i, int j) {
        Collections.swap(chromArray, i, j);   // throws IndexOutOfBoundsException on a bad index
    }

    public int getLower() {
        return lower;
    }

    public int getUpper() {
        return upper;
    }

    public static PermutationChromosome random(int lower, int upper, Random rng) {
        int size = upper-lower+1;
        List<Integer> genes = new ArrayList<>(size);
        for(int i = lower; i < upper+1; i++){
            genes.add(i);
        }
        Collections.shuffle(genes, rng);
        return new PermutationChromosome(genes, lower, upper);
    }

    @Override
    public PermutationChromosome copy() {   // returning the more specific type is allowed in Java
        return new PermutationChromosome(chromArray, lower, upper);
    }
}
