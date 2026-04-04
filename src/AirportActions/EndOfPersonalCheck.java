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

        // 1. UVOĽNENIE DETEKTORA (keďže EndMetalCheck ho pri pípnutí nechal obsadený)
        Customer next = simCore.popFromMetalicQueue(this.customer);
        if (next != null) {
            simCore.planEvent(new StartMetalCheck(this.getTime(), simCore, next));
        } else {
            simCore.setMetalicAvailable(this.customer, true);
        }

        // 2. ROZHODNUTIE, KAM IDE ZÁKAZNÍK PO PREHLIADKE
        if (this.customer.getTotalBoxesAtStart() == 0) {
            // Zákazník nemá prepravky -> definitívne odchádza zo systému
            simCore.recordSystemTime(this.customer);
            this.eventCore.log(Core.SimLog.LogType.DEPARTURE, this.customer.getId());
        } else {
            // Zákazník má prepravky -> ide k výstupnému pásu
            if (simCore.isTakeUpBoxAvailable(this.customer)) {
                // Miesto pri páse je voľné, ide hneď k nemu
                simCore.setTakeUpBoxAvailable(this.customer, false); // Obsadí miesto
                simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, this.customer));
            } else {
                // Musí sa postaviť do radu čakajúcich na prístup k pásu
                simCore.addCustomerToOutputQueue(this.customer);
                this.eventCore.log(Core.SimLog.LogType.OUTPUT_QUEUE_WAIT, this.customer.getId());
            }
        }
    }
}