
/**
 * Write a description of class LivingBeing here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class LivingBeing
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
        this.field=field;
        this.location=location;
        alive=true;
    }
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
}

    

