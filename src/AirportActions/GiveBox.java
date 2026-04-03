package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Box;
import Event.Customer;
import Event.EventSimulation;

public class GiveBox extends EventSimulation {
    public GiveBox(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;

        // 1. Ak zákazník už nemá/nemal prepravky, ide na detektor a uvoľní miesto
        if (!this.customer.hasBoxes()) {
            posliNaMetalCheck(simCore);
            uvolniGiveBox(simCore);
            return;
        }

        // 2. Kontrola, či je na vstupnom páse miesto pre prepravku (max 4)
        if (simCore.isBoxQueueFull(this.customer)) {
            // Pás je plný, zákazník ostáva stáť na začiatku a čaká na prebudenie (z EndXray alebo StartXray)
            simCore.setWaitingOnGiveBox(this.customer);
            this.eventCore.log("Zákazník #" + customer.getId() + " - pás plný, čaká s prepravkou v ruke.");
            return;
        }

        // 3. Odovzdanie JEDNEJ prepravky
        Box box = this.customer.giveNextBox();

        // Stroj sa zapne len ak je voľný A ZÁROVEŇ nie je plný výstupný pás
        if (simCore.isBoxCheckAvailable(this.customer) && !simCore.isOutputQueueFull(this.customer)) {
            simCore.setBoxCheckAvailable(this.customer, false);
            simCore.planEvent(new StartXray(this.getTime(), simCore, this.customer, box));
            this.eventCore.log("Zákazník #" + customer.getId() + " položil prepravku -> smer Röntgen.");
        } else {
            // Ak je stroj obsadený ALEBO je plný výstup, prepravka ide na pás pred röntgen
            simCore.addToBoxQueue(this.customer, box);
            this.eventCore.log("Zákazník #" + customer.getId() + " položil prepravku na pás.");
        }

        // 4. Rozhodnutie čo ďalej
        if (this.customer.hasBoxes()) {
            // Má ďalšie prepravky, naplánuje si ďalšie položenie (napr. o 0.1s pre simuláciu manipulácie)
            simCore.planEvent(new GiveBox(this.getTime() + 0.1, simCore, this.customer));
        } else {
            // Odovzdal poslednú prepravku -> môže ísť na detektor a uvoľniť vstupnú pozíciu
            posliNaMetalCheck(simCore);
            uvolniGiveBox(simCore);
        }
    }

    private void posliNaMetalCheck(AirportSimulationCore simCore) {
        if (simCore.isMetalicAvailable(this.customer)) {
            simCore.setMetalicAvailable(this.customer, false);
            simCore.planEvent(new StartMetalCheck(this.getTime(), simCore, this.customer));
            this.eventCore.log("Zákazník #" + customer.getId() + " odovzdal všetko -> Metalcheck ihneď.");
        } else {
            simCore.addCustomerToMETALICQueue(this.customer);
            this.eventCore.log("Zákazník #" + customer.getId() + " odovzdal všetko -> čaká na Metalcheck.");
        }
    }

    private void uvolniGiveBox(AirportSimulationCore simCore) {
        simCore.setGiveBoxAvailable(this.customer, true);
        Customer next = simCore.popFromInitQueue(this.customer);
        if (next != null) {
            simCore.setGiveBoxAvailable(next, false);
            simCore.planEvent(new GiveBox(this.getTime(), simCore, next));
            this.eventCore.log("Uvoľnený vstup -> nastupuje zákazník #" + next.getId());
        }
    }
}