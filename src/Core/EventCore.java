package Core;

import Event.*;
import Distributions.*;

import java.util.ArrayList;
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
    private double maxTime;

    private boolean isPaused;
    protected EventSleep sleepEvent;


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

        if (this.isVisualMode) {
            this.sleepEvent = new EventSleep(this.currentTime, this, 0.5);
            this.planEvent(this.sleepEvent);
        } else {
            this.sleepEvent = null;
        }
    }

    protected abstract void afterReplication();

    protected abstract void afterSimulation();


    @Override
    protected void doReplication() {
        //pri predcasnom ukonceni - potrebujem si poznacit stav simulacie, ze ta replikacia nedobehla cela
        // vysledky robim len z dokoncenych replikacii

        while(this.running && !events.isEmpty()) {
            while(isPaused) { //cez getter/setter nastavovat na gui
                try {
                    Thread.sleep(100); //takto?
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            Event current = events.poll();
            currentTime = current.getTime();

            if(currentTime > maxTime) {
                break;
            }

            current.execute();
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




}
