import java.util.HashMap;
import java.util.Set;
/**
 * Write a description of class PredatorPrey here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class PredatorPrey
{
    // instance variables - replace the example below with your own
    private static final HashMap<Class <? extends Animal>,Set<Object>> preys= new HashMap<>();
    private static final HashMap<Class <? extends Animal>,Integer> preyFoodValue= new HashMap<>();
    
    static{
        preys.put(Anaconda.class,Set.of(Rabbit.class));
        preys.put(Jaguar.class,Set.of(Rabbit.class));
        
        preyFoodValue.put(Rabbit.class,9);
        preyFoodValue.put(Anaconda.class,12);
        preyFoodValue.put(Jaguar.class,12);
    }

    public static boolean canEat(Class<? extends Animal> predator, Object livingBeing ){
        if(livingBeing ==null){
            return false;
        }
        return preys.get(predator).contains(livingBeing.getClass());
    }
    public static int getFoodValue(Class<? extends Animal> prey){
        return preyFoodValue.get(prey);
    }
}
