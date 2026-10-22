package Chromosomes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Chromosome<T> {
    protected final List<T> chromArray;
    
    public Chromosome(List<T> genes){
        this.chromArray = new ArrayList<>(genes);
    }

    public int size(){
        return chromArray.size();
    }
    
    public T get(int i) { return chromArray.get(i); }
    public void set(int i, T value) { chromArray.set(i, value); }
    public List<T> getChromArray() { return Collections.unmodifiableList(chromArray); }

    public abstract Chromosome<T> copy();

   // for easier debugging
    @Override
    public String toString() { return chromArray.toString(); }
    
}
