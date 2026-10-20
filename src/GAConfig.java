public class GAConfig {
    public int popSize;
    public int generations;
    public double crossoverRate;
    public double mutationRate;
    public int tournamentSize;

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
}