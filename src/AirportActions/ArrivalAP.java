package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Core.SimulationCore;
import Event.Customer;
import Event.EventSimulation;
import Event.StartOfService;

public class ArrivalAP extends EventSimulation {
    public ArrivalAP(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;
        double nextTime = this.getTime() + simCore.getArrivalGen().sample();

        //Arrival nextArrival = new Arrival(nextTime, simCore, new Customer(this.customer.getId()+1));
        //simCore.planEvent(nextArrival);
/*
        if (simCore.isAvailable()) {
            simCore.setAvailable(false);

            //riadok navrhla AI pre prácu so štatistikami
            this.customer.setArrivalTimeInQueue(this.getTime());
            StartOfService start = new StartOfService(this.getTime(), simCore, this.customer);
            simCore.planEvent(start);
        } else {
            simCore.addCustomerToQueue(this.customer);
        }
*/

    }
}
