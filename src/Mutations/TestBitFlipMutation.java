package Mutations;

import Chromosomes.BinaryChromosome;
import java.util.*;

public class TestBitFlipMutation {
    static int failures = 0;
    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) failures++;
    }

    public static void main(String[] args) {
        Random rng = new Random(42);
        BinaryChromosome original = BinaryChromosome.random(20, rng);
        String before = original.toString();

        // rate 0: nothing changes. rate 1: everything flips
        BinaryChromosome none = new BitFlipMutation(0.0, rng).mutate(original);
        check("rate 0 changes nothing", none.toString().equals(before));
        BinaryChromosome all = new BitFlipMutation(1.0, rng).mutate(original);
        boolean allFlipped = true;
        for (int i = 0; i < 20; i++) if (all.get(i).equals(original.get(i))) allFlipped = false;
        check("rate 1 flips every bit", allFlipped);

        // returns a new object and leaves the input untouched
        check("returns a different object", none != original);
        check("input is not modified", original.toString().equals(before));

        // statistics: flipped fraction is close to the rate
        BinaryChromosome big = BinaryChromosome.random(10000, rng);
        BinaryChromosome mutated = new BitFlipMutation(0.1, rng).mutate(big);
        int diff = 0;
        for (int i = 0; i < 10000; i++) if (!big.get(i).equals(mutated.get(i))) diff++;
        check("about 10% of bits flipped (got " + diff / 100.0 + "%)", diff > 900 && diff < 1100);

        // the lecture example: 10101 (21) -> 11100 (28)
        Random fixed = new Random() {
            double[] draws = {0.2, 0.01, 0.5, 0.11, 0.1};
            int k = 0;
            @Override public double nextDouble() { return draws[k++]; }
        };
        BinaryChromosome lecture = new BinaryChromosome(List.of(true, false, true, false, true));
        BinaryChromosome lectureOut = new BitFlipMutation(0.1, fixed).mutate(lecture);
        check("lecture example gives 11100",
              lectureOut.toString().equals("[true, true, true, false, false]"));

        // bad rates are rejected
        boolean threw = false;
        try { new BitFlipMutation(1.5, rng); } catch (IllegalArgumentException e) { threw = true; }
        check("rate above 1 is rejected", threw);

        System.out.println(failures == 0 ? "All checks passed" : failures + " check(s) failed");
    }
}