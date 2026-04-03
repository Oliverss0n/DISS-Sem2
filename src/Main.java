import Core.AirportSimulationCore;
import Core.SimulationCore;

public class Main {
    public static void main(String[] args) {

        double maxTime = 86400;
        AirportSimulationCore sim = new AirportSimulationCore(maxTime);

        System.out.println("------ TEST -----");
        sim.runSimulation(10000);

        System.out.println("--- Koniec ---");
    }
}