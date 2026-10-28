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

/**
 * Multi-point crossover for any list-based chromosome: the parents' genes are cut at random points and every
 * second segment is swapped. It builds the children through a function that knows the chromosome type, so the
 * same code serves binary, integer and float chromosomes. Use the factory methods:
 *
 *   MultiPointCrossover.forBinary(2), forInteger(2), forFloat(2)
 *
 * Not for permutations: swapping segments would create duplicates (use OrderCrossover).
 * If there are fewer gaps than requested points, the number of points is reduced to what fits.
 */
public class MultiPointCrossover<G, C extends Chromosome<G>> implements Crossover<C> {
    private final int points;
    private final BiFunction<List<G>, C, C> childBuilder;   // (genes, a parent) -> a new chromosome of the same type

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

        int k = Math.min(numPoints, size - 1);         // there are only size - 1 places to cut
        if (k >= 1) {
            Set<Integer> cutSet = new TreeSet<>();      // distinct and sorted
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

/*

public static <T> List<List<T>> multiPointCrossover(List<T> parent1, List<T> parent2, int numPoints, Random rng) {
        int size = parent1.size();
        List<Integer> points = new ArrayList<>();
        points.add(0);
        for (int i = 0; i < numPoints; i++) {
            int p;
            do {
                p = rng.nextInt(size - 1) + 1;
            } while (points.contains(p));
            points.add(p);
        }
        points.add(size);
        Collections.sort(points);

        List<T> child1Genes = new ArrayList<>(parent1);
        List<T> child2Genes = new ArrayList<>(parent2);

        boolean swap = false;
        for (int i = 0; i < points.size() - 1; i++) {
            int start = points.get(i);
            int end = points.get(i + 1);
            if (swap) {
                for (int j = start; j < end; j++) {
                    T temp = child1Genes.get(j);
                    child1Genes.set(j, child2Genes.get(j));
                    child2Genes.set(j, temp);
                }
            }
            swap = !swap;
        }

        List<List<T>> children = new ArrayList<>();
        children.add(child1Genes);
        children.add(child2Genes);
        return children;
    }

*/