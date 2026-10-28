package Core;
 
import java.util.Random;
 
public class GAConfig {
    public int popSize = 100;
    public int generations = 500;
    public double crossoverRate = 0.8;       
    public double mutationRate = 0.1;       
    public int tournamentSize = 3;
    public int elitismCount = 2;             
    public int crossoverPoints = 2;          
    public long seed = -1;                  
    public boolean verbose = false;         
    public String selectionMethod = "tournament";
    public String replacementMethod = "generational";
 
    public GAConfig() { }
 
    public GAConfig(int popSize, int generations, double crossoverRate, double mutationRate, int tournamentSize) {
        this.popSize = popSize;
        this.generations = generations;
        this.crossoverRate = crossoverRate;
        this.mutationRate = mutationRate;
        this.tournamentSize = tournamentSize;
    }
 
    /** The one Random to share between the problem, the operators and the engine, so a seed reproduces a whole run. */
    public Random newRandom() {
        return seed >= 0 ? new Random(seed) : new Random();
    }
 
    public void validate() {
        if (popSize < 2) throw new IllegalArgumentException("popSize must be at least 2");
        if (generations < 1) throw new IllegalArgumentException("generations must be at least 1");
        if (!(crossoverRate >= 0 && crossoverRate <= 1)) throw new IllegalArgumentException("crossoverRate must be in [0,1]");
        if (!(mutationRate >= 0 && mutationRate <= 1)) throw new IllegalArgumentException("mutationRate must be in [0,1]");
        if (tournamentSize < 1) throw new IllegalArgumentException("tournamentSize must be at least 1");
        if (elitismCount < 0 || elitismCount >= popSize) throw new IllegalArgumentException("elitismCount must be in [0, popSize)");
        if (crossoverPoints < 1) throw new IllegalArgumentException("crossoverPoints must be at least 1");
        if (!selectionMethod.equals("tournament") && !selectionMethod.equals("roulette"))
            throw new IllegalArgumentException("Unknown selectionMethod: " + selectionMethod);
        if (!replacementMethod.equals("generational") && !replacementMethod.equals("steadyState"))
            throw new IllegalArgumentException("Unknown replacementMethod: " + replacementMethod);
    }
}

