package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Box;
import Event.Customer;
import Event.EventSimulation;

public class PickUpBoxes extends EventSimulation {
    public PickUpBoxes(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;

        // vyber prepravku z výstupného pásu
        Box box = simCore.popFromOutputQueue(this.customer);
        if (box != null) {
            this.customer.incrementFinishedBoxes();
            simCore.log("Zákazník #" + customer.getId() + " odobral prepravku z výstupného pásu");

            // uvoľnilo sa miesto → môže ísť ďalšia prepravka cez xray
            Box nextBox = simCore.getBoxQueueByCustomer(this.customer).poll();
            if (nextBox != null && !simCore.isBoxCheckAvailable(this.customer)) {
                // xray bol zablokovaný výstupným pásom → teraz môže ísť
                simCore.planEvent(new StartXray(this.getTime(), simCore, this.customer, nextBox));
            }
        }

        // ak má zákazník ešte prepravky na výstupnom páse, príde znovu
        if (this.customer.getFinishedBoxesCount() < this.customer.getTotalBoxesAtStart()) {
            simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, this.customer));
        } else if (this.customer.canLeaveAirport()) {
            simCore.setTakeUpBoxAvailable(this.customer, true);
            simCore.log("Zákazník #" + customer.getId() + " → opustil letisko");
        }
    }
}
