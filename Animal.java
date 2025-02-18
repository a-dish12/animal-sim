import java.util.List;
import java.util.Random;
import java.util.Iterator;

/**
 * A class representing shared characteristics of animals.
 * 
 * @author David J. Barnes, Michael Kölling, Yakshdevsing Boodhun and Melrin D'mello
 * @version 2025.02.18
 */
public abstract class Animal extends LivingBeing
{
      // animal's gender
    private String gender;
    // whether that jaguar can conceive or not
    private boolean canConceive;
    // how long the animal needs to wait until it can mate again
    private static final  int INTER_BIRTH_INTERVAL=10;

    // probability of infecting animals when first starting simulation
    private static final double INFECTION_PROB_AT_BIRTH=0.4;

    // probability of infecting predator when prey is infected
    private static final double INFECTION_PROB_WHEN_CONSUMING=0.4;

    // probability of infecting neighbouring animals
    private static final double INFECTION_PROB_WITH_CONTACT=0.3;

    private static final int CURE_INTERVAL=5;

    private static final double DISEASE_FATALITY_INCREMENT=0.005;

    // step count when animal last conceived
    private int stepConceived;
    // step count when animal last infected
    private int stepInfected;
    
    private static int count=0;

    //whether animal is infected or not
    private boolean infected;

    // how fatal the disease is
    private double diseaseFatalityRate;
    
    private static final Random rand = Randomizer.getRandom();
    
    /**
     * Create a new animal at location in jungle.
     * 
     * @param jungle The jungle currently occupied.
     * @param location The location within the jungle.
     */
    public Animal(Jungle jungle, Location location)
    
    {
       super(jungle,location);
       gender= rand.nextBoolean() ? "MALE": "FEMALE";
       canConceive=true;
       diseaseFatalityRate=0.01;
    }
    
    
    /**
     *
     * @return how many steps before animal is cured
     */
    public static int getCureInterval(){
        return CURE_INTERVAL;
    }

    /**
     * makes animal infected
     */
    public void setInfectedToTrue(){
        infected=true;
    }

    /**
     * animal no longer infected
     */
    public void setInfectedToFalse(){
        infected=false;
    }

    /**
     *
     * @return whether animal is infected or not
     */
    public boolean isInfected(){
        return infected;
    }

    /**
     *
     * @return the probability of an animal being infected
     */

    public static double getInfectionProbAtBirth(){
        return INFECTION_PROB_AT_BIRTH;
    }
    
    /**
     * Make this animal act - that is: make it do
     * whatever it wants/needs to do.
     * @param newAnimals A list to receive newly born animals.
     */
    abstract public void act(List<LivingBeing> newLivingBeings);
    /**
     * changes the food level of the animal
     * @param the value received after consuming given prey
     */
    abstract public void setFoodLevel(int foodValue);
    /**
     * returns the gender of that animal
     */
    public String getGender(){
        return gender;
    }
    
    abstract public boolean giveBirth(List<LivingBeing> livingBeings);

    public int getStepInfected(){
        return stepInfected;
    }

    public void setStepInfected(int step){
        stepInfected=step;
    }

    /**
     * @return whether this animal can conceive or not
     */
    private boolean conceiveStatus(){
        return canConceive;
    }


    private void setConceiveToFalse(){
        canConceive=false;
    }
    private void setConceiveToTrue(){
        canConceive=true;
    }

    /**
     *
     * @return the step at which the animal last conceived
     */
    private int getStepConceived(){
        return stepConceived;
    }

    /**
     *
     * @param step when the animal just conceived
     */
    private void setStepConceived(int step){
        stepConceived=step;
    }
    
    
    /**
     * this method was removed from all animal classes and placed here to avoid code duplication
     * it looks for preys nearby, checks whether it can eat it or not using PredatorPrey class and
     * adjust food level of predator
     * @ param predator- the animal about to eat 
     */
    
      protected Location findFood(Animal predator)
    {
        Jungle jungle = getJungle();
        List<Location> adjacent = jungle.adjacentLocations(getLocation());
        Iterator<Location> it = adjacent.iterator();
        while(it.hasNext()) {           //iterates over all free nearby locations
            Location where = it.next();
            Object livingBeing = jungle.getObjectAt(where); // gets Object at this location

            if(PredatorPrey.canEat(predator.getClass(),livingBeing)){                    //checks if animal instance can eat this object      
                count++;
                //System.out.println(predator.getClass().getSimpleName()+" is at "+predator.getLocation().getRow()+":"+predator.getLocation().getCol());
                //System.out.println("where: "+where.getRow()+":"+where.getCol() );

                LivingBeing creature= (LivingBeing) livingBeing;
                System.out.println(predator + " ate " +creature);
                creature.setDead();
                predator.setFoodLevel(PredatorPrey.getFoodValue(creature.getClass()));      // replenish food level by food value of prey


                if(creature instanceof Animal){         // checks if animal is being eaten
                  infectPredatorAfterEating(predator,(Animal) creature);
                }

                /*
                if (predator instanceof Jaguar || predator instanceof HarpyEagle){
                    if(field.getWeather() == Weather.FOGGY) {
                        System.out.println("too foggy to see to eat");
                    }
                    else {
                        //
                    }
                }  
                */
                return where;
            }
        } 
        return null;
    }
    
