import java.util.List;

/**
 * A model to represent any living being in the jungle (both animals and plants),
 * also stores any shared attributes and methods.
 *
 * @author David J. Barnes, Michael Kölling, Yakshdevsing Boodhun and Melrin D'mello
 * @version 2025.02.18
 */
public abstract class LivingBeing
{
    private boolean alive;
    // The living being's jungle.
    private Jungle jungle;
    // The living being's position in the jungle.
    private Location location;

    /**
     * Constructor for objects of class LivingBeing
     */
    public LivingBeing(Jungle jungle,Location location)
    {
        if(jungle==null){
            System.out.println("jungle is null,not good for "+ this.getClass().getSimpleName());
        }
        this.jungle=jungle;
        setLocation(location);
        alive=true;
    }
    //animal to living being
    abstract public void act(List<LivingBeing> newLivingBeings,int hour);
    
    //animal to living being
    
    abstract public void setFoodLevel(int foodValue);
    
     /**
     * Indicate that the living being is no longer alive.
     * It is removed from the jungle.
     */
    protected void setDead()
    {
        alive = false;
        if(location != null) {
            jungle.clear(location);
            location = null;
            jungle = null;
        }
    }

    /**
     * Return the living being's location.
     * @return The living being's location.
     */
    protected Location getLocation()
    {
        return location;
    }
    
    /**
     * Place the living being at the new location in the given jungle.
     * @param newLocation The living being's new location.
     */
    protected void setLocation(Location newLocation)
    {
        if(location != null) {
            jungle.clear(location);
        }
        location = newLocation;
        jungle.place(this, newLocation);
    }
    
    /**
     * Return the living being's jungle.
     * @return The living being's jungle.
     */
    protected Jungle getJungle()
    {
        return jungle;
    }
    /**
     * Check whether the animal is alive or not.
     * @return true if the animal is still alive.
     */
    protected boolean isAlive()
    {
        return alive;
    }
}

    

