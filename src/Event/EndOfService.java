package Event;

import Core.SimulationCore;

public class EndOfService extends EventSimulation{


    public EndOfService(double time, SimulationCore simulationCore, Customer customer) {
        super(time, simulationCore, customer);
    }

    @Override
    public void execute() {
        if (!simulationCore.isQueueEmpty()) {
            Customer nextCustomer = simulationCore.getFirstCustomer();
            StartOfService nextStart = new StartOfService(this.getTime(), simulationCore, nextCustomer);
            simulationCore.planEvent(nextStart);
        } else {
            simulationCore.setAvailable(true);
        }
    }

}
