package Selections;
 
import Core.ScoredIndividual;
import java.util.List;
import java.util.Random;

public interface Selection<T> {
    
    
    
     T select(List<ScoredIndividual<T>> scoredPopulation, Random rng);

    
}

