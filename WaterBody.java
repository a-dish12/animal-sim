
/**
 * Write a description of class WaterBody here.
 *
 * @author Yakshdevsing Boodhun and Melrin D'mello
 * @version 2025.02.18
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
