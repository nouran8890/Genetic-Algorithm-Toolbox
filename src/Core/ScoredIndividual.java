package Core;

public class ScoredIndividual<T> implements Comparable<ScoredIndividual<T>> {
    public double fitness;
    public T chromosome;

    public ScoredIndividual(double fitness, T chromosome) {
        this.fitness = fitness;
        this.chromosome = chromosome;
    }

    @Override
    public int compareTo(ScoredIndividual<T> other) {
        return Double.compare(this.fitness, other.fitness);
    }
}
