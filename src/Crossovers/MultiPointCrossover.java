package Crossovers;

import Chromosomes.BinaryChromosome;
import Chromosomes.Chromosome;
import Chromosomes.FloatChromosome;
import Chromosomes.IntegerChromosome;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiFunction;


public class MultiPointCrossover<G, C extends Chromosome<G>> implements Crossover<C> {
    private final int points;
    private final BiFunction<List<G>, C, C> childBuilder;

    public MultiPointCrossover(int points, BiFunction<List<G>, C, C> childBuilder) {
        if (points < 1) throw new IllegalArgumentException("At least one crossover point is needed");
        this.points = points;
        this.childBuilder = childBuilder;
    }

    public static MultiPointCrossover<Boolean, BinaryChromosome> forBinary(int points) {
        return new MultiPointCrossover<>(points, (genes, parent) -> new BinaryChromosome(genes));
    }

    public static MultiPointCrossover<Integer, IntegerChromosome> forInteger(int points) {
        return new MultiPointCrossover<>(points,
                (genes, parent) -> new IntegerChromosome(genes, parent.getLower(), parent.getUpper()));
    }

    public static MultiPointCrossover<Double, FloatChromosome> forFloat(int points) {
        return new MultiPointCrossover<>(points,
                (genes, parent) -> new FloatChromosome(genes, parent.getLower(), parent.getUpper()));
    }

    @Override
    public List<C> crossover(C parent1, C parent2, Random rng) {
        List<G> genes1 = parent1.getChromArray();
        List<G> genes2 = parent2.getChromArray();
        if (genes1.size() != genes2.size())
            throw new IllegalArgumentException("Parents must have the same length");

        List<List<G>> childGenes = swapSegments(genes1, genes2, points, rng);
        List<C> children = new ArrayList<>(2);
        children.add(childBuilder.apply(childGenes.get(0), parent1));
        children.add(childBuilder.apply(childGenes.get(1), parent1));
        return children;
    }

    static <G> List<List<G>> swapSegments(List<G> a, List<G> b, int numPoints, Random rng) {
        int size = a.size();
        List<G> child1 = new ArrayList<>(a);
        List<G> child2 = new ArrayList<>(b);

        int k = Math.min(numPoints, size - 1);
        if (k >= 1) {
            Set<Integer> cutSet = new TreeSet<>();
            while (cutSet.size() < k) cutSet.add(rng.nextInt(size - 1) + 1);
            List<Integer> cuts = new ArrayList<>();
            cuts.add(0);
            cuts.addAll(cutSet);
            cuts.add(size);

            boolean swap = false;
            for (int i = 0; i < cuts.size() - 1; i++) {
                if (swap) {
                    for (int j = cuts.get(i); j < cuts.get(i + 1); j++) {
                        G temp = child1.get(j);
                        child1.set(j, child2.get(j));
                        child2.set(j, temp);
                    }
                }
                swap = !swap;
            }
        }

        List<List<G>> children = new ArrayList<>(2);
        children.add(child1);
        children.add(child2);
        return children;
    }
}
