import java.util.Scanner;
public class Start {
    public static void main(String[] args) {
        Simulator s= new Simulator();
        Scanner reader= new Scanner(System.in);

        while (true){
            System.out.println("press enter to continue simulation");
            String input=reader.next();
            if (input.equals("exit")) break;
            s.simulateOneStep();
        }
    }
}
