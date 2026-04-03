package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Customer;
import Event.EventSimulation;

public class EndMetalCheck extends EventSimulation {
    public EndMetalCheck(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;

        this.customer.setPassedMetalDetector(true);

        // 1. ROZHODNUTIE O OSOBNEJ PREHLIADKE (19%)
        if (simCore.getPersonalCheckBool().sample() == 1) {
            // Zákazník ide na prehliadku - detektor zostáva FALSE (zablokovaný)
            simCore.planEvent(new StartPersonalCheck(this.getTime(), simCore, this.customer));
            this.eventCore.log("Zákazník #" + customer.getId() + " → FAIL (pípnutie) → osobná prehliadka");
        } else {
            // 2. ČISTÝ PRECHOD - UVOĽNENIE DETEKTORA PRE ĎALŠIEHO
            Customer next = simCore.popFromMetalicQueue(this.customer);
            if (next != null) {
                simCore.planEvent(new StartMetalCheck(this.getTime(), simCore, next));
            } else {
                simCore.setMetalicAvailable(this.customer, true);
            }

            // 3. KAM IDE ZÁKAZNÍK PO DETEKTORE?
            if (this.customer.getTotalBoxesAtStart() == 0) {
                // Nemá boxy -> KONČÍ HNEĎ
                simCore.recordSystemTime(this.customer);
                this.eventCore.log("Zákazník #" + customer.getId() + " → odchádza z letiska (0 boxov)");
            } else {
                // Má boxy -> ide k výstupnému pásu
                if (simCore.isTakeUpBoxAvailable(this.customer)) {
                    // Miesto pri páse je voľné, ide rovno odoberať
                    simCore.setTakeUpBoxAvailable(this.customer, false);
                    simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, this.customer));
                } else {
                    // Musí sa postaviť do radu na odber
                    simCore.addCustomerToOutputQueue(this.customer);
                    this.eventCore.log("Zákazník #" + customer.getId() + " → čaká v rade na prístup k pásu");
                }
            }
        }
    }
}