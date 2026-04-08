package Event;

import Core.EventCore;

public class EventSleep extends Event {
    private double simStep;

    private static long sleepTime = 100;

    public EventSleep(double time, EventCore eventCore, double simStep) {
        super(time, eventCore);
        this.simStep = simStep;
    }

    @Override
    public void execute() {
        try {
            Thread.sleep(sleepTime);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        this.eventCore.notifyDelegates();

        if (eventCore.isVisualMode()) {
            eventCore.planEvent(new EventSleep(this.getTime() + simStep, eventCore, simStep));
        }
    }

    public static void setGlobalSleepTime(long ms) {
        sleepTime = ms;
    }
}