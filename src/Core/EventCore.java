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
    protected List<ISimDelegate> delegates = new ArrayList<>();

    protected PriorityQueue<Event> events;
    protected double currentTime;
    private double maxTime;

    private boolean isPaused;


    public EventCore(double max) {
        this.maxTime = max;
        this.events = new PriorityQueue<>();
        this.isPaused = false;
    }

    public void planEvent(Event event) {
        if (event.getTime() >= this.currentTime) {
            events.add(event);
        }
    }



    protected abstract void beforeSimulation();

    protected abstract void beforeReplication();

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

    // v EventCore — pridaj:
    public void log(String message) {
        this.lastLog = String.format("[%8.2f] %s", currentTime, message);
        notifyDelegates(); // GUI si sám vytiahne log cez getLastLog()
    }

    // alebo jednoduchšie — pridaj do AirportSimulationCore:
    private String lastLog = "";


    public String getLastLog() { return lastLog; }

}
