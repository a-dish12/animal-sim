import java.util.List;
/**
 * Keeps track of all animal classes in the program, simulator class no longer needs to know which animal classes exist or not
 * this class handles this part of the job
 * @author (your name)
 * @version (a version number or a date)
 */
public class AnimalRegistry
{
    //list of animal classes
    private static final List<Class<? extends Animal>>ANIMAL_CLASSES=List.of(Sloth.class,HarpyEagle.class,Jaguar.class,Capybara.class,Monkey.class);
    /**
     * return list of all animal classes
     */
    public static List<Class<? extends Animal>> getAnimalClass(){
        return ANIMAL_CLASSES;
    }
}
