import java.util.List;
import java.util.Random;

/**
 * A simple model of a capybara.
 * Capybaras age, move, breed, eat and die.
 * 
 * @author David J. Barnes, Michael Kölling, Yakshdevsing Boodhun and Melrin D'mello
 * @version 2025.02.18
 */
public class Capybara extends Animal
{
    // Characteristics shared by all capybaras (class variables).
    
    // The probability of creating a capybara in a cell on the grid when populating.
    private static final double CREATION_PROBABILITY = 0.08;
    // The age at which a capybara can start to breed.
    private static final int BREEDING_AGE = 15;
    // The age to which a capybara can live.
    private static final int MAX_AGE = 40;
    // The likelihood of a capybara breeding.
    private static final double BREEDING_PROBABILITY = 0.6;
    // The maximum number of births.
    private static final int MAX_LITTER_SIZE = 7;
    // The maximum food value a capybara can attain from eating.
    private static final int MAX_FOOD_LEVEL= PredatorPrey.getFoodValue(Plant.class);
    // The probability of spreading plant seeds
    private static double SEED_DISPERSION_PROBABILITY=0.4;
    
    // A shared random number generator to control breeding.
    private static final Random rand = Randomizer.getRandom();
    
    // Individual characteristics (instance fields).
    
    // The capybara's age.
    private int age;
    // The capybara's food level.
    private int foodLevel;

    /**
     * Create a new capybara. A capybara may be created with age
     * zero (a new born) or with a random age.
     * 
     * @param randomAge If true, the capybara will have a random age.
     * @param jungle The jungle currently occupied.
     * @param location The location within the jungle.
     */
    public Capybara(boolean randomAge, Jungle jungle, Location location)
    {
        super(jungle, location);
        if(randomAge) {
            age = rand.nextInt(MAX_AGE);
        }
        else {
            age = 0;
        }
        foodLevel = PredatorPrey.getFoodValue(Plant.class);
    }
    
    /**
     * Retrieve creation probability (chance of initially populising a square)
     * @return Probability of creation
     */
    public static double getCreationProbability(){
        return CREATION_PROBABILITY;
    }
   
    /**
     * Changes the food level of the animal
     * @param foodValue The value received after consuming given prey
     */
    public void setFoodLevel(int foodValue){
        foodLevel=foodValue;
    }
    
    /**
     * This is what the capybara does most of the time - it runs 
     * around. Sometimes it will breed or die of old age.
     * The capybara will eat during certain times only and can
     * disperse plant seeds
     * @param newCapybarasAndPlants A list to add newly born capybaras and plants
     * @param hour The current hour in the simulation (for time-based behaviours)
     */
    public void act(List<LivingBeing> newCapybarasAndPlants)
    {
        incrementAge();
        incrementHunger();
        
        if(isAlive()){

            checkIfInfected();
            if(isAlive()){
                attemptToMate(getLocation(),this,newCapybarasAndPlants);

                checkIfShouldEat(newCapybarasAndPlants);

                checkIfCanMove();
            }

        }
    }


    /**
     * helper function for act, checks if capybara is infected
     * or cured
     */
    private void checkIfInfected(){
        if(isInfected()){          // animal infected

            infectNeighbouringAnimals(this);
            if(getJungle().getStep()-getStepInfected()<Animal.getCureInterval()){              // checks if cure interval elapsed
                // animal is not yet cured
                System.out.println(this+" is still infected, step infected :"+this.getStepInfected() +" current step is :"+this.getJungle().getStep());
            }else{                      // animal is now cured
                setInfectedToFalse();
            }
        }
    }

    /**
     * helper function for act, checks if capybara should eat
     * will call disperse seeds if the capybara ate the plant
     */
    private void checkIfShouldEat(List<LivingBeing> newCapybarasAndPlants){
        Location newLocation;
        if (isEatingTime(getJungle().getHour()) && isHungry()){
            //System.out.println("food level is : "+foodLevel);
            newLocation = findFood(this);  // Move towards a source of food if found.
            if (newLocation!=null){
                setLocation(newLocation);
                disperseSeeds(newCapybarasAndPlants);
            }

        }
    }

    /**
     * helper function for act
     */
    private void checkIfCanMove(){
        Location newLocation;
        newLocation = getJungle().freeAdjacentLocation(getLocation());       // move to a new location irrespective of whether food was found
        if(newLocation!=null){
            setLocation(newLocation);
        }else{
            setDead();  //overcrowding
            //System.out.println("died overcrowded");
        }
    }
    
    /**
     * Retrieve whether the capybara object is hungry
     * @return true If current food level is 35% or less than the maximum food level of the capybara
     *         false Otherwise
     */
    private boolean isHungry(){
        return getFoodLevel() <= (0.35)* MAX_FOOD_LEVEL;
    }
    
    /**
     * Retrieve whether it is the eating time of the capybara
     * @return true If condition in method body (with regards to time) is true
     *         false Otherwise
     */
    private boolean isEatingTime(int hour){
        return true;
    }
    
    /**
     * Disperse seeds of a plant after an animal searches for food
     * @param newPlants A list to add new plants
     */
    private void disperseSeeds(List<LivingBeing> newPlants){
        Jungle jungle = getJungle();
        List<Location> free = jungle.getFreeAdjacentLocations(getLocation());
        int newSeeds = Plant.getNumberOfSeeds();
        if(rand.nextDouble() <= SEED_DISPERSION_PROBABILITY) { // if animal will disperse seed or not
            for (int s=0; s<newSeeds && free.size()>0;s++){
                Location loc = free.remove(0);
                Plant plant = new Plant(false, jungle, loc);
                newPlants.add(plant);
            }
        }
    }
    
    /**
     * Make this capybara more hungry. This could result in the capybara's death.
     */
    private void incrementHunger()
    {
        foodLevel--;
        if(foodLevel <= 0) {
            setDead();
            //System.out.println("died of hunger");
        }
    }
    
    /**
     * Retrieve the food level of the current capybara object
     * @return The food level of the capybara
     */
    private int getFoodLevel(){
        return foodLevel;
    }

    /**
     * Increase the age.
     * This could result in the capybara's death.
     */
    private void incrementAge()
    {
        age++;
        if(age > MAX_AGE) {
            setDead();
            //System.out.println("died of old age");
        }
    }
    
    /**
     * Check whether or not this capybara is to give birth at this step.
     * New births will be made into free adjacent locations.
     * @param newCapybaras A list to return newly born capybaras.
     */
    public boolean giveBirth(List<LivingBeing> newCapybaras)
    {
        // New capybaras are born into adjacent locations.
        // Get a list of adjacent free locations.
        Jungle jungle = getJungle();
        List<Location> free = jungle.getFreeAdjacentLocations(getLocation());
        int births = breed();
        for(int b = 0; b < births && free.size() > 0; b++) {
            Location loc = free.remove(0);
            Capybara young = new Capybara(false, jungle, loc);
            //System.out.println("new " +this.getClass().getSimpleName()+"born in location "+ loc.getRow() + " "+loc.getCol());
            newCapybaras.add(young);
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
            //System.out.println("breeding will happen");
            births = rand.nextInt(MAX_LITTER_SIZE) + 1;
        }else{
            //System.out.println("no breeding will happen");
        }
        return births;
    }

    /**
     * A capybara can breed if it has reached the breeding age.
     * @return true If the capybara can breed
     *         false Otherwise
     */
    private boolean canBreed()
    {
        return age >= BREEDING_AGE;
    }
}
