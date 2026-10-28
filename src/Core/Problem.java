package Core;

public interface Problem<T> {
    T createChromosome();

    double evaluate(T chromosome);

    boolean isFeasible(T chromosome);
}
