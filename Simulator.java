import java.util.Random;
import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;
import java.awt.Color;
import java.lang.reflect.Constructor;

/**
 * A predator-prey simulator, based on a grid-based jungle
 * containing preys and predators.
 * 
 * @author David J. Barnes, Michael Kölling, Yakshdevsing Boodhun and Melrin D'mello
 * @version 2025.02.18
 */
public class Simulator
{
    // Constants representing configuration information for the simulation.
    // The default width for the grid.
    private static final int DEFAULT_WIDTH = 150;
    // The default depth of the grid.
    private static final int DEFAULT_DEPTH = 150;
    // List of all living beings in the jungle.
    private List<LivingBeing> livingBeings;
    // The current state of the jungle.
    private Jungle jungle;
    // The current step of the simulation.
    private int step;
    // A graphical view of the simulation.
    private SimulatorView view;


    /**
     * Construct a simulation jungle with default size.
     */
    public Simulator()
    {
        this(DEFAULT_DEPTH, DEFAULT_WIDTH);
    }
    
    /**
     * Create a simulation jungle with the given size.
     * @param depth Depth of the jungle. Must be greater than zero.
     * @param width Width of the jungle. Must be greater than zero.
     */
    public Simulator(int depth, int width)
    {
        if(width <= 0 || depth <= 0) {
            System.out.println("The dimensions must be greater than zero.");
            System.out.println("Using default values.");
            depth = DEFAULT_DEPTH;
            width = DEFAULT_WIDTH;
        }

        livingBeings = new ArrayList<>();
        
        jungle = new Jungle(depth, width);
    
        // Create a view of the state of each cell in the jungle
        
        
        view = new SimulatorView(depth, width,jungle);
        
        
        // Setup a valid starting point.
        reset();

    }
    
    /**
     * Run the simulation from its current state for a reasonably long period,
     * (4000 steps).
     */
    public void runLongSimulation()
    {
        simulate(4000);
    }
    
    /**
     * Run the simulation from its current state for the given number of steps.
     * Stop before the given number of steps if it ceases to be viable.
     * @param numSteps The number of steps to run for.
     */
    public void simulate(int numSteps)
    {
        for(int step = 1; step <= numSteps && view.isViable(jungle); step++) {
            simulateOneStep();
            delay(100);
        }
    }
    
    /**
     * Run the simulation from its current state for a single step.
     * Iterate over the whole jungle updating the state of each
     * prey and predator
     */
     public void simulateOneStep()
    {
        step++;
        jungle.setStep(step);
        System.out.println(step);
        

        if(step % 3 == 0){
            jungle.changeWeather();
        }

        // List to store all new living beings in the jungle after one step
        List<LivingBeing> newLivingBeings= new ArrayList<>();
        
       // Loops through each living being in current state of the jungle and makes it act
        for(Iterator<LivingBeing> it = livingBeings.iterator(); it.hasNext();) {
            LivingBeing livingBeing = it.next();
            if (!livingBeing.isAlive()) {
                it.remove();
                continue;
            }
            livingBeing.act(newLivingBeings);
            if (!livingBeing.isAlive()) {
                it.remove();
            }
        }
        
        livingBeings.addAll(newLivingBeings); // Add all changes/new animals to list to replace current state
        view.showStatus(step, jungle); // update GUI
    }
        
    /**
     * Reset the simulation to a starting position.
     */
    public void reset()
    {
        step = 0;
        jungle.setDayAndTime(step);
        livingBeings.clear();
        populate();
        
        // Show the starting state in the view.
        view.showStatus(step, jungle);
    }
    
    /**
     * Randomly populate the jungle with preys and predators.
     */
    private void populate()
    {

        createWaterBodies();
        Random rand = Randomizer.getRandom();
        jungle.clear();
        createWaterBodies();
        for(int row = 0; row < jungle.getDepth(); row++) {
            for(int col = 0; col < jungle.getWidth(); col++) {
                // Loops through each LivingBeing in the registry, invokes a method to retrieve probability of creation and places it in the jungle appropriately
                for(Class<? extends LivingBeing> livingBeingClass: LivingBeingRegistry.getLivingBeingClass()){
                    try {
                        double probability = (double) livingBeingClass.getMethod("getCreationProbability").invoke(null);
                        if(rand.nextDouble()<= probability && jungle.getObjectAt(row,col)==null) {
                            Location location = new Location(row,col);
                            LivingBeing livingBeing =livingBeingClass.getConstructor(boolean.class,Jungle.class,Location.class).newInstance(true,jungle,location);
                            livingBeings.add(livingBeing);
                            infectAnimalWhenPopulating(livingBeing);    // checks if animal, then may or may not infect it
                            break;
                        }
                    }
                    catch(Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    /**
     * Randomly populate the jungle with water bodies for animals to drink.
     */
    private void createWaterBodies(){
        Random rand = Randomizer.getRandom();
        int[] r = {0,80};
        int[] c = {0,60};


        WaterBody waterBody1 = new WaterBody(r,c);
        for(int row=r[0];row<r[1];row++){
            for(int col=c[0]; col<c[1];col++){
                Location loc = new Location(row,col);
                Water w = new Water(row,col);
                jungle.place(w,loc);
            }
        }
        jungle.addWaterBody(waterBody1);

        r = new int[]{90,120};
        c = new int[]{100,120};

        WaterBody waterBody2= new WaterBody(r,c);
        for(int row=r[0];row<r[1];row++){
            for(int col=c[0]; col<c[1];col++){
                Location loc= new Location(row,col);
                Water w= new Water(row,col);
                jungle.place(w,loc);
            }
        }
        jungle.addWaterBody(waterBody2);
    }
    
     /**
     * Upon initial population, this method decides whether the animal should be
     * infected or not.
     * @param livingBeing Any given object in the jungle
     */

    public void  infectAnimalWhenPopulating(LivingBeing livingBeing) {
        Random rand = Randomizer.getRandom();
        if(livingBeing instanceof Animal){
            Animal animal = (Animal) livingBeing;
            if(rand.nextDouble()<=Animal.getInfectionProbAtBirth()){
                animal.setInfectedToTrue();
                animal.setStepInfected(animal.getJungle().getStep());
            }
        }
    }
    
    /**
     * Pause for a given time.
     * @param millisec  The time to pause for, in milliseconds
     */
    private void delay(int millisec)
    {
        try {
            Thread.sleep(millisec);
        }
        catch (InterruptedException ie) {
            // wake up
        }
    }
}
