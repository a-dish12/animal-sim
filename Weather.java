import java.util.Set;
import java.util.EnumSet;
/**
 * stores the different kind of weathers and the likelihood of each happening
 * weather will not change until some constant number of steps 
 * (chance of the same weather being chosen again)
 *
 * @author (your name here)
 * @version (version number or date here)
 */
public enum Weather
{
    SUNNY(0.2),RAINY(0.4),WINDY(0.8),FOGGY(1.0);
    
    private static Set<Weather> weathers= EnumSet.allOf(Weather.class);
    private double prob;
    private 
    
    Weather(double prob){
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
