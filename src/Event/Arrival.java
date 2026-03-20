package Event;

import Core.SimulationCore;

public class Arrival extends EventSimulation {



    public Arrival(double time, SimulationCore simulationCore, Customer customer) {
        super(time, simulationCore, customer);
    }


    @Override
    public void execute() {

        double nextTime = this.getTime() + simulationCore.getArrivalGen().sample();
        Arrival nextArrival = new Arrival(nextTime, simulationCore, new Customer());
        simulationCore.planEvent(nextArrival);

        if (simulationCore.isAvailable()) {
            simulationCore.setAvailable(false);
            StartOfService start = new StartOfService(this.getTime(), simulationCore, this.customer);
            simulationCore.planEvent(start);
        } else {
            simulationCore.addCustomerToQueue(this.customer);
        }

    }

}
