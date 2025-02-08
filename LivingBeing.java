import java.util.List;

/**
 * Write a description of class LivingBeing here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public abstract class LivingBeing
{
    private boolean alive;
    // The living being's field.
    private Field field;
    // The living being's position in the field.
    private Location location;

    /**
     * Constructor for objects of class LivingBeing
     */
    public LivingBeing(Field field,Location location)
    {
        if(field==null){
            System.out.println("field is null,not good for "+ this.getClass().getSimpleName());
        }
        this.field=field;
        setLocation(location);
        alive=true;
    }
    //animal to living being
    abstract public void act(List<LivingBeing> newLivingBeings,int hour);
    
    //animal to living being
    
    abstract public void setFoodLevel(int foodValue);
    
     /**
     * Indicate that the living being is no longer alive.
     * It is removed from the field.
     */
    protected void setDead()
    {
        alive = false;
        if(location != null) {
            field.clear(location);
            location = null;
            field = null;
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
     * Place the living being at the new location in the given field.
     * @param newLocation The living being's new location.
     */
    protected void setLocation(Location newLocation)
    {
        if(location != null) {
            field.clear(location);
        }
        location = newLocation;
        field.place(this, newLocation);
    }
    
    /**
     * Return the living being's field.
     * @return The living being's field.
     */
    protected Field getField()
    {
        return field;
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

    

