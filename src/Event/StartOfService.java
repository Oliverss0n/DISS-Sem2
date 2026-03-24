package Event;

import Core.EventCore;
import Core.SimulationCore;

public class StartOfService extends EventSimulation {

    public StartOfService(double time, EventCore eventCore, Customer customer) {
        super(time, eventCore, customer);
    }

    @Override
    public void execute() {
        SimulationCore simCore = (SimulationCore) this.eventCore;

        //tieto 2 riadky vygenerovvane pomocou AI pre prácu so štatistikami
        double waited = this.getTime() - this.customer.getArrivalTimeInQueue();
        simCore.getWaitTimeStat().add(waited);
        //

        double duration = simCore.getServiceGen().sample();
        double endTime = this.getTime() + duration;

        EndOfService endEvent = new EndOfService(endTime, simCore, this.customer);

        simCore.planEvent(endEvent);
    }

    //pomocny vypis vygenerovany AI
    @Override
    public String toString() {
        return String.format("%8.2f | START OBS | Zakaznik #%d ide na rad",
                getTime(), customer.getId());
    }
}