     public void infectNeighbouringAnimals(Animal infectedAnimal){

        Jungle jungle=infectedAnimal.getJungle();
        List<Location> adjacent = jungle.adjacentLocations(getLocation());

        for(Iterator<Location> it= adjacent.iterator();it.hasNext();){
            Location loc=it.next();
            Object object=jungle.getObjectAt(loc);
            if(object instanceof Animal && rand.nextDouble()<=INFECTION_PROB_WITH_CONTACT){
                Animal animal= (Animal) object;
                if(!animal.isInfected()){           //should only infect those who are not already infected
                    animal.setInfectedToTrue();
                    animal.setStepInfected(jungle.getStep());
                    System.out.println(animal + " has been infected through contact by "+infectedAnimal);
                }

            }

        }

    }

    /**
     * if infected prey is eaten, use randDouble to see if predator should be infected
     * @param predator
     * @param creature
     */
    public void infectPredatorAfterEating(Animal predator,Animal creature){
        if (creature.isInfected()){          // see if disease can be spread to predator
            if (rand.nextDouble()<=INFECTION_PROB_WHEN_CONSUMING){
                System.out.println("predator "+ predator+" will be infected after consuming infected prey "+creature);
                predator.setInfectedToTrue();                 // predator infected
                predator.setStepInfected(predator.getJungle().getStep());
            }
        }
    }
    /**
     * Check whether the animal is alive or not.
     * @return true if the animal is still alive.
     */
    protected boolean isAlive()
    {
        return super.isAlive();
    }
    /**
     * returns whether there is a member of the same species but opposite gender nearby
     * @ param location - where the animal currently is, animalToMate - the actual animal
     */
    protected void attemptToMate(Location location,Animal animalToMate,List<LivingBeing>newLivingBeings){
        List<Location> nearby=getJungle().adjacentLocations(location);
        for(Location loc: nearby ){
            Object object = getJungle().getObjectAt(loc);
            if(object !=null){              //check to see if living being
                if(animalToMate.getClass()==object.getClass()){             //check to see if same species
                    Animal animalObject=(Animal) object;
                    if(!animalToMate.getGender().equals(animalObject.getGender())){         //checks to see if opposite gender
                        if(checkCanConceive(animalToMate,animalObject,newLivingBeings)){        // check if female can conceive or not
                            //System.out.println("first"+ animalObject.getClass().getSimpleName()+"Mate location is "+ animalToMate.getLocation().getRow()+ ","+animalToMate.getLocation().getCol());
                            //System.out.println("second"+ animalObject.getClass().getSimpleName()+"Mate location is "+ animalObject.getLocation().getRow()+ ","+animalObject.getLocation().getCol());
                        }
                    }
                }
            }
        }
    }
    /**
     * checks whether female can conceive or not and also triggers birth of new animals
     * when needed, the step when the animal last conceived and the current step shows
     * whether they can give birth again, animals should wait for the inter birth interval
     * to conceive again
     * @param mateOne
     * @param mateTwo
     * @param newLivingBeings
     * @return whether the female conceived or not
     */
    private boolean checkCanConceive(Animal mateOne,Animal mateTwo,List<LivingBeing>newLivingBeings){
        Animal female;
        if (mateOne.getGender().equals("FEMALE")){      // finds which one is a female
            female=mateOne;
        }else{
            female=mateTwo;
        }

        if(female.conceiveStatus()){        // can conceive?
            if (female.giveBirth(newLivingBeings)){     //if the female gave birth, cannot conceive for some time
                female.setConceiveToFalse();
                //System.out.println(female+"just gave birth, so cannot conceive for some time");
                //System.out.println("location of this animal is "+ female.getLocation().getRow()+":"+female.getLocation().getCol());
                female.setStepConceived(female.getJungle().getStep()); // keep track of step when animal gave birth
                //System.out.println("step conceived: "+female.getStepConceived());
                return true;
            }
        }else{
            if((female.getJungle().getStep()-getStepConceived())<INTER_BIRTH_INTERVAL){     // check if interBirthInterval has elapsed
                //System.out.println("female" + female+" cannot conceive, step conceived: "+ female.getStepConceived()+" currentStep "+female.getField().getStep());
            }
            else{
                //System.out.println("interBirthInterval elapsed for "+ female);
                female.setConceiveToTrue();         // animal can conceive again but not this step
            }
        }
        return false;
    }
    

    /**
     * Indicate that the animal is no longer alive.
     * It is removed from the jungle.
     */
    protected void setDead()
    {
        //System.out.println(this.getClass().getSimpleName()+" died");
        super.setDead();
    }

    /**
     * Return the animal's location.
     * @return The animal's location.
     */
    protected Location getLocation()
    {
        return super.getLocation();
    }
    
    /**
     * Place the animal at the new location in the given jungle.
     * @param newLocation The animal's new location.
     */
    protected void setLocation(Location newLocation)
    {
       super.setLocation(newLocation);
    }
    
    /**
     * Return the animal's jungle.
     * @return The animal's jungle.
     */
    protected Jungle getJungle()
    {
        return super.getJungle();
    }
}
