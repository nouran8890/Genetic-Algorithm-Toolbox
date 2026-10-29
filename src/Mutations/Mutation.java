package Mutations;


public interface Mutation<T> {
    T mutate(T chromosome);
}
