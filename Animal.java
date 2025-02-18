import java.util.List;
import java.util.Random;
import java.util.Iterator;

/**
 * A class representing shared characteristics of animals.
 * 
 * @author David J. Barnes, Michael Kölling, Yakshdevsing Boodhun and Melrin D'mello
 * @version 2025.02.18
 */
public abstract class Animal extends LivingBeing
{
    // animal's gender....
    private String gender;
    
    private static int count=0;
    
    private static final Random rand = Randomizer.getRandom();
    
    /**
     * Create a new animal at location in jungle.
     * 
     * @param jungle The jungle currently occupied.
     * @param location The location within the jungle.
     */
    public Animal(Jungle jungle, Location location)
    {
        super(jungle,location);
        gender= rand.nextBoolean() ? "MALE": "FEMALE";
    }
    /**
     * Make this animal act - that is: make it do
     * whatever it wants/needs to do.
     * @param newAnimals A list to receive newly born animals.
     */
    abstract public void act(List<LivingBeing> newLivingBeings,int hour);
    /**
     * changes the food level of the animal
     * @param the value received after consuming given prey
     */
    abstract public void setFoodLevel(int foodValue);
    /**
     * returns the gender of that animal
     */
    public String getGender(){
        return gender;
    }
    /**
     * this method was removed from all animal classes and placed here to avoid code duplication
     * it looks for preys nearby, checks whether it can eat it or not using PredatorPrey class and
     * adjust food level of predator
     * @ param predator- the animal about to eat 
     */
    
    protected Location findFood(Animal predator)

    {
        Jungle jungle = getJungle();
        List<Location> adjacent = jungle.adjacentLocations(getLocation());
        Iterator<Location> it = adjacent.iterator();
        while(it.hasNext()) {           //iterates over all free nearby locations
            Location where = it.next();
            Object livingBeing = jungle.getObjectAt(where); // gets Object at this location
            if(PredatorPrey.canEat(predator.getClass(),livingBeing)){                    //checks if animal instance can eat this object      
                count++;
                LivingBeing creature= (LivingBeing) livingBeing;
                creature.setDead();
                predator.setFoodLevel(PredatorPrey.getFoodValue(creature.getClass()));      // replenish food level by food value of prey
                if (predator instanceof Jaguar || predator instanceof HarpyEagle){
                    if(jungle.getWeather() == Weather.FOGGY) {
                        System.out.println("too foggy to see to eat");
                    }
                    else {
                        //System.out.println(predator.getClass().getSimpleName() + " ate " +creature.getClass().getSimpleName());
                    }
                }   
                return where;
            }
        } 
        return null;
    }
    /**
     * Check whether the animal is alive or not.
     * @return true if the animal is still alive.
     */
    protected boolean isAlive()
    {
        return super.isAlive();
    }
    /**
     * returns whether there is a member of the same species but opposite gender nearby
     * @ param location - where the animal currently is, animalToMate - the actual animal
     */
    protected boolean findMate(Location location,Animal animalToMate){
        List<Location> nearby=getJungle().adjacentLocations(location);
        for(Location loc: nearby ){
            Object object = getJungle().getObjectAt(loc);
            if(object !=null){              //check to see if living being
                if(animalToMate.getClass()==object.getClass()){             //check to see if same species
                    Animal animalObject=(Animal) object;
                    if(animalToMate.getGender()!=animalObject.getGender()){         //checks to see if opposite gender
                        //System.out.println("first"+ animalObject.getClass().getSimpleName()+"Mate location is "+ animalToMate.getLocation().getRow()+ ","+animalToMate.getLocation().getCol());
                        //System.out.println("second"+ animalObject.getClass().getSimpleName()+"Mate location is "+ animalObject.getLocation().getRow()+ ","+animalObject.getLocation().getCol());
                        return true; // mate found
                    }
                }
            }
        }
        return false; // mate not found
    }
    

    /**
     * Indicate that the animal is no longer alive.
     * It is removed from the jungle.
     */
    protected void setDead()
    {
        //System.out.println(this.getClass().getSimpleName()+" died");
        super.setDead();
    }

    /**
     * Return the animal's location.
     * @return The animal's location.
     */
    protected Location getLocation()
    {
        return super.getLocation();
    }
    
    /**
     * Place the animal at the new location in the given jungle.
     * @param newLocation The animal's new location.
     */
    protected void setLocation(Location newLocation)
    {
       super.setLocation(newLocation);
    }
    
    /**
     * Return the animal's jungle.
     * @return The animal's jungle.
     */
    protected Jungle getJungle()
    {
        return super.getJungle();
    }
}
