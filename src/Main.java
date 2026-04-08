import Core.AirportSimulationCore;
import Core.SimulationCore;

public class Main {
    public static void main(String[] args) {

        double maxTime = 86400;//31_536_000;
        AirportSimulationCore sim = new AirportSimulationCore(maxTime,360000);//

        sim.setDailyCapacity(5760);

        System.out.println("------ TEST -----");
        sim.runSimulation(1000);

        double priemer = sim.getAvgSystemTime();
        double ciLow = sim.getSystemTimeCILower();
        double ciHigh = sim.getSystemTimeCIUpper();

        System.out.printf("Priemerny cas v systeme: %.2f minut\n", priemer);
        System.out.printf("95%% Interval spolahlivosti: <%.2f, %.2f>\n", ciLow, ciHigh);

        System.out.println("--- Koniec ---");
    }
}