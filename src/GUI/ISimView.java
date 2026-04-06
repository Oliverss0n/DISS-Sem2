package GUI;

import java.util.List;

public interface ISimView {
    void setPresenter(SimPresenter presenter);
    boolean isVisualMode();
    int getSpeedSliderValue();

    void setControlsRunning(boolean isRunning);
    void updatePauseButton(boolean isPaused);

    void updateGlobalStats(double time, int reps, double avgWait, int served, double initLen, double outLen);

    void updateLine1(List<String[]> initQ, List<String[]> xrayQ, List<String[]> metalQ,
                     List<String[]> outBoxQ, List<String[]> outCustQ, int[] progressBars);

    void updateLine2(List<String[]> initQ, List<String[]> xrayQ, List<String[]> metalQ,
                     List<String[]> outBoxQ, List<String[]> outCustQ, int[] progressBars);

    void appendLogs(List<String> logs);
    int getReplicationsCount();
    int getInputBeltSize();
    int getOutputBeltSize();
    void updateProgressBarLimits(int inputBeltMax, int outputBeltMax);
    double getSimStep();
    void updateCurrentRepStats(double sysTime, double initQ, double outQ, int served);
    // Zmeň definíciu metódy na toto:
    void updateGlobalStats(double avgSysTime, double ciLow, double ciHigh, double avgInitQ, double avgOutQ, int reps, double currentTime);

    int getTargetCapacity();
    int getGraphPointsCount();
    int getGraphReplications();
    void clearGraph();
    void addGraphPoint(double capacity, double time, double outQ, double initQ);

    double getWarmUpTime();
    void clearEyeballingChart();
    void addEyeballingPoint(double time, double value);
}