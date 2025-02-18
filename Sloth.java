import java.util.List;
import java.util.Random;

/**
 * A simple model of a sloth.
 * Sloths age, move, breed, eat and die.
 * 
 * @author David J. Barnes, Michael Kölling, Yakshdevsing Boodhun and Melrin D'mello
 * @version 2025.02.18
 */
public class Sloth extends Animal
{
     // Characteristics shared by all sloths (class variables).
    private static final double CREATION_PROBABILITY = 0.08;
    // The age at which a sloth can start to breed.
    private static final int BREEDING_AGE = 5;
    // The age to which a sloth can live.
    private static final int MAX_AGE = 30;
    // The likelihood of a sloth breeding.
    private static final double BREEDING_PROBABILITY = 0.4;
    // The maximum number of births.
    private static final int MAX_LITTER_SIZE = 4;
    // A shared random number generator to control breeding.
    private static final Random rand = Randomizer.getRandom();
    
    //max foodValue of animal
    private static final int MAX_FOOD_LEVEL= PredatorPrey.getFoodValue(Plant.class);
    // likelihood of dispersing seed
    private static double SEED_DISPERSION_PROBABILITY=0.6;
    
    // Individual characteristics (instance fields).
    
    // The sloth's age.
    private int age;
    private int foodLevel;

    /**
     * Create a new sloth. A sloth may be created with age
     * zero (a new born) or with a random age.
     * 
     * @param randomAge If true, the sloth will have a random age.
     * @param jungle The jungle currently occupied.
     * @param location The location within the jungle.
     */
    public Sloth(boolean randomAge, Jungle jungle, Location location)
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
     * returns the likelihood of this animal spawning when jungle is first created
     */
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
     * Make this sloth more hungry. This could result in the sloth's death.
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
     * returns sloth's food level
     */
    private int getFoodLevel(){
        return foodLevel;
    }
    
    /**
     * This is what the sloth does most of the time - it runs 
     * around. Sometimes it will breed or die of old age.
     * The sloth is a plant eater and may disperse seeds after
     * eating the plant
     * @param newsloths A list to return newly born sloths.
     */
     public void act(List<LivingBeing> newSlothsAndPlants)
    {
        //System.out.println("sloth food level: "+ foodLevel);
        incrementAge();
        incrementHunger();
        if(isAlive()) {

            checkIfInfected();

           if(isAlive()){

               attemptToMate(getLocation(),this,newSlothsAndPlants);

               checkIfShouldEat(newSlothsAndPlants);

               checkIfCanMove();
           }

        }
    }


    /**
     * helper function for act, checks if monkey is infected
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
     * helper function for act, checks if monkey should eat
     * will call disperse seeds if the monkey ate the plant
     */
    private void checkIfShouldEat(List<LivingBeing> newMonkeysAndPlants){
        Location newLocation;
        if (isEatingTime(getJungle().getHour()) && isHungry()){
            //System.out.println("food level is : "+foodLevel);
            newLocation = findFood(this);  // Move towards a source of food if found.
            if (newLocation!=null){
                setLocation(newLocation);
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
            //System.out.println("died overcrowded");
        }
    }
    /**
     * returns whether animal is hungry or not
     */
    private boolean isHungry(){
        return getFoodLevel()<=(0.35)* MAX_FOOD_LEVEL;
    }
    /**
     * returns whether animal should be eating based on current hour
     * @param hour refers to the current hour
     */
      private boolean isEatingTime(int hour){
        //return true;
        return ((hour>=2 && hour<=5)||(hour>=15 &&hour<=18));
    }
    /**
     * this creates new plants to be added to jungle
     * uses similar concept as breeding for animals
     * @param newSlothsAndPlants will contain new living Beings
     */
     private void disperseSeeds(List<LivingBeing> newSlothsAndPlants){
        Jungle jungle = getJungle();
        List<Location> free = jungle.getFreeAdjacentLocations(getLocation());
        int newSeeds=Plant.getNumberOfSeeds();
        if(rand.nextDouble()<=SEED_DISPERSION_PROBABILITY){ // if animal will disperse seed or not
            for (int s=0; s<newSeeds && !free.isEmpty();s++){
                Location loc= free.remove(0);
                Plant plant= new Plant(false,jungle,loc);
                System.out.println("new plant added (dispersed), location : "+loc.getRow()+":"+loc.getCol()+"slot that dispersed: "+this.getLocation().getRow()+":"+this.getLocation().getCol());
                newSlothsAndPlants.add(plant);
            }
        }
    }

    /**
     * Increase the age.
     * This could result in the sloth's death.
     */
    private void incrementAge()
    {
        age++;
        if(age > MAX_AGE) {
            setDead();
            //System.out.println("sloth died old age");
        }
    }
    
    /**
     * Check whether or not this sloth is to give birth at this step.
     * New births will be made into free adjacent locations.
     * @param newsloths A list to return newly born sloths.
     */
     public boolean giveBirth(List<LivingBeing> newsloths)
    {
        // New sloths are born into adjacent locations.
        // Get a list of adjacent free locations.
        Jungle jungle = getJungle();
        List<Location> free = jungle.getFreeAdjacentLocations(getLocation());
        int births = breed();
        for(int b = 0; b < births && free.size() > 0; b++) {
            Location loc = free.remove(0);
            Sloth young = new Sloth(false, jungle, loc);
            //System.out.println("new " +this.getClass().getSimpleName()+"born in location "+ loc.getRow() + " "+loc.getCol());
            newsloths.add(young);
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
     * A sloth can breed if it has reached the breeding age.
     * @return true if the sloth can breed, false otherwise.
     */
    private boolean canBreed()
    {
        return age >= BREEDING_AGE;
    }
}
