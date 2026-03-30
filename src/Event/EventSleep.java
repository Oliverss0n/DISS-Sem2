package Event;

import Core.EventCore;

public class EventSleep extends Event {

    private double simStep;

    //pouzit array navrhla AI
    private long[] sleepTime; // ← pole = zdieľaná referencia

    public EventSleep(double time, EventCore eventCore, double simStep, long[] sleepTime) {
        super(time, eventCore);
        this.simStep = simStep;
        this.sleepTime = sleepTime; // ← všetky inštancie ukazujú na to isté pole
    }

    // EventSleep.execute():
    @Override
    public void execute() {
        try {
            Thread.sleep(sleepTime[0]);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        this.eventCore.notifyDelegates(); // refresh PO sleep, nie pred
        eventCore.planEvent(new EventSleep(
                this.getTime() + simStep, eventCore, simStep, sleepTime
        ));
    }

    public void setSleepTime(long ms) {
        this.sleepTime[0] = ms; // ← zmena sa prejaví vo VŠETKÝCH inštanciách
    }
}