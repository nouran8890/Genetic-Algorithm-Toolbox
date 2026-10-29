# Changes to CVRP and the GA engine

## CVRP (`CVRPProblem`, `Main`)

| Change | Reason |
|---|---|
| Clear exceptions for a missing or malformed file, a missing capacity or dimension, an unsupported edge type, and missing coordinates | A missing file only printed a stack trace, and the program crashed later with a `NullPointerException` that hid the cause |
| Reads `EDGE_WEIGHT_TYPE` (`EUC_2D`, `MAN_2D`) and rounds distances to the nearest integer | The Google example uses Manhattan distances, and TSPLIB rounds to integers, so results are comparable with the example's 6208 |
| The vehicle limit is read from the file (an `N_VEHICLES` line, or `No of trucks` in a comment) instead of a hard-coded 5 | The limit differs per instance (4 for the example). A wrong limit means wrong feasibility |
| Ids are zero-based with the depot as 0, stored in arrays. The parser accepts files whose ids start at 0 or 1 | The required output numbers the depot 0 and customers 1 to n, so no conversion is needed when printing. Standard TSPLIB files start at 1 |
| The decoder cuts into at most `maxVehicles` routes, and the last route takes the overflow | With total demand equal to total capacity, only about 0.5% of random permutations fit into 4 routes with plain next-fit, so the GA had almost no feasible solutions to start from |
| `evaluate` adds a penalty of 10 × the longest distance per unit of overload | A solution that is slightly overloaded now scores better than a badly overloaded one, which gives the GA a direction to improve. The engine's flat +1,000,000 could not do that |
| `isFeasible` checks that no route is overloaded, every customer is visited once, and the route count is within the limit | This is the constraint check the brief asks for in Part 2 |
| The `Random` can be passed to the constructor | Runs can be repeated with a seed, which is needed for the results table |
| `printSolution` rewritten in the required format | The assignment requires it. A checker (`CheckOutput`) validates it automatically |
| `Main` takes a seed, uses population 200 and 1000 generations, and prints the feasibility message on stderr | A tight instance needs more search. Keeping stdout to the solution means the checker can read it directly, and the warning shows when the best solution is infeasible |

## GA engine (`GeneticAlgorithm`, `GAConfig`)

| Change | Reason |
|---|---|
| New config settings (`elitismCount`, `crossoverPoints`, `seed`, `verbose`, `selectionMethod`, `replacementMethod`) and `validate()` | The brief requires configurable hyperparameters with defaults. Elitism and crossover points were hard-coded, and invalid values now fail immediately |
| The engine's `Random` is seeded from `config.seed` | Reproducible runs |
| Mutation operators are created once in the constructor, with one `mutate` helper | The same code was copy-pasted for each child. Now there is one place to add a mutation, and no object creation per child |
| Integer reset mutation is wired into `mutate` | Integer chromosomes previously got no mutation at all |
| A `crossover` helper that uses `config.crossoverPoints` | Cleaner, and the literal 2 is gone |
| `score`, `scoreIndividual`, and `scorePopulation` helpers | The penalty rule is defined in one place |
| The best solution is updated after each replacement, plus a final scoring pass | The last generation's population used to be built and never scored, so a better final solution could be lost |
| The loop variable `T` renamed `gen` | It clashed with the type parameter name and was confusing |
| Optional per-generation logging | The best fitness per generation is useful for tuning and for the report |
| A `main` with OneMax in the engine file | A quick way to run the engine on its own |

## Not done yet

- The engine does not read `selectionMethod` and `replacementMethod`, so roulette and steady-state can't be used.
- Roulette selection needs the fix (it picks the worst individual when fitness is negative, and has almost no pressure on CVRP costs).
- Multi-point crossover can hang on very short chromosomes.
- `Replacement` should call `GeneticAlgorithm.score` instead of repeating the penalty.
- Remove the leftover TODO comments.