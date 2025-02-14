import java.util.Set;
import java.util.EnumSet;
/**
 * Stores the different kind of weathers and the likelihood of each happening,
 * the weather will not change until some constant number of steps.
 *
 * @author Yakshdevsing Boodhun and Melrin D'mello
 * @version 2025.02.18
 */
public enum Weather
{
    SUNNY(0.2),RAINY(0.4),WINDY(0.8),FOGGY(0.2);

    private static Set<Weather> weathers= EnumSet.allOf(Weather.class);
    private double prob;
    
    private Weather(double prob){
        this.prob=prob;
    }
    /**
     * returns probability of getting each weather
     */
    public double getProb(){
        return prob;
    }
    /**
     * returns a set containing all weather
     */
    public static Set<Weather> getWeathers(){
        return weathers;
    }
    
}
