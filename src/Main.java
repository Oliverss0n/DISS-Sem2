import Core.SimulationCore;

public class Main {
    public static void main(String[] args) {

        double maxTime = 1000000000;
        SimulationCore sim = new SimulationCore(maxTime);

        System.out.println("--- SPUSTAM TESTOVACIU REPLIKACIU ---");
        sim.runSimulation(1);

        System.out.println("--- SIMULACIA SKONCILA ---");
    }
}