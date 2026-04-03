package GUI;

import java.util.List;

public interface ISimView {
    void setPresenter(SimPresenter presenter);
    boolean isVisualMode();
    int getSpeedSliderValue();

    // Ovládanie tlačidiel
    void setControlsRunning(boolean isRunning);
    void updatePauseButton(boolean isPaused);

    // Štatistiky
    void updateGlobalStats(double time, int reps, double avgWait, double avgLen);

    // Tabuľky a bary (prijímajú len čisté Stringy a čísla, žiadne objekty z Modelu!)
    void updateLine1(List<String[]> initQ, List<String[]> xrayQ, List<String[]> metalQ,
                     List<String[]> outBoxQ, List<String[]> outCustQ, int[] progressBars);

    void updateLine2(List<String[]> initQ, List<String[]> xrayQ, List<String[]> metalQ,
                     List<String[]> outBoxQ, List<String[]> outCustQ, int[] progressBars);

    void appendLogs(List<String> logs);
}