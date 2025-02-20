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
    private static final int MAX_AGE = 30;
    // max number of seeds that can be dispersed by animal
    private static final int MAX_NEW_SEEDS=5;

    private static final int MAX_FOOD_LEVEL= 20;

    private static final int MAX_WATER_LEVEL=20;
    
    
    private static final Random rand = Randomizer.getRandom();
    private int age;
    private int foodLevel;
    private int waterLevel;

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
       foodLevel=20;
       waterLevel=20;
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
        foodLevel=foodValue;
    }
    
      public void setWaterLevel(int water){
        waterLevel=water;
    }
    
    public void act(List<LivingBeing> newPlants){
        incrementHunger();
        incrementAge();
        if(isAlive()){
            Jungle currentJungle = super.getJungle();
            Weather currentWeather = currentJungle.getWeather();

            if (currentWeather==Weather.RAINY){             // if rains, water level is maxed, else decrease water level
                setWaterLevel( MAX_WATER_LEVEL);
                //System.out.println("raining, "+this+": water level is "+this.getWaterLevel()+ " food level is "+this.getFoodLevel());
            }else{
                decrementWaterLevel();
                //System.out.println("decrementing water level for "+ this);
            }

            if(getWaterLevel()>0&&isEatingTime(currentJungle.getHour())){       // check if water and sun available
                if(getFoodLevel()<(0.45*MAX_FOOD_LEVEL)){
                    setFoodLevel(MAX_FOOD_LEVEL);                      // increment food level
                    //System.out.println("incrementing food level for "+this);
                }
            }
            //System.out.println(this +": water level is "+this.getWaterLevel()+ " food level is "+this.getFoodLevel());
        }
    }
    
     /**
     * reduces water level
     */
    private void decrementWaterLevel(){
        waterLevel--;
    }

    /**
     * Make this plant more hungry. This could result in the plant's death.
     */
    private void incrementHunger()
    {
        foodLevel--;
        if(foodLevel <= 0) {
            setDead();
            //System.out.println(this +"died of hunger");
        }
    }

    public int getFoodLevel(){
        return foodLevel;
    }

    public int getWaterLevel(){
        return waterLevel;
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
