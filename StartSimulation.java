import java.util.Scanner;
public class StartSimulation {
    public static void main(String[] args){
        Scanner reader= new Scanner(System.in);
        Simulator s = new Simulator();
        while(true){
            String input= reader.next();
            if(input.equals("exit")) break;
            s.simulateOneStep();
        }
    }

}
