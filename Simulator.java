import java.util.Random;
import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;
import java.awt.Color;
import java.lang.reflect.Constructor;

/**
 * A simple predator-prey simulator, based on a rectangular field
 * containing preys and predators.
 * 
 * @author David J. Barnes and Michael Kölling
 * @version 2016.02.29 (2)
 */
public class Simulator
{
    // Constants representing configuration information for the simulation.
    // The default width for the grid.
    private static final int DEFAULT_WIDTH = 120;
    // The default depth of the grid.
    private static final int DEFAULT_DEPTH = 80;
    

    // List of animals in the field.
    //private List<Animal> animals;
    //List of all living brings in the field.
    private List<LivingBeing> livingBeings;
    // The current state of the field.
    private Field field;
    // The current step of the simulation.
    private int step;
    // A graphical view of the simulation.
    private SimulatorView view;
    
    /**
     * Construct a simulation field with default size.
     */
    public Simulator()
    {
        this(DEFAULT_DEPTH, DEFAULT_WIDTH);
    }
    
    /**
     * Create a simulation field with the given size.
     * @param depth Depth of the field. Must be greater than zero.
     * @param width Width of the field. Must be greater than zero.
     */
    public Simulator(int depth, int width)
    {
        if(width <= 0 || depth <= 0) {
            System.out.println("The dimensions must be greater than zero.");
            System.out.println("Using default values.");
            depth = DEFAULT_DEPTH;
            width = DEFAULT_WIDTH;
        }
        
        //animals = new ArrayList<>();
        
        //animal to living being
        livingBeings=new ArrayList<>();
        
        field = new Field(depth, width);
    
        // Create a view of the state of each location in the field.
        view = new SimulatorView(depth, width);
        view.setColor(Sloth.class, Color.orange);
        view.setColor(HarpyEagle.class, Color.blue);
        view.setColor(Jaguar.class,Color.red);
        view.setColor(Capybara.class,Color.magenta);
        view.setColor(Monkey.class,Color.yellow);
        view.setColor(Plant.class,Color.green);
        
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
        for(int step = 1; step <= numSteps && view.isViable(field); step++) {
            simulateOneStep();
            delay(100);   // uncomment this to run more slowly
        }
    }
    
    /**
     * Run the simulation from its current state for a single step.
     * Iterate over the whole field updating the state of each
     * prey and predator
     */
    public void simulateOneStep()
    {
        step++;
        System.out.println(step);
        int hour=view.getHour();
        // Provide space for newborn animals. 
        //List<Animal> newAnimals = new ArrayList<>();  
        // animal to living Being
        List<LivingBeing> newLivingBeings= new ArrayList<>();
        
        // Let all preys and predators act.
        /*
        for(Iterator<Animal> it = animals.iterator(); it.hasNext(); ) {
            Animal animal = it.next();
            animal.act(newAnimals,hour);
            //System.out.println("hour is "+hour);
            if(! animal.isAlive()) {
                it.remove();
            }
        }
        */
        
        //animal to living being
        
        for(Iterator<LivingBeing> it = livingBeings.iterator(); it.hasNext(); ) {
            LivingBeing livingBeing = it.next();
            livingBeing.act(newLivingBeings,hour);
            //System.out.println("hour is "+hour);
            if(!livingBeing.isAlive()) {
                it.remove();
            }
        }
        
        
               
        // Add the newly born preys and predators to the main lists.
        //animals.addAll(newAnimals);
        
        //animal to living being
        
        livingBeings.addAll(newLivingBeings);
        

        view.showStatus(step, field);
    }
        
    /**
     * Reset the simulation to a starting position.
     */
    public void reset()
    {
        step = 0;
        livingBeings.clear();
        populate();
        
        // Show the starting state in the view.
        view.showStatus(step, field);
    }
    
    /**
     * Randomly populate the field with preys and predators.
     */
    private void populate()
    {
        Random rand = Randomizer.getRandom();
        field.clear();
        for(int row = 0; row < field.getDepth(); row++) {
            for(int col = 0; col < field.getWidth(); col++) {
                for(Class<? extends LivingBeing> livingBeingClass: LivingBeingRegistry.getLivingBeingClass()){
                    try{
                        double probability = (double) livingBeingClass.getMethod("getCreationProbability").invoke(null);
                        if (rand.nextDouble()<= probability){
                            //System.out.println("animal added to field");
                            Location location = new Location(row,col);
                            Constructor<? extends LivingBeing> constructor = livingBeingClass.getConstructor(boolean.class,Field.class,Location.class);
                            LivingBeing livingBeing = constructor.newInstance(true,field,location);
                            livingBeings.add(livingBeing);
                            break;
                        }
                    }catch(Exception e){
                        e.printStackTrace();
                    }
                }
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
