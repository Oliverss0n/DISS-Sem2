package GUI;

import java.util.List;

public interface ISimView {
    void setPresenter(SimPresenter presenter);
    boolean isVisualMode();
    int getSpeedSliderValue();

    void setControlsRunning(boolean isRunning);
    void updatePauseButton(boolean isPaused);


    void updateLine1(List<String[]> initQ, List<String[]> xrayQ, List<String[]> metalQ,
                     List<String[]> outBoxQ, List<String[]> outCustQ, int[] progressBars,
                     boolean metalFree, boolean personalFree);

    void updateLine2(List<String[]> initQ, List<String[]> xrayQ, List<String[]> metalQ,
                     List<String[]> outBoxQ, List<String[]> outCustQ, int[] progressBars,
                     boolean metalFree, boolean personalFree);

    void appendLogs(List<String> logs);
    int getReplicationsCount();
    int getInputBeltSize();
    int getOutputBeltSize();
    void updateProgressBarLimits(int inputBeltMax, int outputBeltMax);
    double getSimStep();
    void updateCurrentRepStats(double sysTime, double initQ, double outQ, int served);
    // Zmeň definíciu metódy na toto:
    void updateGlobalStats(double avgSysTime, double sysCiLow, double sysCiHigh,
                           double avgInitQ, double initQCiLow, double initQCiHigh,
                           double avgOutQ, double outQCiLow, double outQCiHigh,
                           int reps, double currentTime,
                           double avgServed, double servedCiLow, double servedCiHigh);

    int getTargetCapacity();
    int getGraphPointsCount();
    int getGraphReplications();
    void clearGraph();
    void addGraphPoint(double capacity, double time, double outQ, double initQ);

    void clearEyeballingChart();
    void addEyeballingPoint(double time, double value);

    int getEyeballingStep();
    int getEyeballingReps();
    int getEyeballingCapacity();

    int getDailyCapacity();

    int getExpStart();
    int getExpEnd();
    double getExpStep();
    int getExpReps();



}