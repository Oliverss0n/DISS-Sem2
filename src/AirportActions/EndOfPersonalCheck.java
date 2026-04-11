package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Customer;
import Event.EventSimulation;

public class EndOfPersonalCheck extends EventSimulation {
    public EndOfPersonalCheck(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;

        this.eventCore.log(Core.SimLog.LogType.PERSONAL_CHECK_END, this.customer.getId());

        simCore.setPersonalAvailable(this.customer, true);

        Customer next = simCore.popFromMetalicQueue(this.customer);
        if (next != null) {
            simCore.planEvent(new StartMetalCheck(this.getTime(), simCore, next));
        } else {
            simCore.setMetalicAvailable(this.customer, true);
        }

        if (this.customer.getTotalBoxesAtStart() == 0) {
            simCore.recordSystemTime(this.customer);
            this.eventCore.log(Core.SimLog.LogType.DEPARTURE, this.customer.getId());
        } else {
            if (simCore.isTakeUpBoxAvailable(this.customer)) {
                simCore.setTakeUpBoxAvailable(this.customer, false);
                simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, this.customer));
            } else {
                simCore.addCustomerToOutputQueue(this.customer);
                this.eventCore.log(Core.SimLog.LogType.OUTPUT_QUEUE_WAIT, this.customer.getId());
            }
        }
    }
}