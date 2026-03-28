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

    @Override
    public void execute() {
        this.eventCore.notifyDelegates();

        try {
            Thread.sleep(sleepTime[0]); // ← čítaš aktuálnu hodnotu
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        EventSleep next = new EventSleep(
                this.getTime() + simStep, this.eventCore, this.simStep, this.sleepTime // ← to isté pole
        );
        this.eventCore.planEvent(next);
    }

    public void setSleepTime(long ms) {
        this.sleepTime[0] = ms; // ← zmena sa prejaví vo VŠETKÝCH inštanciách
    }
}