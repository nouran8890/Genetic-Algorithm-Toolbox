public class GAConfig {
    public int popSize;
    public int generations;
    public double crossoverRate;
    public double mutationRate;
    public int tournamentSize;
    public int elitismCount = 2;
    public int crossoverPoints = 2;
    public long seed = -1;            // -1 means a random seed
    public boolean verbose = false;

    public String selectionMethod = "tournament";
    public String replacementMethod = "generational";

    public GAConfig() {
        this.popSize = 100;
        this.generations = 500;
        this.crossoverRate = 0.8;
        this.mutationRate = 0.1;
        this.tournamentSize = 3;
    }

    public GAConfig(int popSize, int generations, double crossoverRate, double mutationRate, int tournamentSize) {
        this.popSize = popSize;
        this.generations = generations;
        this.crossoverRate = crossoverRate;
        this.mutationRate = mutationRate;
        this.tournamentSize = tournamentSize;
    }

    public void validate() {
        if (popSize < 2) throw new IllegalArgumentException("popSize must be at least 2");
        if (generations < 1) throw new IllegalArgumentException("generations must be at least 1");
        if (!(crossoverRate >= 0 && crossoverRate <= 1)) throw new IllegalArgumentException("crossoverRate must be in [0,1]");
        if (!(mutationRate >= 0 && mutationRate <= 1)) throw new IllegalArgumentException("mutationRate must be in [0,1]");
        if (elitismCount < 0 || elitismCount >= popSize) throw new IllegalArgumentException("elitismCount must be in [0, popSize)");
        if (tournamentSize < 1 || tournamentSize > popSize) throw new IllegalArgumentException("tournamentSize must be in [1, popSize]");
        if (crossoverPoints < 1) throw new IllegalArgumentException("crossoverPoints must be at least 1");
        if (selectionMethod == null ||
                !(selectionMethod.equalsIgnoreCase("tournament") || selectionMethod.equalsIgnoreCase("roulette"))) {
            throw new IllegalArgumentException("selectionMethod must be \"tournament\" or \"roulette\"");
        }
        if (replacementMethod == null ||
                !(replacementMethod.equalsIgnoreCase("generational") || replacementMethod.equalsIgnoreCase("steadyState"))) {
            throw new IllegalArgumentException("replacementMethod must be \"generational\" or \"steadyState\"");
        }
    }
}