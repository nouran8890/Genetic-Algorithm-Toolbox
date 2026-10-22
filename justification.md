# WIP: not to be submitted with this format, I am writing as I code

# Justifications for Design Choices

## Nouran Mahmoud 20231220

### Chromosome representations

- Chromosome is an abstract generic class `Chromosome<T>`, not an interface, because all representations share the same state (the gene list) and the same methods (`size`, `get`, `set`, `getChromArray`, `toString`), so they are written once. Only `copy()` is abstract, because the base class doesn't know which subclass to build.
- Genes are stored in a `List<T>` so the shared code works for every type. Generics can't use primitives, so genes are boxed (`Boolean`, `Integer`, `Double`). This costs a little memory and speed, which I accepted to avoid duplicated code.
- Binary genes are `Boolean` rather than int, because a boolean can only be true or false, so there is no need to check that values are 0 or 1.
- Permutation is a fourth representation added for CVRP (the brief requires binary, integer and float). It is a separate class, not a subclass of the integer one, because integer mutations (changing a single gene) would break its validity.

### Creating and copying

- Each class has two ways to build a chromosome: a constructor from existing genes (used by `copy`, crossover and mutation), and a static `random(...)` factory (used by `Problem.createChromosome()`).
- `random` receives the `Random` as an argument, so runs can be seeded and reproduced.
- The constructor copies the list it receives, so nothing outside holds a reference to the chromosome's internal list. This also makes `copy()` a deep copy, since `Boolean`, `Integer` and `Double` are immutable.

### Bounds and validity

- Integer and float chromosomes store `lower` and `upper` as `private final` with getters. Mutations need them later (for example Gaussian clamping), and `random` and `copy` pass them along.
- Constructors throw `IllegalArgumentException` for bad bounds or genes outside them. The permutation constructor also checks that the size is `upper - lower + 1` and that no value repeats. The constructors are also called by crossover, mutation and `copy`, so a bug in another module fails immediately where it happens, instead of showing up later as a wrong fitness value.
- `set` in the integer and float classes rejects out-of-bounds values (float also rejects NaN), so a mutation can't produce an invalid chromosome.
- Permutation validity depends on all genes together, so any single-gene `set` creates a duplicate. `set` throws `UnsupportedOperationException`, and the only in-place change is `swap(i, j)`, which always keeps the permutation valid. Operators that build a whole new permutation (like crossover) go through the validating constructor.
- Permutation values run from `lower` to `upper`, so the same class works whether CVRP numbers customers from 0 or 1.
- `getChromArray()` returns an unmodifiable view, so callers can't skip the checks above by editing the list directly.


### Mutation

- `Mutation<C extends Chromosome<?>>` is an interface with one method, `C mutate(C chromosome)`. Each operator names the chromosome type it works on, so the compiler rejects, for example, bit-flip on a float chromosome.
- Operators never modify their input. `mutate` copies the chromosome, changes the copy and returns it. The engine keeps references to chromosomes (for example the best solution found), so editing in place would silently change them.
- Each operator receives its rate `pm` and the shared `Random` in its constructor and applies the rate itself. The engine calls `mutate` on every offspring and does not pre-select chromosomes, because selecting in the engine as well would apply the rate twice (a gene would flip with probability about `pm` squared). The constructors reject rates outside [0, 1], including NaN.
- Bit-flip (binary): for each gene, draw `r` in [0, 1) and flip the gene if `r <= pm`, as in the lecture. The lecture's usual range for `pm` is 0.001 to 0.1.
- Swap (permutation): the rate applies once per chromosome, not per gene, because a permutation can't change a single gene without creating a duplicate (lecture slide). The two positions are distinct and uniformly chosen: the second index is drawn from `size - 1` values and shifted up by one if it is at or above the first.
- Uniform (float): for each gene, with probability `pm`, choose left or right with equal chance and move by a uniform random distance up to the gap to that bound. The result is within bounds by construction, and a clamp only guards against floating-point rounding. A gene sitting on a bound can only move inward.
- One mutation per representation, except integer: the brief asks for three methods. Insert and inversion were not chosen because they work on the same representation as swap. Non-uniform float mutation was not implemented.

### Testing

- Each chromosome class and each mutation has a test `main` with checks: rate 0 changes nothing, rate 1 changes everything possible, the input is never modified, results stay valid or in bounds, the observed rate matches `pm`, and the same seed gives the same result.