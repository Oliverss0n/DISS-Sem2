package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Box;
import Event.Customer;
import Event.EventSimulation;

import java.util.List;

public class EndXray extends EventSimulation {
    private Box box;

    public EndXray(double time, EventCore eventcore, Customer customer, Box box) {
        super(time, eventcore, customer);
        this.box = box;
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;

        this.eventCore.log(Core.SimLog.LogType.XRAY_END, this.customer.getId());

        Customer waitingForBox = simCore.getCustomerWaitingForBox(this.customer.getAssignedLine());

        if (waitingForBox != null && waitingForBox.getId() == this.box.getOwner().getId()) {

            simCore.clearCustomerWaitingForBox(this.customer.getAssignedLine());
            waitingForBox.incrementFinishedBoxes();
            this.eventCore.log(Core.SimLog.LogType.PICKUP_BOX, waitingForBox.getId());

            if (waitingForBox.getFinishedBoxesCount() < waitingForBox.getTotalBoxesAtStart()) {

                simCore.setCustomerWaitingForBox(waitingForBox);
            } else {
                simCore.setTakeUpBoxAvailable(waitingForBox, true);
                simCore.recordSystemTime(waitingForBox);
                this.eventCore.log(Core.SimLog.LogType.DEPARTURE, waitingForBox.getId());

                Customer nextInQueue = simCore.getFirstWaitingAtOutput(waitingForBox.getAssignedLine());
                if (nextInQueue != null) {
                    simCore.removeCustomerFromOutputQueue(nextInQueue);
                    simCore.setTakeUpBoxAvailable(nextInQueue, false);
                    simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, nextInQueue));
                }
            }
        } else {
            // Zákazník tu ešte nie je, box ide na pás
            simCore.addToOutputQueue(this.customer, this.box);
            this.eventCore.log(Core.SimLog.LogType.BOX_TO_OUTPUT_BELT, this.box.getOwner().getId());
        }

        simCore.setBoxCheckAvailable(this.customer, true);

        List<Box> boxQueue = simCore.getBoxQueueByCustomer(this.customer);
        Box nextBox = null;

        if (!boxQueue.isEmpty()) {
            nextBox = boxQueue.get(0);
        }

        if (nextBox != null) {
            if (!simCore.isOutputQueueFull(this.customer)) {
                simCore.pollFromBoxQueue(this.customer);
                simCore.setBoxCheckAvailable(this.customer, false);
                simCore.planEvent(new StartXray(this.getTime(), simCore, this.customer, nextBox));
            } else {
                this.eventCore.log(Core.SimLog.LogType.XRAY_WAIT_FULL_OUTPUT);
            }
        }

        Customer waitingGiveBox = simCore.getWaitingOnGiveBox(this.customer.getAssignedLine());
        if (waitingGiveBox != null && !simCore.isBoxQueueFull(this.customer)) {
            simCore.clearWaitingOnGiveBox(this.customer.getAssignedLine());
            simCore.planEvent(new GiveBox(this.getTime(), simCore, waitingGiveBox));
        }
    }
}