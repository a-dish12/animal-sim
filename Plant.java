
/**
 * Write a description of class Plant here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Plant extends LivingBeing
{
    // plant creation probability
    private static final double CREATION_PROBABILITY = 0.09;
    //max age of plant
    private static final int MAX_AGE = 70;

    /**
     * Constructor for objects of class Plant
     */
    public Plant(Field field, Location location)
    {
       super(field,location);
       
    }
}
