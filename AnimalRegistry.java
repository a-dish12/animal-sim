import java.util.List;
/**
 * Write a description of class AnimalClass here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class AnimalRegistry
{
    // instance variables - replace the example below with your own
    private static final List<Class<? extends Animal>>ANIMAL_CLASSES=List.of(Rabbit.class,Anaconda.class,Jaguar.class);
    
    public static List<Class<? extends Animal>> getAnimalClass(){
        return ANIMAL_CLASSES;
    }
}
