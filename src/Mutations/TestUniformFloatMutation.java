package Mutations;

import Chromosomes.FloatChromosome;
import java.util.*;

public class TestUniformFloatMutation {
    static int failures = 0;
    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) failures++;
    }

    public static void main(String[] args) {
        Random rng = new Random(42);
        FloatChromosome original = FloatChromosome.random(20, -1.0, 1.0, rng);
        String before = original.toString();

        // rate 0: nothing changes
        FloatChromosome none = new UniformFloatMutation(0.0, rng).mutate(original);
        check("rate 0 changes nothing", none.toString().equals(before));

        // returns a new object, input untouched
        UniformFloatMutation always = new UniformFloatMutation(1.0, rng);
        FloatChromosome m = always.mutate(original);
        check("returns a different object", m != original);
        check("input is not modified", original.toString().equals(before));

        // rate 1: practically every gene moves
        int changed = 0;
        for (int i = 0; i < 20; i++) if (!original.get(i).equals(m.get(i))) changed++;
        check("rate 1 changes (almost) every gene, got " + changed + "/20", changed >= 18);

        // bounds: chain many mutations, including genes sitting exactly on the bounds
        FloatChromosome edge = new FloatChromosome(List.of(-1.0, 1.0, 0.0, -1.0, 1.0), -1.0, 1.0);
        boolean inBounds = true;
        try {
            for (int t = 0; t < 20000; t++) {
                edge = always.mutate(edge);
                for (int i = 0; i < edge.size(); i++)
                    if (edge.get(i) < -1.0 || edge.get(i) > 1.0) inBounds = false;
            }
        } catch (RuntimeException e) {
            inBounds = false;
            System.out.println("exception: " + e.getMessage());
        }
        check("20000 chained mutations stay in [-1,1] with no exceptions", inBounds);

        // statistics on 10000 genes at the midpoint: ~pm of genes change, ~half go each way
        List<Double> mid = new ArrayList<>(Collections.nCopies(10000, 0.0));
        FloatChromosome big = new FloatChromosome(mid, -1.0, 1.0);
        FloatChromosome bigM = new UniformFloatMutation(0.1, rng).mutate(big);
        int diff = 0, up = 0, down = 0;
        for (int i = 0; i < 10000; i++) {
            double d = bigM.get(i) - big.get(i);
            if (d != 0) { diff++; if (d > 0) up++; else down++; }
        }
        check("about 10% of genes mutated (got " + diff / 100.0 + "%)", diff > 900 && diff < 1100);
        check("moves both directions roughly equally (up " + up + ", down " + down + ")",
              up > 0.4 * diff && down > 0.4 * diff);

        // moves never exceed the distance to the bound on that side (0.0 -> max 1.0 either way)
        boolean stepsOk = true;
        for (int i = 0; i < 10000; i++)
            if (Math.abs(bigM.get(i)) > 1.0) stepsOk = false;
        check("no step leaves the range", stepsOk);

        // bad rates rejected
        boolean threw = false;
        try { new UniformFloatMutation(-0.1, rng); } catch (IllegalArgumentException e) { threw = true; }
        check("negative rate is rejected", threw);
        threw = false;
        try { new UniformFloatMutation(Double.NaN, rng); } catch (IllegalArgumentException e) { threw = true; }
        check("NaN rate is rejected", threw);

        System.out.println(failures == 0 ? "All checks passed" : failures + " check(s) failed");
    }
}