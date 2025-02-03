import java.util.List;
import java.util.Iterator;
import java.util.Random;

/**
 * A simple model of a anaconda.
 * Anacondas age, move, eat rabbits, and die.
 * 
 * @author David J. Barnes and Michael Kölling
 * @version 2016.02.29 (2)
 */
public class Anaconda extends Animal
{
    // Characteristics shared by all anacondaes (class variables).
    private static final double CREATION_PROBABILITY = 0.06;
    // The age at which a anaconda can start to breed.
    private static final int BREEDING_AGE = 10;
    // The age to which a anaconda can live.
    private static final int MAX_AGE = 70;
    // The likelihood of a anaconda breeding.
    private static final double BREEDING_PROBABILITY = 0.3;
    // The maximum number of births.
    private static final int MAX_LITTER_SIZE = 3;
    // The food value of a single rabbit. In effect, this is the
    // number of steps a anaconda can go before it has to eat again.
    // A shared random number generator to control breeding.
    private static final Random rand = Randomizer.getRandom();
    
    // Individual characteristics (instance fields).
    // The anaconda's age.
    private int age;
    // The anaconda's food level, which is increased by eating rabbits.
    private int foodLevel;

    /**
     * Create a anaconda. A anaconda can be created as a new born (age zero
     * and not hungry) or with a random age and food level.
     * 
     * @param randomAge If true, the anaconda will have random age and hunger level.
     * @param field The field currently occupied.
     * @param location The location within the field.
     */
    public Anaconda(boolean randomAge, Field field, Location location,boolean randomGender)
    {
        super(field, location,true);
        if(randomAge) {
            age = rand.nextInt(MAX_AGE);
            foodLevel = rand.nextInt(PredatorPrey.getFoodValue(Rabbit.class));
        }
        else {
            age = 0;
            foodLevel = PredatorPrey.getFoodValue(Rabbit.class);
        }
    }
    public static double getCreationProbability(){
        return CREATION_PROBABILITY;
    }
    
    /**
     * This is what the anaconda does most of the time: it hunts for
     * rabbits. In the process, it might breed, die of hunger,
     * or die of old age.
     * @param field The field currently occupied.
     * @param newAnacondas A list to return newly born anacondaes.
     */
    public void act(List<Animal> newAnacondas)
    {
        incrementAge();
        incrementHunger();
        if(isAlive()) {
            if(findMate(getLocation(),this)){
                giveBirth(newAnacondas);
            }            
            // Move towards a source of food if found.
            Location newLocation = findFood(this);
            if(newLocation == null) { 
                // No food found - try to move to a free location.
                newLocation = getField().freeAdjacentLocation(getLocation());
            }
            // See if it was possible to move.
            if(newLocation != null) {
                setLocation(newLocation);
            }
            else {
                // Overcrowding.
                setDead();
            }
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
     * Increase the age. This could result in the anaconda's death.
     */
    private void incrementAge()
    {
        age++;
        if(age > MAX_AGE) {
            setDead();
        }
    }
    
    /**
     * Make this anaconda more hungry. This could result in the anaconda's death.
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
     * Check whether or not this anaconda is to give birth at this step.
     * New births will be made into free adjacent locations.
     * @param newAnacondas A list to return newly born anacondaes.
     */
    private void giveBirth(List<Animal> newAnacondas)
    {
        // New anacondaes are born into adjacent locations.
        // Get a list of adjacent free locations.
        Field field = getField();
        List<Location> free = field.getFreeAdjacentLocations(getLocation());
        int births = breed();
        for(int b = 0; b < births && free.size() > 0; b++) {
            Location loc = free.remove(0);
            Anaconda young = new Anaconda(false, field, loc,true);
            //System.out.println("new " +this.getClass().getSimpleName()+"born in location "+ loc.getRow() + " "+loc.getCol());
            newAnacondas.add(young);
        }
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
     * A anaconda can breed if it has reached the breeding age.
     */
    private boolean canBreed()
    {
        return age >= BREEDING_AGE;
    }
}
