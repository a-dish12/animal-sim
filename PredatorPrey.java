import java.util.HashMap;
import java.util.Set;
/**
 * A model for the predator and prey relationships between predators and their respective preys.
 * Also responsible for storing food values of preys.
 *
 * @author Yakshdevsing Boodhun and Melrin D'mello
 * @version 2025.02.18
 */
public class PredatorPrey
{
    //HashMap storing the preys of each predator
    private static final HashMap<Class <? extends LivingBeing>,Set<Object>> preys= new HashMap<>();
    //HashMap storing the food value of each prey
    private static final HashMap<Class <? extends LivingBeing>,Integer> preyFoodValue= new HashMap<>();
    
    static{
        preys.put(HarpyEagle.class,Set.of(Monkey.class,Sloth.class));
        preys.put(Jaguar.class,Set.of(Monkey.class,Capybara.class,Sloth.class,HarpyEagle.class));
        preys.put(Monkey.class,Set.of(Plant.class));
        preys.put(Capybara.class,Set.of(Plant.class));
        preys.put(Sloth.class,Set.of(Plant.class));
        
        
        preyFoodValue.put(Sloth.class,15);
        preyFoodValue.put(Capybara.class,20);
        preyFoodValue.put(Monkey.class,13);
        preyFoodValue.put(Plant.class,10);
        preyFoodValue.put(HarpyEagle.class,13);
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
    public static int getFoodValue(Class<? extends LivingBeing> prey){
        return preyFoodValue.get(prey);
    }
}
