import java.util.List;
import java.util.Random;

/**
 * A simple model of a monkey.
 * monkeys age, move, breed, and die.
 * 
 * @author David J. Barnes and Michael Kölling
 * @version 2016.02.29 (2)
 */
public class Monkey extends Animal
{
    // Characteristics shared by all monkeys (class variables).
    private static final double CREATION_PROBABILITY = 0.08;
    // The age at which a monkey can start to breed.
    private static final int BREEDING_AGE = 5;
    // The age to which a monkey can live.
    private static final int MAX_AGE = 60;
    // The likelihood of a monkey breeding.
    private static final double BREEDING_PROBABILITY = 0.5;
    // The maximum number of births.
    private static final int MAX_LITTER_SIZE = 5;
    // A shared random number generator to control breeding.
    private static final Random rand = Randomizer.getRandom();
    
    //max foodValue of animal
    private static final int MAX_FOOD_LEVEL= PredatorPrey.getFoodValue(Plant.class);
    
    // likelihood of dispersing seed
    private static double SEED_DISPERSION_PROBABILITY=0.4;
    // Individual characteristics (instance fields).
    
    // The monkey's age.
    private int age;
    private int foodLevel;

    /**
     * Create a new monkey. A monkey may be created with age
     * zero (a new born) or with a random age.
     * 
     * @param randomAge If true, the monkey will have a random age.
     * @param field The field currently occupied.
     * @param location The location within the field.
     */
    public Monkey(boolean randomAge, Field field, Location location)
    {
        super(field, location);
        if(randomAge) {
            age = rand.nextInt(MAX_AGE);
            foodLevel = rand.nextInt(PredatorPrey.getFoodValue(Plant.class));
        }
        else {
            age = 0;
            foodLevel = PredatorPrey.getFoodValue(Plant.class);
        }
    }
    public static double getCreationProbability(){
        return CREATION_PROBABILITY;
    }
    /**
     * changes the food level of the animal
     * @param the value received after consuming given prey
     */
    public void setFoodLevel(int foodValue){
        foodLevel=foodValue;
    }
    
    /**
     * This is what the monkey does most of the time - it runs 
     * around. Sometimes it will breed or die of old age.
     * The monkey is a plant eater and may disperse seeds after
     * eating the plant
     * @param newmonkeys A list to return newly born monkeys.
     */
    public void act(List<LivingBeing> newMonkeysAndPlants,int hour)
    {
        incrementAge();
        incrementHunger();
        if(isAlive()) {
            if(findMate(getLocation(),this)){
                giveBirth(newMonkeysAndPlants);
            }            
            
            // Try to move into a free location.
            Location newLocation=null;
            if (isEatingTime(hour) && isHungry()){
                //System.out.println("food level is : "+foodLevel);
                newLocation = findFood(this);  // Move towards a source of food if found.
                if (newLocation!=null){
                    setLocation(newLocation);
                }
                disperseSeeds(newMonkeysAndPlants);
            }
            
            newLocation = getField().freeAdjacentLocation(getLocation());
            if(newLocation!=null){          //still move to a new location irrespective of whether food was found 
                setLocation(newLocation);
            }else{
                setDead();  //overcrowding
                //System.out.println("died overcrowded");
            }
        }
    }
    
     private void disperseSeeds(List<LivingBeing> newPlants){
        Field field = getField();
        List<Location> free = field.getFreeAdjacentLocations(getLocation());
        int newSeeds=Plant.getNumberOfSeeds();
        if(rand.nextDouble()<=SEED_DISPERSION_PROBABILITY){ // if animal will disperse seed or not
            for (int s=0; s<newSeeds && free.size()>0;s++){
                Location loc= free.remove(0);
                Plant plant= new Plant(false,field,loc);
                System.out.println("new plant added by monkey");
                newPlants.add(plant);
            }
        }
    }

    /**
     * Increase the age.
     * This could result in the monkey's death.
     */
    private void incrementAge()
    {
        age++;
        if(age > MAX_AGE) {
            setDead();
        }
    }
    
    /**
     * Check whether or not this monkey is to give birth at this step.
     * New births will be made into free adjacent locations.
     * @param newmonkeys A list to return newly born monkeys.
     */
    private void giveBirth(List<LivingBeing> newmonkeys)
    {
        // New monkeys are born into adjacent locations.
        // Get a list of adjacent free locations.
        Field field = getField();
        List<Location> free = field.getFreeAdjacentLocations(getLocation());
        int births = breed();
        for(int b = 0; b < births && free.size() > 0; b++) {
            Location loc = free.remove(0);
            Monkey young = new Monkey(false, field, loc);
            //System.out.println("new " +this.getClass().getSimpleName()+"born in location "+ loc.getRow() + " "+loc.getCol());
            newmonkeys.add(young);
        }
    }
    /**
     * Make this monkey more hungry. This could result in the monkey's death.
     */
    private void incrementHunger()
    {
        foodLevel--;
        if(foodLevel <= 0) {
            setDead();
        }
    }
    
    private int getFoodLevel(){
        return foodLevel;
    }
    
    private boolean isHungry(){
        return getFoodLevel()<=(0.35)* MAX_FOOD_LEVEL;
    }
    
    private boolean isEatingTime(int hour){
        return ((hour>=9 && hour<=24)||(hour>=0 && hour<=4));
    }
        
    /**
     * Generate a number representing the number of births,
     * if it can breed.
     * @return The number of births (may be zero).
     */
    private int breed()
    {
        int births = 0;
        if(canBreed() && rand.nextDouble() <= BREEDING_PROBABILITY) {
            //System.out.println("breeding will happen");
            births = rand.nextInt(MAX_LITTER_SIZE) + 1;
        }else{
            //System.out.println("no breeding will happen");
        }
        return births;
    }

    /**
     * A monkey can breed if it has reached the breeding age.
     * @return true if the monkey can breed, false otherwise.
     */
    private boolean canBreed()
    {
        return age >= BREEDING_AGE;
    }
}
