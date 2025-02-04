import java.util.List;
import java.util.Iterator;
import java.util.Random;

/**
 * A simple model of a Harpy Eagle.
 * Harpy Eagles age, move, eat rabbits, and die.
 * 
 * @author David J. Barnes and Michael Kölling
 * @version 2016.02.29 (2)
 */
public class HarpyEagle extends Animal
{
    // Characteristics shared by all Harpy Eaglees (class variables).
    private static final double CREATION_PROBABILITY = 0.06;
    // The age at which a Harpy Eagle can start to breed.
    private static final int BREEDING_AGE = 9;
    // The age to which a Harpy Eagle can live.
    private static final int MAX_AGE = 50;
    // The likelihood of a Harpy Eagle breeding.
    private static final double BREEDING_PROBABILITY = 0.4;
    // The maximum number of births.
    private static final int MAX_LITTER_SIZE = 3;
    // The food value of a single rabbit. In effect, this is the
    // number of steps a Harpy Eagle can go before it has to eat again.
    // A shared random number generator to control breeding.
    private static final Random rand = Randomizer.getRandom();
    
    // Individual characteristics (instance fields).
    // The Harpy Eagle's age.
    private int age;
    // The Harpy Eagle's food level, which is increased by eating rabbits.
    private int foodLevel;

    /**
     * Create a Harpy Eagle. A Harpy Eagle can be created as a new born (age zero
     * and not hungry) or with a random age and food level.
     * 
     * @param randomAge If true, the Harpy Eagle will have random age and hunger level.
     * @param field The field currently occupied.
     * @param location The location within the field.
     */
    public HarpyEagle(boolean randomAge, Field field, Location location,boolean randomGender)
    {
        super(field, location,true);
        if(randomAge) {
            age = rand.nextInt(MAX_AGE);
            foodLevel = rand.nextInt(PredatorPrey.getFoodValue(Sloth.class));
        }
        else {
            age = 0;
            foodLevel = PredatorPrey.getFoodValue(Sloth.class);
        }
    }
    public static double getCreationProbability(){
        return CREATION_PROBABILITY;
    }
    
    /**
     * This is what the Harpy Eagle does most of the time: it hunts for
     * rabbits. In the process, it might breed, die of hunger,
     * or die of old age.
     * @param field The field currently occupied.
     * @param newHarpy Eagles A list to return newly born Harpy Eaglees.
     */
    public void act(List<Animal> newHarpyEagles)
    {
        incrementAge();
        incrementHunger();
        if(isAlive()) {
            if(findMate(getLocation(),this)){
                giveBirth(newHarpyEagles);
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
    private void giveBirth(List<Animal> newHarpyEagles)
    {
        // New Harpy Eaglees are born into adjacent locations.
        // Get a list of adjacent free locations.
        Field field = getField();
        List<Location> free = field.getFreeAdjacentLocations(getLocation());
        int births = breed();
        for(int b = 0; b < births && free.size() > 0; b++) {
            Location loc = free.remove(0);
            HarpyEagle young = new HarpyEagle(false, field, loc,true);
            //System.out.println("new " +this.getClass().getSimpleName()+"born in location "+ loc.getRow() + " "+loc.getCol());
            newHarpyEagles.add(young);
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
     * A Harpy Eagle can breed if it has reached the breeding age.
     */
    private boolean canBreed()
    {
        return age >= BREEDING_AGE;
    }
}
