import java.awt.Color;
import java.util.HashMap;

/**
 * This class collects and provides some statistical data on the state 
 * of a jungle. It is flexible: it will create and maintain a counter 
 * for any class of object that is found within the jungle.
 * 
 * @author David J. Barnes and Michael Kölling
 * @version 2016.02.29
 */
public class JungleStats
{
    // Counters for each type of entity (fox, rabbit, etc.) in the simulation.
    private HashMap<Class, Counter> counters;
    // Whether the counters are currently up to date.
    private boolean countsValid;
    private int day;
    private int hour;
    private int minute;
    /**
     * Construct a JungleStats object.
     */
    public JungleStats()
    {
        // Set up a collection for counters for each type of animal that
        // we might find
        day=1;
        hour=0;
        minute=0;
        counters = new HashMap<>();
        countsValid = true;
    }

    /**
     * Get details of what is in the jungle.
     * @return A string describing what is in the jungle.
     */
    public String getPopulationDetails(Jungle jungle)
    {
        StringBuffer buffer = new StringBuffer();
        if(!countsValid) {
            generateCounts(jungle);
        }
        for(Class key : counters.keySet()) {
            Counter info = counters.get(key);
            buffer.append(info.getName());
            buffer.append(": ");
            buffer.append(info.getCount());
            buffer.append(' ');
        }
        return buffer.toString();
    }
    public String getDayAndTime(int step){
        if(step == 0){ // ensures default time stays in place rather than incrementing already
        }
        else {
            step=step*12;
            minute = step % 60;
            if(minute == 0){
                hour++;
                if(hour == 24){
                    day++;
                    hour = 0;
                }
            }
        }
        return "Day: "+day+ " Time: "+String.format("%02d", hour) +":" + String.format("%02d", minute);
    }
    
    public void setDayAndTime(int step){
        if(step == 0){ // ensures default time stays in place rather than incrementing already
        }
        else {
            step=step*60;
            minute = step % 60;
            if(minute == 0){
                hour++;
                if(hour == 24){
                    day++;
                    hour = 0;
                }
            }
        }
    }
    
    public int getMinute(){
        return minute;
    }
    
    public int getHour(){
        return hour;
    }
    
    public int getDay(){
        return day;
    }
    
    /**
     * Invalidate the current set of statistics; reset all 
     * counts to zero.
     */
    public void reset()
    {
        countsValid = false;
        for(Class key : counters.keySet()) {
            Counter count = counters.get(key);
            count.reset();
        }
    }

    /**
     * Increment the count for one class of animal.
     * @param animalClass The class of animal to increment.
     */
    public void incrementCount(Class animalClass)
    {
        Counter count = counters.get(animalClass);
        if(count == null) {
            // We do not have a counter for this species yet.
            // Create one.
            count = new Counter(animalClass.getName());
            counters.put(animalClass, count);
        }
        count.increment();
    }

    /**
     * Indicate that an animal count has been completed.
     */
    public void countFinished()
    {
        countsValid = true;
    }

    /**
     * Determine whether the simulation is still viable.
     * I.e., should it continue to run.
     * @return true If there is more than one species alive.
     */
    public boolean isViable(Jungle jungle)
    {
        // How many counts are non-zero.
        int nonZero = 0;
        if(!countsValid) {
            generateCounts(jungle);
        }
        for(Class key : counters.keySet()) {
            Counter info = counters.get(key);
            if(info.getCount() > 0) {
                nonZero++;
            }
        }
        return nonZero > 1;
    }
    
    /**
     * Generate counts of the number of foxes and rabbits.
     * These are not kept up to date as foxes and rabbits
     * are placed in the jungle, but only when a request
     * is made for the information.
     * @param jungle The jungle to generate the stats for.
     */
    private void generateCounts(Jungle jungle)
    {
        reset();
        for(int row = 0; row < jungle.getDepth(); row++) {
            for(int col = 0; col < jungle.getWidth(); col++) {
                Object animal = jungle.getObjectAt(row, col);
                if(animal != null) {
                    incrementCount(animal.getClass());
                }
            }
        }
        countsValid = true;
    }
}
