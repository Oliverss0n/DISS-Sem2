package Event;

import Core.EventCore;
import Core.SimulationCore;

public class Arrival extends EventSimulation {



    public Arrival(double time, EventCore eventCore, Customer customer) {
        super(time, eventCore, customer);
    }


    @Override
    public void execute() {
        SimulationCore simCore = (SimulationCore) this.eventCore;

        double nextTime = this.getTime() + simCore.getArrivalGen().sample();
        //Arrival nextArrival = new Arrival(nextTime, simCore, new Customer(this.customer.getId()+1));
        //simCore.planEvent(nextArrival);

        if (simCore.isAvailable()) {
            simCore.setAvailable(false);

            //riadok navrhla AI pre prácu so štatistikami
            this.customer.setArrivalTimeInQueue(this.getTime());
            StartOfService start = new StartOfService(this.getTime(), simCore, this.customer);
            simCore.planEvent(start);
        } else {
            simCore.addCustomerToQueue(this.customer);
        }
    }

    //pomocny vypis vygenerovany AI
    @Override
    public String toString() {
        return String.format("%8.2f | PRICHOD   | Zakaznik #%d prichadza",
                getTime(), customer.getId());
    }



}
