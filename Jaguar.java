import java.util.List;
import java.util.Iterator;
import java.util.Random;

/**
 * A simple model of a jaguar.
 * Jaguars age, move, eat and die.
 * 
 * @author David J. Barnes, Michael Kölling, Yakshdevsing Boodhun and Melrin D'mello
 * @version 2025.02.18
 */
public class Jaguar extends Animal
{
    // Characteristics shared by all jaguares (class variables).
    private static final double CREATION_PROBABILITY=0.05;
    // The age at which a jaguar can start to breed.
    private static final int BREEDING_AGE = 10;
    // The age to which a jaguar can live.
    private static final int MAX_AGE = 30;
    // The likelihood of a jaguar breeding.
    private static final double BREEDING_PROBABILITY = 0.3;
    // The maximum number of births.
    private static final int MAX_LITTER_SIZE = 3;
    
    private static final int MAX_FOOD_LEVEL= PredatorPrey.getFoodValue(Capybara.class);
    
    // The food value of a single rabbit. In effect, this is the
    // number of steps a jaguar can go before it has to eat again.
    // A shared random number generator to control breeding.
    private static final Random rand = Randomizer.getRandom();
    
    // Individual characteristics (instance fields).
    // The jaguar's age.
    private int age;
    // The jaguar's food level, which is increased by eating rabbits.
    private int foodLevel;
   

    /**
     * Create a jaguar. A jaguar can be created as a new born (age zero
     * and not hungry) or with a random age and food level.
     * 
     * @param randomAge If true, the jaguar will have random age and hunger level.
     * @param jungle The jungle currently occupied.
     * @param location The location within the jungle.
     */
    public Jaguar(boolean randomAge, Jungle jungle, Location location)
    {
        super(jungle, location);
        if(randomAge) {
            age = rand.nextInt(MAX_AGE);
            foodLevel = rand.nextInt(PredatorPrey.getFoodValue(Capybara.class));
        }
        else {
            age = 0;
            foodLevel = PredatorPrey.getFoodValue(Capybara.class);
        }
    }
    
    public static double getCreationProbability(){
        return CREATION_PROBABILITY;
    }
    
    private boolean isHungry(){
        return getFoodLevel()<=(0.35)* MAX_FOOD_LEVEL;
    }
    
    /**
     * This is what the jaguar does most of the time: it hunts for
     * rabbits. In the process, it might breed, die of hunger,
     * or die of old age.
     * @param jungle The jungle currently occupied.
     * @param newJaguares A list to return newly born jaguares.
     */
    public void act(List<LivingBeing> newJaguars)
    {
        incrementAge();
        incrementHunger();
        dehydrate();

        if(isAlive()) {
            checkIfInfected();
            if(isAlive()){
                attemptToMate(getLocation(),this,newJaguars);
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
     * helper function for act, checks if jaguar should eat
     * no longer moves to the location of prey
     * @param jaguar
     */
    private void checkIfShouldEat(){
        if (isEatingTime(getJungle().getHour()) && isHungry()){
           findFood(this);  // Move towards a source of food if found.
        }
    }

    private void checkIfCanMove(){
        Location newLocation;
        newLocation = getJungle().freeAdjacentLocation(getLocation());       // move to a new location
        if(newLocation!=null){
            setLocation(newLocation);
        }else{
            setDead();  //overcrowding
        }
    }
    /**
     * changes the food level of the animal
     * @param the value received after consuming given prey
     */
    public void setFoodLevel(int foodValue){
        foodLevel=foodValue;
    }
    /**
     * Increase the age. This could result in the jaguar's death.
     */
    private void incrementAge()
    {
        age++;
        if(age > MAX_AGE) {
            setDead();

        }
    }
    
    /**
     * Make this jaguar more hungry. This could result in the jaguar's death.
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
    
    /**
     * Check whether or not this jaguar is to give birth at this step.
     * New births will be made into free adjacent locations.
     * @param newJaguar A list to return newly born jaguar.
     */
     public boolean giveBirth(List<LivingBeing> newJaguars)
    {
        // New jaguars are born into adjacent locations.
        // Get a list of adjacent free locations.
        Jungle jungle = getJungle();
        List<Location> free = jungle.getFreeAdjacentLocations(getLocation());
        int births = breed();
        for(int b = 0; b < births && !free.isEmpty(); b++) {
            Location loc = free.remove(0);
            Jaguar young = new Jaguar(false, jungle, loc);
            if(rand.nextDouble()<=getInfectionProbAtBirth() && this.isInfected()){      // if female is infected, chance of child infected
                System.out.println(young+"was infected from parent"+this);
                young.setInfectedToTrue();
                young.setStepInfected(jungle.getStep());
            }
            newJaguars.add(young);
        }
        return births>0;
    }
    
    private boolean isEatingTime(int hour){
        return (hour>=6 && hour<=13);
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
     * A jaguar can breed if it has reached the breeding age.
     */
    private boolean canBreed()
    {
        return age >= BREEDING_AGE;
    }
}
