package Chromosomes;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;



public class BinaryChromosome extends Chromosome<Boolean> {

    public BinaryChromosome(List<Boolean> genes){
        super(genes);
    }

    public static BinaryChromosome random(int size, Random rng) {
        List<Boolean> genes = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            genes.add(rng.nextBoolean());
        }
        return new BinaryChromosome(genes);
    }

    @Override
    public BinaryChromosome copy() {   // returning the more specific type is allowed in Java
        return new BinaryChromosome(chromArray);
    }
}
