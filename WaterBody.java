
/**
 * Write a description of class WaterBody here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class WaterBody
{
    // instance variables - replace the example below with your own
    private int[] rows;
    private int[] cols;

    /**
     * Constructor for objects of class WaterBody
     */
    public WaterBody(int[] rows,int[] cols)
    {
        // initialise instance variables
        this.rows=rows;
        this.cols=cols;

    }

    public int[] getRows(){
        return rows;
    }

    public int[] getCols(){
        return cols;
    }


}
