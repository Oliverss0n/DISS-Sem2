package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Box;
import Event.Customer;
import Event.EventSimulation;

import java.util.LinkedList;
import java.util.List;

public class PickUpBoxes extends EventSimulation {
    public PickUpBoxes(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;

        if (this.customer.getTotalBoxesAtStart() == 0) {
            simCore.setTakeUpBoxAvailable(this.customer, true);
            simCore.recordSystemTime(this.customer);
            this.eventCore.log(Core.SimLog.LogType.DEPARTURE, this.customer.getId());

            Customer nextInQueue = simCore.getFirstWaitingAtOutput(this.customer.getAssignedLine());
            if (nextInQueue != null) {
                simCore.removeCustomerFromOutputQueue(nextInQueue);
                simCore.setTakeUpBoxAvailable(nextInQueue, false);
                simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, nextInQueue));
            }
            return;
        }

        List<Box> outQueue = simCore.getOutputQueueByCustomer(this.customer);
        Box box = null;

        if (!outQueue.isEmpty()) {
            Box firstBox = outQueue.get(0);

            if (firstBox.getOwner().getId() == this.customer.getId()) {
                box = firstBox;
            }
        }

        if (box != null) {
            outQueue.remove(box);

            this.customer.incrementFinishedBoxes();
            this.eventCore.log(Core.SimLog.LogType.PICKUP_BOX, this.customer.getId());

            if (simCore.isBoxCheckAvailable(this.customer)) {
                Box waitingBox = simCore.pollFromBoxQueue(this.customer);

                if (waitingBox != null) {
                    simCore.setBoxCheckAvailable(this.customer, false);

                    simCore.planEvent(new StartXray(this.getTime(), simCore, waitingBox.getOwner(), waitingBox));

                    Customer waitingGiveBox = simCore.getWaitingOnGiveBox(this.customer.getAssignedLine());
                    if (waitingGiveBox != null) {
                        simCore.clearWaitingOnGiveBox(this.customer.getAssignedLine());
                        simCore.planEvent(new GiveBox(this.getTime(), simCore, waitingGiveBox));
                    }
                }
            }

            if (this.customer.getFinishedBoxesCount() < this.customer.getTotalBoxesAtStart()) {
                simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, this.customer));
            } else {
                simCore.setTakeUpBoxAvailable(this.customer, true);
                simCore.recordSystemTime(this.customer);
                this.eventCore.log(Core.SimLog.LogType.DEPARTURE, this.customer.getId());

                Customer nextInQueue = simCore.getFirstWaitingAtOutput(this.customer.getAssignedLine());
                if (nextInQueue != null) {
                    simCore.removeCustomerFromOutputQueue(nextInQueue);
                    simCore.setTakeUpBoxAvailable(nextInQueue, false);
                    simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, nextInQueue));
                }
            }
        } else {

            simCore.setCustomerWaitingForBox(this.customer);
            this.eventCore.log(Core.SimLog.LogType.OUTPUT_BLOCK_WAIT, this.customer.getId());
        }
    }
}