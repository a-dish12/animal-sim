import java.util.List;
/**
 * Keeps track of all animal classes in the program, simulator class no longer needs to know which animal classes exist or not
 * this class handles this part of the job
 * @author (your name)
 * @version (a version number or a date)
 */
public class LivingBeingRegistry
{
    //list of living being classes
    private static final List<Class<? extends LivingBeing>>LIVING_BEING_CLASSES=List.of(Capybara.class,Plant.class,Jaguar.class,Monkey.class,Sloth.class,HarpyEagle.class);
    /**
     * return list of all animal classes
     */
    public static List<Class<? extends LivingBeing>> getLivingBeingClass(){
        return LIVING_BEING_CLASSES;
    }
}
