package Statistics;

import Core.EventCore;
public class TimeStat {

    //dostane referenciu na vseobecne simulacny jadro

    //1. atr cas poslednej zmeny
    //2. atr suma hodnot
    // uzivate lsi tam poslal napr. novu hodnota vo fronte = 5 takze poznaci si do tej statistiky: aktualny stav doteraz bol 4, ten si pamata
    // pamata si cas poslednej zmeny
    // zobere si aktualny simulacny cas, ktory si nacita priamo z sim. jadra urobi si diferenciu: akt sim cas - cas poslednej zmeny * doterajsi stav v statistike a pripocita do sumy
    // a ked si vyziadam metodou priemer tak to vydeli aktualnym simulacnym casom.

    private EventCore core;
    private double lastChangeTime;
    private double sum;
    private double lastValue;

    public TimeStat(EventCore core) {
        this.core = core;
        this.lastChangeTime = 0;
        this.sum = 0;
        this.lastValue = 0;
    }

    public void add(double newValue) {
        double currentTime = core.getCurrentTime();
        sum += (currentTime - lastChangeTime) * lastValue;
        lastChangeTime = currentTime;
        lastValue = newValue;
    }

    public double getMean() {
        double currentTime = core.getCurrentTime();
        if (currentTime == 0) {
            return 0;
        }
        double totalSum = sum + lastValue * (currentTime - lastChangeTime);
        return totalSum / currentTime;
    }



}
