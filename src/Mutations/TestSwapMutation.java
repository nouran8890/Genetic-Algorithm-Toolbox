package Mutations;

import Chromosomes.PermutationChromosome;
import java.util.*;

public class TestSwapMutation {
    static int failures = 0;
    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) failures++;
    }

    static int countDiffs(PermutationChromosome a, PermutationChromosome b) {
        int d = 0;
        for (int i = 0; i < a.size(); i++) if (!a.get(i).equals(b.get(i))) d++;
        return d;
    }

    static boolean isValid(PermutationChromosome p, int lower, int upper) {
        Set<Integer> s = new HashSet<>(p.getChromArray());
        return s.size() == upper - lower + 1 && Collections.min(s) == lower && Collections.max(s) == upper;
    }

    public static void main(String[] args) {
        Random rng = new Random(42);
        PermutationChromosome original = PermutationChromosome.random(1, 10, rng);
        String before = original.toString();

        // rate 0: nothing changes
        PermutationChromosome none = new SwapMutation(0.0, rng).mutate(original);
        check("rate 0 changes nothing", none.toString().equals(before));

        // rate 1: exactly two positions change, every time (needs two distinct positions)
        boolean alwaysTwo = true, alwaysValid = true;
        SwapMutation always = new SwapMutation(1.0, rng);
        for (int t = 0; t < 1000; t++) {
            PermutationChromosome m = always.mutate(original);
            if (countDiffs(original, m) != 2) alwaysTwo = false;
            if (!isValid(m, 1, 10)) alwaysValid = false;
        }
        check("rate 1 changes exactly two positions in 1000 trials", alwaysTwo);
        check("result is always a valid permutation of 1..10", alwaysValid);

        // works when values start at 0 (positions are not values)
        PermutationChromosome zeroBased = PermutationChromosome.random(0, 9, rng);
        boolean zeroOk = true;
        for (int t = 0; t < 1000; t++)
            if (!isValid(always.mutate(zeroBased), 0, 9)) zeroOk = false;
        check("works with values 0..9 without exceptions", zeroOk);

        // returns a new object, input untouched
        PermutationChromosome m = always.mutate(original);
        check("returns a different object", m != original);
        check("input is not modified", original.toString().equals(before));

        // every position can be chosen (catches the index off-by-one)
        PermutationChromosome small = PermutationChromosome.random(1, 5, rng);
        Set<Integer> touched = new HashSet<>();
        for (int t = 0; t < 500; t++) {
            PermutationChromosome mm = always.mutate(small);
            for (int i = 0; i < 5; i++) if (!small.get(i).equals(mm.get(i))) touched.add(i);
        }
        check("every position 0..4 gets swapped at some point", touched.size() == 5);

        // statistics: rate applies once per chromosome
        SwapMutation sometimes = new SwapMutation(0.3, rng);
        int mutated = 0;
        for (int t = 0; t < 10000; t++)
            if (countDiffs(original, sometimes.mutate(original)) > 0) mutated++;
        check("about 30% of chromosomes mutated (got " + mutated / 100.0 + "%)",
              mutated > 2700 && mutated < 3300);

        // tiny chromosome: nothing to swap, no exception
        PermutationChromosome one = PermutationChromosome.random(5, 5, rng);
        check("size 1 is returned unchanged", always.mutate(one).toString().equals(one.toString()));

        // bad rates rejected
        boolean threw = false;
        try { new SwapMutation(1.5, rng); } catch (IllegalArgumentException e) { threw = true; }
        check("rate above 1 is rejected", threw);
        threw = false;
        try { new SwapMutation(Double.NaN, rng); } catch (IllegalArgumentException e) { threw = true; }
        check("NaN rate is rejected", threw);

        System.out.println(failures == 0 ? "All checks passed" : failures + " check(s) failed");
    }
}