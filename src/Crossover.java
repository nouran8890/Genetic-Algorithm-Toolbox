import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import java.util.Collections;
import Chromosomes.*;

public class Crossover {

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
}