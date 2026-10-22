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