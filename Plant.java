import java.util.List;
import java.util.Random;

/**
 * A model of plants in the simulation.
 * Plants can age and die. Plant breeding is done in other 
 * animal classes and is done so by seed spreading.
 *
 * @author Yakshdevsing Boodhun and Melrin D'mello
 * @version 2025.02.18
 */
public class Plant extends LivingBeing
{
    // plant creation probability
    private static final double CREATION_PROBABILITY = 0.09;
    //max age of plant
    private static final int MAX_AGE = 70;
    
    private static final int MAX_NEW_SEEDS=4;
    
    
    private static final Random rand = Randomizer.getRandom();
    private int age;
    private int foodLevel;

    /**
     * Constructor for objects of class Plant
     */
    public Plant(boolean randomAge,Jungle jungle, Location location)
    {
       super(jungle, location);
       age = 0;
       if(randomAge) {
            age = rand.nextInt(MAX_AGE);
       }
    }
    
    public static int getNumberOfSeeds(){
        return rand.nextInt(MAX_NEW_SEEDS);
    }
    
    
    /**
     * returns the creation probability
     */
    public static double getCreationProbability(){
        return CREATION_PROBABILITY;
    }
    
    
    public void setFoodLevel(int foodValue){
        
    }
    
    public void act(List<LivingBeing> newPlants,int hour){
        Weather currentWeather = super.getJungle().getWeather();
        if((currentWeather == Weather.RAINY || currentWeather == Weather.SUNNY) && isEatingTime(hour)) {
            incrementAge();
        }
        else{
            System.out.println("Currently foggy or windy hence cannot grow...");
        }
    }
    
    public boolean isEatingTime(int hour){
        return (hour>=6 && hour<=18);
    }
    
    private void incrementAge()
    {
        age++;
        if(age > MAX_AGE) {
            setDead();
        }
    }
}
