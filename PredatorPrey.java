import java.util.HashMap;
import java.util.Set;
/**
 * this stores the predator and prey relationships between classes and also the food value of each prey
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class PredatorPrey
{
    //HashMap storing the preys of each predator
    private static final HashMap<Class <? extends Animal>,Set<Object>> preys= new HashMap<>();
    //HashMap storing the food value of each prey
    private static final HashMap<Class <? extends Animal>,Integer> preyFoodValue= new HashMap<>();
    
    static{
        preys.put(Anaconda.class,Set.of(Rabbit.class));
        preys.put(Jaguar.class,Set.of(Rabbit.class));
        
        preyFoodValue.put(Rabbit.class,9);
        preyFoodValue.put(Anaconda.class,12);
        preyFoodValue.put(Jaguar.class,12);
    }
    
    /**
     * checks whether a given animal can eat another one
     * @param predator- the animal going to eat, livingBeing- animal to be eaten
     */
    public static boolean canEat(Class<? extends Animal> predator, Object livingBeing ){
        if(livingBeing ==null){
            return false;
        }
        return preys.get(predator).contains(livingBeing.getClass());
    }
    
    /**
     * returns food value associated with prey
     * @param prey the animal being eaten
     */
    public static int getFoodValue(Class<? extends Animal> prey){
        return preyFoodValue.get(prey);
    }
}
