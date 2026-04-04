package GUI;

import java.util.List;

public interface ISimView {
    void setPresenter(SimPresenter presenter);
    boolean isVisualMode();
    int getSpeedSliderValue();

    void setControlsRunning(boolean isRunning);
    void updatePauseButton(boolean isPaused);

    // Pridané všetky 5 sledované štatistiky
    void updateGlobalStats(double time, int reps, double avgWait, int served, double initLen, double outLen);

    void updateLine1(List<String[]> initQ, List<String[]> xrayQ, List<String[]> metalQ,
                     List<String[]> outBoxQ, List<String[]> outCustQ, int[] progressBars);

    void updateLine2(List<String[]> initQ, List<String[]> xrayQ, List<String[]> metalQ,
                     List<String[]> outBoxQ, List<String[]> outCustQ, int[] progressBars);

    void appendLogs(List<String> logs);
    // Nové metódy pre nastavenia
    int getReplicationsCount();
    int getInputBeltSize();
    int getOutputBeltSize();

    // Dynamická aktualizácia grafiky pri zmene veľkosti pásov
    void updateProgressBarLimits(int inputBeltMax, int outputBeltMax);
    double getSimStep();
}