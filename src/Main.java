import Core.SimulationCore;

public class Main {
    public static void main(String[] args) {

        double maxTime = 10000;
        SimulationCore sim = new SimulationCore(maxTime);

        System.out.println("--- SPUSTAM TESTOVACIU REPLIKACIU ---");
        sim.runSimulation(10000);

        System.out.println("--- SIMULACIA SKONCILA ---");
    }
}