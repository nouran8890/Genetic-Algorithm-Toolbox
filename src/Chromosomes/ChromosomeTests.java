// package Chromosomes;

// import java.util.*;

// public class ChromosomeTests {
//     static int failures = 0;

//     static void check(String name, boolean ok) {
//         System.out.println((ok ? "PASS  " : "FAIL  ") + name);
//         if (!ok) failures++;
//     }

//     public static void main(String[] args) {
//         Random rng = new Random(42);

//         // creation
//         BinaryChromosome bin = BinaryChromosome.random(10, rng);
//         IntegerChromosome in = IntegerChromosome.random(10, 0, 5, rng);
//         FloatChromosome fl = FloatChromosome.random(10, -1.0, 1.0, rng);
//         PermutationChromosome perm = PermutationChromosome.random( 1, 10, rng);
//         System.out.println(bin + "\n" + in + "\n" + fl + "\n" + perm);

//         // bounds (a big sample catches off-by-one errors)
//         IntegerChromosome big = IntegerChromosome.random(1000, 0, 2, rng);
//         int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
//         for (int i = 0; i < big.size(); i++) {
//             min = Math.min(min, big.get(i));
//             max = Math.max(max, big.get(i));
//         }
//         check("integer stays in [0,2] and reaches both ends", min == 0 && max == 2);

//         FloatChromosome bigF = FloatChromosome.random(1000, -1.0, 1.0, rng);
//         double fMin = Collections.min(bigF.getChromArray()), fMax = Collections.max(bigF.getChromArray());
//         check("float stays in [-1,1]", fMin >= -1.0 && fMax <= 1.0);

//         // permutation validity
//         Set<Integer> seen = new HashSet<>(perm.getChromArray());
//         check("permutation has 10 distinct values", seen.size() == 10 && perm.size() == 10);
//         check("permutation values are 1..10", Collections.min(seen) == 1 && Collections.max(seen) == 10);

//         // deep copy: change the copy, the original must not change
//         BinaryChromosome b2 = bin.copy();
//         b2.set(0, !b2.get(0));
//         check("binary copy is independent", !bin.get(0).equals(b2.get(0)));

//         IntegerChromosome i2 = in.copy();
//         int newInt = in.get(0) == 0 ? 1 : 0;           // always in [0,5] and different from the original
//         i2.set(0, newInt);
//         check("integer copy is independent", !in.get(0).equals(i2.get(0)));
        
//         FloatChromosome f2 = fl.copy();
//         double newFloat = fl.get(0) > 0 ? fl.get(0) - 0.5 : fl.get(0) + 0.5;   // stays in [-1,1], always different
//         f2.set(0, newFloat);
//         check("float copy is independent", !fl.get(0).equals(f2.get(0)));

//         PermutationChromosome p2 = perm.copy();
//         p2.swap(0, 1);
//         check("permutation copy is independent", !perm.get(0).equals(p2.get(0)));
  
//         // same seed, same result (so experiments are reproducible)
//         check("same seed gives same chromosome",
//               BinaryChromosome.random(10, new Random(7)).toString()
//                   .equals(BinaryChromosome.random(10, new Random(7)).toString()));


//         boolean threw = false;
//         try { new IntegerChromosome(List.of(1, 99), 0, 5); } catch (IllegalArgumentException e) { threw = true; }
//         check("integer constructor rejects out-of-bounds gene", threw);

//         threw = false;
//         try { perm.set(0, 5); } catch (UnsupportedOperationException e) { threw = true; }
//         check("permutation set() is disabled", threw);

//         threw = false;
//         try { new PermutationChromosome(List.of(1, 1, 3), 1, 3); } catch (IllegalArgumentException e) { threw = true; }
//         check("permutation constructor rejects duplicates", threw);

//         // set rejects out-of-bounds on integer and float
//         threw = false;
//         try { in.set(0, 999); } catch (IllegalArgumentException e) { threw = true; }
//         check("integer set() rejects out-of-bounds", threw);

//         threw = false;
//         try { fl.set(0, 99.0); } catch (IllegalArgumentException e) { threw = true; }
//         check("float set() rejects out-of-bounds", threw);

//         System.out.println(failures == 0 ? "All checks passed" : failures + " check(s) failed");
//     }
// }