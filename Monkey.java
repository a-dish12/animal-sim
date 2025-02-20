import java.util.List;
import java.util.Random;

/**
 * A simple model of a monkey.
 * Monkeys age, move, breed, eat and die.
 * 
 * @author David J. Barnes, Michael Kölling, Yakshdevsing Boodhun and Melrin D'mello
 * @version 2025.02.18
 */
public class Monkey extends Animal
{
    // Characteristics shared by all monkeys (class variables).
    private static final double CREATION_PROBABILITY = 0.08;
    // The age at which a monkey can start to breed.
    private static final int BREEDING_AGE = 7;
    // The age to which a monkey can live.
    private static final int MAX_AGE = 20;
    // The likelihood of a monkey breeding.
    private static final double BREEDING_PROBABILITY = 0.3;
    // The maximum number of births.
    private static final int MAX_LITTER_SIZE = 4;
    // A shared random number generator to control breeding.
    private static final Random rand = Randomizer.getRandom();
    
    //max foodValue of animal
    private static final int MAX_FOOD_LEVEL= PredatorPrey.getFoodValue(Plant.class);
    
    // likelihood of dispersing seed
    private static double SEED_DISPERSION_PROBABILITY=0.6;
    // Individual characteristics (instance jungles).
    
    // The monkey's age.
    private int age;
    private int foodLevel;

    /**
     * Create a new monkey. A monkey may be created with age
     * zero (a new born) or with a random age.
     * 
     * @param randomAge If true, the monkey will have a random age.
     * @param jungle The jungle currently occupied.
     * @param location The location within the jungle.
     */
    public Monkey(boolean randomAge, Jungle jungle, Location location)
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
     public void act(List<LivingBeing> newMonkeysAndPlants)
    {
        incrementAge();
        incrementHunger();
        dehydrate();



        if(isAlive()) {
            checkIfInfected();
            if(isAlive()){
                attemptToMate(getLocation(),this,newMonkeysAndPlants);
                checkIfShouldEat(newMonkeysAndPlants);

                if(isThirsty()){            // move towards water only

                    Location nextLocation=findWater();
                    if(nextLocation==null){
                        setDead();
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
     * helper function for act, checks if monkey should eat
     * will call disperse seeds if the monkey ate the plant
     */
    private void checkIfShouldEat(List<LivingBeing> newMonkeysAndPlants){
        boolean atePlant;
        if (isEatingTime(getJungle().getHour()) && isHungry()){
            atePlant=findFood(this);  // Move towards a source of food if found.
            if (atePlant){
                disperseSeeds(newMonkeysAndPlants);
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
        }
    }
    
     private void disperseSeeds(List<LivingBeing> newPlants){
        Jungle jungle = getJungle();
        List<Location> free = jungle.getFreeAdjacentLocations(getLocation());
        int newSeeds=Plant.getNumberOfSeeds();
        if(rand.nextDouble()<=SEED_DISPERSION_PROBABILITY){ // if animal will disperse seed or not
            for (int s=0; s<newSeeds && free.size()>0;s++){
                Location loc= free.remove(0);
                Plant plant= new Plant(false,jungle,loc);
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
     public boolean giveBirth(List<LivingBeing> newmonkeys)
    {
        // New monkeys are born into adjacent locations.
        // Get a list of adjacent free locations.
        Jungle jungle = getJungle();
        List<Location> free = jungle.getFreeAdjacentLocations(getLocation());
        int births = breed();
        for(int b = 0; b < births && free.size() > 0; b++) {
            Location loc = free.remove(0);
            Monkey young = new Monkey(false, jungle, loc);
            if(rand.nextDouble()<=getInfectionProbAtBirth() && this.isInfected()){           // if female is infected, chance of child infected
                young.setInfectedToTrue();
                young.setStepInfected(jungle.getStep());
            }
            newmonkeys.add(young);
        }
        return births>0;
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
    
    /**
     * Retrieve the food level of the current monkey object
     * @return The food level of the monkey
     */
    private int getFoodLevel(){
        return foodLevel;
    }

    /**
     * Retrieve whether the monkey object is hungry
     * @return true If current food level is 35% or less than the maximum food level of the capybara
     *         false Otherwise
     */
    private boolean isHungry(){
        return getFoodLevel()<=(0.35)* MAX_FOOD_LEVEL;
    }
    
    /**
     * Retrieve whether it is the eating time of the monkey
     * @return true If condition in method body (with regards to time) is true
     *         false Otherwise
     */
    private boolean isEatingTime(int hour){
        return ((hour>=6&&hour<=12)||(hour>=18 && hour<=21));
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
