package Event;

import Core.EventCore;

public class EventSleep extends Event{
    //bude pouzivat len to jadro (event core)


    //atributy navrhnute AI
    private long sleepTime; // parameter "A" - cas v realnom case, na ktory sa ma uspat vlakno, editovatelne cez gui,

    private double simStep; // parameter "B" - cas v simulacnom case, kedy sa ma naplanovat dalsi event, teda kedy sa ma naplanovat tento event znovu

    public EventSleep(double time, EventCore eventCore, double simStep, long sleepTime) {
        super(time, eventCore);
        this.simStep = simStep;
        this.sleepTime = sleepTime;
    }

    @Override
    public void execute() {
        //naplanuje sameho seba na casovu os a zavola sleep
        //premenna "A", premenna "B"
        //cely tento event bude robit len to, ze uspi to vlakno na nejaky cas "A" (v millis nasho casu) a naplanuje sameho seba na cas "B" (v simulacnom case)

        //ked uzivatel bude chciet sledovat tu simulaciu (jeden z tych 2 rezimov)

        //spomalenie vyriesime takisto tu, ale to bude uz v jednotkach nasho sim casu, to je ta premenna "A" a zase to spomalenie sa aplikuje pravidelne. a teda ked si nastavim nejaku rychlost tak mi to tou rychlostou pojde bez ohladu na to kolko je tam udalosti medzi tym
        // vdaka tymto parametrom "A" a "B" budeme vediet aj spomalit simulaciu, treba na ne getter/setter, kedze sa budu dat nastavoat na gui
        //pripadne ten parameter B nastasvim ako dostatocne maly fixne a bude sa menit len ten sleep a ten mozem vytiahnut ako nejaky slider (rychlost simulacie)
        //parameter B nemusi byt na GUI

        try {
            Thread.sleep(sleepTime);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        EventSleep next = new EventSleep(this.getTime() + simStep, this.eventCore, this.simStep, this.sleepTime);
        this.eventCore.planEvent(next);



    }

    public long getSleepTime() {
        return sleepTime;
    }

    public void setSleepTime(long sleepTime) {
        this.sleepTime = sleepTime;
    }

    public double getSimStep() {
        return simStep;
    }

    public void setSimStep(double simStep) {
        this.simStep = simStep;
    }
}
