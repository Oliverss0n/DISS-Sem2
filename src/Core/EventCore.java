package Core;

import Event.*;
import Distributions.*;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;

public abstract class EventCore extends MonteCarloCore {

    //interface s refreshom (obs)
    //zoznam delegatov
    //metoda zaregistruj delegatov

    //na form1 zavolam refreshgui, kde zavola nad delegatmi refresh (nie v tejto triede)

    //delegati
    protected List<ISimDelegate> delegates;

    private boolean isVisualMode;

    protected PriorityQueue<Event> events;
    protected double currentTime;
    protected double maxTime;

    private boolean isPaused;
    protected EventSleep sleepEvent;

    private final LinkedList<SimLog> logQueue = new LinkedList<>();

    private double simStep = 0.5;

    protected double warmUpTime = 0.0;


    public EventCore(double max) {
        this.maxTime = max;
        this.events = new PriorityQueue<>();
        this.isPaused = false;
        this.delegates = new ArrayList<>();
        this.isVisualMode = false;
        this.sleepEvent = null;
    }

    public void planEvent(Event event) {
        if (event.getTime() >= this.currentTime) {
            events.add(event);
        }
    }



    protected abstract void beforeSimulation();

    protected void beforeReplication() {
        this.events.clear();
        this.currentTime = 0.0;
        this.logQueue.clear();

        if (this.isVisualMode) {
            this.sleepEvent = new EventSleep(this.currentTime, this, this.simStep);
            this.planEvent(this.sleepEvent);
        } else {
            this.sleepEvent = null;
        }
    }

    protected abstract void afterReplication();

    protected abstract void afterSimulation();


    @Override
    protected void doReplication() {
        while(this.running && !events.isEmpty()) {
            while(isPaused) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            Event current = events.poll();

            // OPRAVA ČASOVÉHO SKOKU: Ak udalosť presahuje maxTime,
            // nastavíme čas presne na limit a končíme.
            if (current.getTime() > maxTime) {
                currentTime = maxTime;
                break;
            }

            currentTime = current.getTime();
            current.execute();
        }

        // Poistka: Ak by fronta udalostí náhodou ostala prázdna skôr,
        // zarovnáme čas na maxTime pre korektné štatistiky TimeStat.
        if (this.running && currentTime < maxTime) {
            currentTime = maxTime;
        }
    }

    public double getCurrentTime() {
        return currentTime;
    }

    //----------------------------------------------------------- PO CHECKPOINTE -----------------------------------------------------------

    public boolean isPaused() {
        return isPaused;
    }

    public void setPaused(boolean paused) {
        isPaused = paused;
    }

    public void registerDelegate(ISimDelegate delegate)
    {
        delegates.add(delegate);
    }

    public void notifyDelegates() {
        for (ISimDelegate delegate : delegates) {
            delegate.refresh(this);
        }
    }

    public boolean isVisualMode() {
        return isVisualMode;
    }

    public void setVisualMode(boolean visual) {
        this.isVisualMode = visual;

        if (visual) {
            if (this.sleepEvent == null) {
                this.sleepEvent = new EventSleep(this.currentTime, this, 0.5);
                this.planEvent(this.sleepEvent);
            }
        } else {
            this.sleepEvent = null;
        }
    }

    public EventSleep getSleepEvent() {
        return sleepEvent;
    }

    public void setSleepEvent(EventSleep sleepEvent) {
        this.sleepEvent = sleepEvent;
    }

    public void setSimStep(double step) {
        this.simStep = step;
    }

    public void log(SimLog.LogType type, Object... params) {
        if (this.isVisualMode()) {
            logQueue.add(new SimLog(currentTime, type, params));
        }
    }

    public List<SimLog> drainLogs() {
        List<SimLog> copy = new ArrayList<>(logQueue);
        logQueue.clear();
        return copy;
    }

    public void setWarmUpTime(double warmUpTime) {
        this.warmUpTime = warmUpTime;
    }

    public double getWarmUpTime() {
        return this.warmUpTime;
    }

    public abstract void resetStatistics();

    public double getMaxTime() {
        return maxTime;
    }
}
