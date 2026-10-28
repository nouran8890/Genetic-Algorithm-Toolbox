package Crossovers;

import Chromosomes.PermutationChromosome;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;


public class OrderCrossover implements Crossover<PermutationChromosome> {

    @Override
    public List<PermutationChromosome> crossover(PermutationChromosome parent1, PermutationChromosome parent2, Random rng) {
        if (parent1.size() != parent2.size())
            throw new IllegalArgumentException("Parents must have the same length");
        List<PermutationChromosome> children = new ArrayList<>(2);
        children.add(child(parent1, parent2, rng));
        children.add(child(parent2, parent1, rng));
        return children;
    }

    private PermutationChromosome child(PermutationChromosome segmentParent, PermutationChromosome orderParent, Random rng) {
        int size = segmentParent.size();
        int cut1 = rng.nextInt(size);
        int cut2 = rng.nextInt(size);
        int start = Math.min(cut1, cut2);
        int end = Math.max(cut1, cut2);

        List<Integer> genes = new ArrayList<>(Collections.nCopies(size, (Integer) null));
        Set<Integer> used = new HashSet<>();
        for (int i = start; i <= end; i++) {
            genes.set(i, segmentParent.get(i));
            used.add(segmentParent.get(i));
        }

        int childIdx = (end + 1) % size;
        for (int k = 0; k < size; k++) {
            int gene = orderParent.get((end + 1 + k) % size);
            if (used.add(gene)) {                  // true when the gene is not in the child yet
                genes.set(childIdx, gene);
                childIdx = (childIdx + 1) % size;
            }
        }
        return new PermutationChromosome(genes, segmentParent.getLower(), segmentParent.getUpper());
    }
}

/*

public static PermutationChromosome orderCrossover(PermutationChromosome parent1, PermutationChromosome parent2, Random rng) {
        int size = parent1.size();
        int cut1 = rng.nextInt(size);
        int cut2 = rng.nextInt(size);
        int start = Math.min(cut1, cut2);
        int end = Math.max(cut1, cut2);

        List<Integer> childGenes = new ArrayList<>(Collections.nCopies(size, null));

        for (int i = start; i <= end; i++) {
            childGenes.set(i, parent1.get(i));
        }

        int currentParent2Idx = (end + 1) % size;
        int currentChildIdx = (end + 1) % size;

        while (childGenes.contains(null)) {
            int gene = parent2.get(currentParent2Idx);
            if (!childGenes.contains(gene)) {
                childGenes.set(currentChildIdx, gene);
                currentChildIdx = (currentChildIdx + 1) % size;
            }
            currentParent2Idx = (currentParent2Idx + 1) % size;
        }

        return new PermutationChromosome(childGenes, parent1.getLower(), parent1.getUpper());
    }

*/