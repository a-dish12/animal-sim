import java.util.List;
import java.util.Iterator;
import java.util.Random;

/**
 * A simple model of a Harpy Eagle.
 * Harpy eagles age, move, eat, and die.
 * 
 * @author David J. Barnes, Michael Kölling, Yakshdevsing Boodhun and Melrin D'mello
 * @version 2025.02.18
 */
public class HarpyEagle extends Animal
{
    // Characteristics shared by all harpy eagles (class variables).
    
    // The probability of creating a harpy eagle in a cell on the grid when populating.
    private static final double CREATION_PROBABILITY = 0.05;
    // The age at which a harpy eagle can start to breed.
    private static final int BREEDING_AGE =10;
    // The age to which a harpy eagle can live.
    private static final int MAX_AGE = 27;
    // The likelihood of a harpy eagle breeding.
    private static final double BREEDING_PROBABILITY = 0.3;
    // The maximum number of births.
    private static final int MAX_LITTER_SIZE = 3;
    // A shared random number generator to control breeding.
    private static final Random rand = Randomizer.getRandom();
    // The maximum food value a harpy eagle can attain from eating.
    private static final int MAX_FOOD_LEVEL= PredatorPrey.getFoodValue(Sloth.class);
    
    // Individual characteristics (instance fields).
    // The harpy eagle's age.
    private int age;
    // The harpy eagle's food level.
    private int foodLevel;

    /**
     * Create a Harpy Eagle. A Harpy Eagle can be created as a new born (age zero
     * and not hungry) or with a random age and food level.
     * 
     * @param randomAge If true, the Harpy Eagle will have random age and hunger level.
     * @param jungle The jungle currently occupied.
     * @param location The location within the jungle.
     */
    public HarpyEagle(boolean randomAge, Jungle jungle, Location location)
    {
        super(jungle, location);
        if(randomAge) {
            age = rand.nextInt(MAX_AGE);
            foodLevel = rand.nextInt(PredatorPrey.getFoodValue(Sloth.class));
        }
        else {
            age = 0;
            foodLevel = PredatorPrey.getFoodValue(Sloth.class);
        }
    }
    
    public static double getCreationProbability() {
        return CREATION_PROBABILITY;
    }
    
    public boolean isHungry(){
        return getFoodLevel()<=(0.35)* MAX_FOOD_LEVEL;
    }
    
      private int getFoodLevel(){
        return foodLevel;
    }
    
    /**
     * This is what the Harpy Eagle does most of the time: it hunts for
     * preys. In the process, it might breed, die of hunger,
     * or die of old age.
     * @param newHarpyEagles A list to return newly born Harpy Eagles.
     */
     public void act(List<LivingBeing> newHarpyEagles)
    {
        incrementAge();
        incrementHunger();
        dehydrate();

        if(isAlive()) {
            checkIfInfected();
            if(isAlive()){
                attemptToMate(getLocation(),this,newHarpyEagles);
                checkIfShouldEat();
                if(isThirsty()){            // move towards water only

                    Location nextLocation=findWater();
                    if(nextLocation==null){
                        setDead();
                        return;
                    }else{
                        if(getJungle().getObjectAt(nextLocation)instanceof Water){  // water in adjacent cells
                            increaseWaterLevel();
                            resetNearestWaterCoordinates();         // when the animal gets thirsty again, find new nearestWaterBodyCoordinates
                        }else{
                            setLocation(nextLocation);              // if water not found, go towards the water body coordinate
                        }
                    }

                }else{
                    checkIfCanMove();
                }

            }

        }



    }



    /**
     * helper function for act, checks if harpy eagle should eat
     * in this case will also check if can move since harpy eagles
     * will only move to eat
     */
    private void checkIfShouldEat(){
        if (isEatingTime(getJungle().getHour()) && isHungry()){
            findFood(this);  // Move towards a source of food if found.
        }
    }

    /**
     * helper function for act and checkIfShouldEat
     */
    private void checkIfCanMove(){
        Location newLocation;
        newLocation = getJungle().freeAdjacentLocation(getLocation());       // move to a new location
        if(newLocation!=null){
            setLocation(newLocation);
        }else{
            setDead();  //overcrowding
        }
    }
    
    private boolean isEatingTime(int hour){
        return((hour>=00 &&hour<=8)|| hour>=17 &&hour<=20);
    }
    
    
    /**
     * changes the food level of the animal
     * @param the value received after consuming given prey
     */
     public void setFoodLevel(int foodValue){
        foodLevel=foodValue;
    }

    /**
     * Increase the age. This could result in the Harpy Eagle's death.
     */
    private void incrementAge()
    {
        age++;
        if(age > MAX_AGE) {
            setDead();
        }
    }
    
    /**
     * Make this Harpy Eagle more hungry. This could result in the Harpy Eagle's death.
     */
    private void incrementHunger()
    {
        foodLevel--;
        if(foodLevel <= 0) {
            setDead();
        }
    }
    
    private int getFood(){
        return foodLevel;
    }
    
    /**
     * Check whether or not this Harpy Eagle is to give birth at this step.
     * New births will be made into free adjacent locations.
     * @param newHarpy Eagles A list to return newly born Harpy Eaglees.
     */
    public boolean giveBirth(List<LivingBeing> newHarpyEagles)
    {
        // New Harpy Eaglees are born into adjacent locations.
        // Get a list of adjacent free locations.
        Jungle jungle = getJungle();
        List<Location> free = jungle.getFreeAdjacentLocations(getLocation());
        int births = breed();
        for(int b = 0; b < births && free.size() > 0; b++) {
            Location loc = free.remove(0);
            HarpyEagle young = new HarpyEagle(false, jungle, loc);
            if(rand.nextDouble()<=getInfectionProbAtBirth() && this.isInfected()){           // if female is infected, chance of child infected
                System.out.println(young+"was infected from parent"+this);
                young.setInfectedToTrue();
                young.setStepInfected(jungle.getStep());
            }
            newHarpyEagles.add(young);
        }
        return births>0;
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
            births = rand.nextInt(MAX_LITTER_SIZE) + 1;
        }
        return births;
    }

    /**
     * A Harpy Eagle can breed if it has reached the breeding age.
     */
    private boolean canBreed()
    {
        return age >= BREEDING_AGE;
    }
}
