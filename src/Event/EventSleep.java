package Event;

import Core.EventCore;

public class EventSleep extends Event {
    private double simStep;

    // static zabezpečí, že hodnota je zdieľaná všetkými inštanciami
    private static long sleepTime = 100;

    public EventSleep(double time, EventCore eventCore, double simStep) {
        super(time, eventCore);
        this.simStep = simStep;
    }

    @Override
    public void execute() {
        try {
            // Použije aktuálnu statickú hodnotu
            Thread.sleep(sleepTime);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        this.eventCore.notifyDelegates();

        // Plánujeme ďalší spánok (nemusíme nič odovzdávať, static tam proste je)
        eventCore.planEvent(new EventSleep(this.getTime() + simStep, eventCore, simStep));
    }

    // Statická metóda, ktorú zavoláš z GUI
    public static void setGlobalSleepTime(long ms) {
        sleepTime = ms;
    }
}