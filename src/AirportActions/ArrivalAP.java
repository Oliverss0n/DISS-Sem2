package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Customer;
import Event.EventSimulation;

public class ArrivalAP extends EventSimulation {
    public ArrivalAP(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;
        this.customer.setArrivalTime(this.getTime());

        // --- 1. PLÁNOVANIE ĎALŠIEHO PRÍCHODU ---
        double nextTime = this.getTime() + simCore.getArrivalGen().sample();

        // Tu ešte nevieme, do ktorej rady pôjde ďalší, tak mu zatiaľ
        // priradíme -1 alebo 0, to sa vyrieši až v jeho vlastnom execute.
        Customer nextCustomer = new Customer(this.customer.getId() + 1, simCore.getBoxCountGen().sample());
        ArrivalAP nextArrival = new ArrivalAP(nextTime, simCore, nextCustomer);
        simCore.planEvent(nextArrival);

        this.customer.setArrivalTimeInQueue(this.getTime());

        int q1Size = simCore.getQueue1().size();
        int q2Size = simCore.getQueue2().size();

        int chosenQueue;
        if (q1Size < q2Size) {
            chosenQueue = 1;
        } else if (q2Size < q1Size) {
            chosenQueue = 2;
        } else {
            // Použitie tvojho nového empirického generátora (50/50)
            chosenQueue = simCore.getChooseQueue().sample();
        }

        this.customer.setAssignedLine(chosenQueue);

        if (simCore.isGiveBoxAvailable(this.customer)) {
            simCore.setGiveBoxAvailable(this.customer, false);

            GiveBox givebox = new GiveBox(this.getTime(), simCore, this.customer);
            simCore.planEvent(givebox);
        } else {
            simCore.addCustomerToInitQueue(this.customer);
        }

            //this.eventCore.log("Zákazník #" + customer.getId() + " prišiel → linka " + customer.getAssignedLine());
    }
}
