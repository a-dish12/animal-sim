 import java.util.*;

 /**
  * Represent a rectangular grid of jungle positions.
  * Each position is able to store a single animal.
  *
  * @author David J. Barnes, Michael Kölling, Yakshdevsing Boodhun and Melrin D'mello
  * @version 2025.02.18
  */
public class Jungle
{
    // A random number generator for providing random locations.
    private static final Random rand = Randomizer.getRandom();

    private List<WaterBody> waterBodies;
    
    // The depth and width of the jungle.
    private int depth, width;
    // Storage for the animals.
    private Object[][] jungle;
    // to keep track of weather.
    private Weather weather;
    
    private int minute;
    private int hour;
    private int day;
    private int step;

    /**
     * Represent a jungle of the given dimensions.
     * @param depth The depth of the jungle.
     * @param width The width of the jungle.
     */
    public Jungle(int depth, int width)
    {
        waterBodies= new ArrayList<>();
        this.depth = depth;
        this.width = width;
        jungle = new Object[depth][width];
        weather=Weather.SUNNY;  // initialise weather to sunny.
        day=1;
        hour=0;
        minute=0;
        step=0;
    }
    
    /**
     * Empty the jungle.
     */
    public void clear()
    {
        for(int row = 0; row < depth; row++) {
            for(int col = 0; col < width; col++) {
                jungle[row][col] = null;
            }
        }
    }

    public void addWaterBody(WaterBody waterBody){
            waterBodies.add(waterBody);
    }

    public List<WaterBody> getWaterBodies(){
        return waterBodies;
    }

    
    public String getDayAndTime(int step){
        if(step == 0) { // for reset method purposes
            day = 1;
            minute = 0;
            hour = 0;
        }
        else {
            step=step*12; // change multiplication to how much you want one step to equal
            minute = step % 60;
            if(minute == 0){
                hour++;
                if(hour == 24){
                    day++;
                    hour = 0;
                }
            }
        }
        return String.format("Day: %d Time: %02d:%02d", day, hour, minute);
    }
    
     public void setStep(int step){
        this.step=step;
    }

    public int getStep(){
        return step;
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
     * will attempt to change weather after a given number of steps 
     * each type of weather will have some probabilities associated with it
     * 
     * Weather will need to stay the same for a given number of steps so that 
     * it does not constantly change(that is my pov, please feel free to implement it differently)
     * we could set it to change after a given number of steps and then use the probs
     * 
     */
    public void changeWeather(){
        //double prob= rand.nextDouble();
        Set<Weather> weathers= Weather.getWeathers();
        for (Weather w: weathers){
            if(rand.nextDouble()<= w.getProb()){
                weather=w;
                sunnyDuringTheDay(weathers);
                break;
            }

        }
    }
    
    public Weather getWeather(){
        return weather;
    }

    /**
     * this makes sure that it cannot be sunny before 6 am or after 6 pm
     */
    private void sunnyDuringTheDay(Set<Weather>weathers){
        Random rand= new Random();
        HashSet<Weather> correctWeathers=new HashSet<>(weathers);
        correctWeathers.remove(Weather.SUNNY);
        Weather[] validWeathers= correctWeathers.toArray(new Weather[correctWeathers.size()]);
        if((getHour()<=6 || getHour()>=18)&& getWeather()==Weather.SUNNY){
            weather=validWeathers[rand.nextInt(validWeathers.length)];
        }
    }
    
    /**
     * Clear the given location.
     * @param location The location to clear.
     */
    public void clear(Location location)
    {
        jungle[location.getRow()][location.getCol()] = null;
    }
    
    /**
     * Place an animal at the given location.
     * If there is already an animal at the location it will
     * be lost.
     * @param animal The animal to be placed.
     * @param row Row coordinate of the location.
     * @param col Column coordinate of the location.
     */
    public void place(Object animal, int row, int col)
    {
        place(animal, new Location(row, col));
    }
    
    /**
     * Place a thing at the given location.
     * If there is already a thing the location it will
     * be lost.
     * @param thing The thing to be placed.
     * @param location Where to place the thing.
     */
    public void place(Object thing, Location location)
    {

        jungle[location.getRow()][location.getCol()] = thing;
    }
    
    /**
     * Return the animal at the given location, if any.
     * @param location Where in the jungle.
     * @return The animal at the given location, or null if there is none.
     */
    public Object getObjectAt(Location location)
    {
        return getObjectAt(location.getRow(), location.getCol());
    }
    
    /**
     * Return the animal at the given location, if any.
     * @param row The desired row.
     * @param col The desired column.
     * @return The animal at the given location, or null if there is none.
     */
    public Object getObjectAt(int row, int col)
    {
        return jungle[row][col];
    }
    
    /**
     * Generate a random location that is adjacent to the
     * given location, or is the same location.
     * The returned location will be within the valid bounds
     * of the jungle.
     * @param location The location from which to generate an adjacency.
     * @return A valid location within the grid area.
     */
    public Location randomAdjacentLocation(Location location)
    {
        List<Location> adjacent = adjacentLocations(location);
        return adjacent.get(0);
    }
    
    /**
     * Get a shuffled list of the free adjacent locations.
     * @param location Get locations adjacent to this.
     * @return A list of free adjacent locations.
     */
    public List<Location> getFreeAdjacentLocations(Location location)
    {
        List<Location> free = new LinkedList<>();
        List<Location> adjacent = adjacentLocations(location);
        for(Location next : adjacent) {
            if(getObjectAt(next) == null) {
                free.add(next);
            }
        }
        return free;
    }
    
    /**
     * Try to find a free location that is adjacent to the
     * given location. If there is none, return null.
     * The returned location will be within the valid bounds
     * of the jungle.
     * @param location The location from which to generate an adjacency.
     * @return A valid location within the grid area.
     */
    public Location freeAdjacentLocation(Location location)
    {
        // The available free ones.
        List<Location> free = getFreeAdjacentLocations(location);
        if(free.size() > 0) {
            return free.get(0);
        }
        else {
            return null;
        }
    }

    /**
     * Return a shuffled list of locations adjacent to the given one.
     * The list will not include the location itself.
     * All locations will lie within the grid.
     * @param location The location from which to generate adjacencies.
     * @return A list of locations adjacent to that given.
     */
    public List<Location> adjacentLocations(Location location)
    {
        assert location != null : "Null location passed to adjacentLocations";
        // The list of locations to be returned.
        List<Location> locations = new LinkedList<>();
        if(location != null) {
            int row = location.getRow();
            int col = location.getCol();
            for(int roffset = -1; roffset <= 1; roffset++) {
                int nextRow = row + roffset;
                if(nextRow >= 0 && nextRow < depth) {
                    for(int coffset = -1; coffset <= 1; coffset++) {
                        int nextCol = col + coffset;
                        // Exclude invalid locations and the original location.
                        if(nextCol >= 0 && nextCol < width && (roffset != 0 || coffset != 0)) {
                            locations.add(new Location(nextRow, nextCol));
                        }
                    }
                }
            }
            
            // Shuffle the list. Several other methods rely on the list
            // being in a random order.
            Collections.shuffle(locations, rand);
        }
        return locations;
    }

    /**
     * Return the depth of the jungle.
     * @return The depth of the jungle.
     */
    public int getDepth()
    {
        return depth;
    }
    
    /**
     * Return the width of the jungle.
     * @return The width of the jungle.
     */
    public int getWidth()
    {
        return width;
    }
}
