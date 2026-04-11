package GUI;

import Core.AirportSimulationCore;
import Core.EventCore;
import Core.ISimDelegate;
import Core.SimLog;
import Event.Box;
import Event.Customer;
import Event.EventSleep;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;


public class SimPresenter implements ISimDelegate {

    //TRIEDA BOLA IMPLEMENTOVANA PRIMARNE S POMOCOU AI

    private ISimView view;
    private AirportSimulationCore core;

    private double warmup = 360000;

    public SimPresenter(ISimView view) {
        this.view = view;
        this.view.setPresenter(this);
    }

    public void startSimulation() {
        core = new AirportSimulationCore(86400,warmup);
        core.registerDelegate(this);
        double stepB = view.getSimStep();
        core.setSimStep(stepB);

        int dailyCapacity = view.getDailyCapacity();
        core.setDailyCapacity(dailyCapacity);

        int reps = view.getReplicationsCount();
        int inBeltSize = view.getInputBeltSize();
        int outBeltSize = view.getOutputBeltSize();

        core.setMaxInputBeltSize(inBeltSize);
        core.setMaxOutputBeltSize(outBeltSize);
        view.updateProgressBarLimits(inBeltSize, outBeltSize);

        boolean visual = view.isVisualMode();
        core.setVisualMode(visual);

        EventSleep.setGlobalSleepTime(calculateSleepTime(view.getSpeedSliderValue()));

        view.setControlsRunning(true);

        new Thread(() -> {
            core.runSimulation(reps);
            SwingUtilities.invokeLater(() -> {
                forceRefresh(core, true);
                view.setControlsRunning(false);
            });
        }).start();
    }

    public void stopSimulation() {
        if (core != null) core.stop();
    }

    public void pauseSimulation() {
        if (core != null) {
            core.setPaused(!core.isPaused());
            view.updatePauseButton(core.isPaused());
        }
    }

    public void toggleVisualMode(boolean isVisual) {
        if (core != null) {
            core.setVisualMode(isVisual);
        }
    }

    public void speedChanged(int value) {
        EventSleep.setGlobalSleepTime(calculateSleepTime(value));
    }

    private long calculateSleepTime(int sliderIndex) {
        double[] mults = {0.1, 0.25, 0.5, 1.0, 2.0, 5.0, 10.0, 25.0, 50.0, 100.0, 200.0};
        double simStepB = view.getSimStep();

        if (sliderIndex < 0 || sliderIndex >= mults.length) {
            return (long) (simStepB * 1000.0);
        }

        double m = mults[sliderIndex];
        if (m == 0.0) {
            return 0;
        }

        return (long) ((simStepB / m) * 1000.0);
    }


    @Override
    public void refresh(EventCore eventCore) {
        AirportSimulationCore sim = (AirportSimulationCore) eventCore;
        if (!sim.isVisualMode()) {
            return;
        }
        forceRefresh(sim, false);
    }

    private void forceRefresh(AirportSimulationCore sim, boolean isFinal) {
        double curWait = sim.getCurrentAvgSystemTime();
        double curInitQ = sim.getCurrentInitQueueLen();
        double curOutQ = sim.getCurrentOutputQueueLen();

        double globWait = sim.getAvgSystemTime();
        double ciLow = sim.getSystemTimeCILower();
        double ciHigh = sim.getSystemTimeCIUpper();
        double initQCiLow = sim.getInitQueueCILower();
        double initQCiHigh = sim.getInitQueueCIUpper();
        double outQCiLow = sim.getOutputQueueCILower();
        double outQCiHigh = sim.getOutputQueueCIUpper();
        double globInitQ = sim.getGlobalAvgInitQueueLen();
        double globOutQ = sim.getGlobalAvgOutputQueueLen();
        int completedReps = sim.getCompletedReplications();
        double globServed = sim.getGlobalServedCustomers();
        double servedCiLow = sim.getGlobalServedCILower();
        double servedCiHigh = sim.getGlobalServedCIUpper();

        double time = sim.getCurrentTime();

        boolean visual = sim.isVisualMode() || isFinal;

        List<String[]> init1 = null, xray1 = null, metal1 = null, outB1 = null, outC1 = null;
        List<String[]> init2 = null, xray2 = null, metal2 = null, outB2 = null, outC2 = null;
        int[] pb1 = null, pb2 = null;
        List<String> logs = null;
        boolean mFree1 = false, pFree1 = false;
        boolean mFree2 = false, pFree2 = false;

        if (visual) {
            // Linka 1
            init1 = mapCustomers(sim.getQueue1());
            xray1 = mapBoxes(sim.getXrayQueue1());
            metal1 = mapCustomers(sim.getMetalicQueue1());
            outB1 = mapBoxes(sim.getOutputBoxQueue1());
            outC1 = mapCustomers(sim.getOutputCustomersQueue1());
            pb1 = new int[]{sim.getQueue1Size(), sim.getXrayQueue1Size(), sim.getMetalicQueue1Size(), sim.getOutputQueue1Size(), sim.getOutputCustomerQueue1()};
            mFree1 = sim.isMetalFree(0);
            pFree1 = sim.isPersonalFree(0);

            // Linka 2
            init2 = mapCustomers(sim.getQueue2());
            xray2 = mapBoxes(sim.getXrayQueue2());
            metal2 = mapCustomers(sim.getMetalicQueue2());
            outB2 = mapBoxes(sim.getOutputBoxQueue2());
            outC2 = mapCustomers(sim.getOutputCustomersQueue2());
            pb2 = new int[]{sim.getQueue2Size(), sim.getXrayQueue2Size(), sim.getMetalicQueue2Size(), sim.getOutputQueue2Size(), sim.getOutputCustomerQueue2()};
            mFree2 = sim.isMetalFree(1);
            pFree2 = sim.isPersonalFree(1);

            List<SimLog> rawLogs = sim.drainLogs();
            logs = new ArrayList<>();
            for (SimLog logEntry : rawLogs) {
                logs.add(formatLog(logEntry));
            }
        }

        final List<String[]> fInit1 = init1, fXray1 = xray1, fMetal1 = metal1, fOutB1 = outB1, fOutC1 = outC1;
        final List<String[]> fInit2 = init2, fXray2 = xray2, fMetal2 = metal2, fOutB2 = outB2, fOutC2 = outC2;
        final int[] fPb1 = pb1, fPb2 = pb2;
        final List<String> fLogs = logs;
        final boolean fm1 = mFree1, fp1 = pFree1;
        final boolean fm2 = mFree2, fp2 = pFree2;

        SwingUtilities.invokeLater(() -> {
            view.updateGlobalStats(globWait, ciLow, ciHigh,
                    globInitQ, initQCiLow, initQCiHigh,
                    globOutQ, outQCiLow, outQCiHigh,
                    completedReps, time,
                    globServed, servedCiLow, servedCiHigh);

            if (visual) {
                view.updateCurrentRepStats(curWait, curInitQ, curOutQ, sim.getServedCustomersCount());
                view.updateLine1(fInit1, fXray1, fMetal1, fOutB1, fOutC1, fPb1, fm1, fp1);
                view.updateLine2(fInit2, fXray2, fMetal2, fOutB2, fOutC2, fPb2, fm2, fp2);
                if (fLogs != null && !fLogs.isEmpty()) view.appendLogs(fLogs);
            }
        });
    }

    private List<String[]> mapCustomers(List<Customer> list) {
        List<String[]> res = new ArrayList<>();
        if (list == null) return res;
        for (Customer c : list) {
            String boxesStatus;
            if (!c.getBoxes().isEmpty()) {
                boxesStatus = c.getBoxes().stream()
                        .map(b -> String.valueOf(b.getId()))
                        .collect(Collectors.joining(", ", "[", "]"));
            } else {
                boxesStatus = "V röntgene: " + (c.getTotalBoxesAtStart() - c.getFinishedBoxesCount());
            }
            res.add(new String[]{"#" + c.getId(), boxesStatus, c.getRemainingBoxes() + " ks"});
        }
        return res;
    }

    private List<String[]> mapBoxes(List<Box> list) {
        List<String[]> res = new ArrayList<>();
        if (list == null) return res;
        for (Box b : list) {
            res.add(new String[]{"Box " + b.getId(), "Zákazník #" + b.getOwner().getId()});
        }
        return res;
    }

    private String formatLog(Core.SimLog entry) {
        String timePrefix = formatTime(entry.getTime());
        Object[] p = entry.getParams();

        switch (entry.getType()) {
            case ARRIVAL: return timePrefix + "Zákazník #" + p[0] + " prišiel → linka " + p[1];
            case GIVE_BOX_START: return timePrefix + "Zákazník #" + p[0] + " položil prepravku na pás";
            case GIVE_BOX_WAIT: return timePrefix + "Zákazník #" + p[0] + " - pás plný, čaká";
            case GIVE_BOX_DONE: return timePrefix + "Zákazník #" + p[0] + " odovzdal všetko → Metalcheck";
            case GIVE_BOX_NEXT: return timePrefix + "Uvoľnený vstup → nastupuje zákazník #" + p[0];
            case XRAY_START: return timePrefix + "Zákazník #" + p[0] + " prepravka → xray začal";
            case XRAY_END: return timePrefix + "Zákazník #" + p[0] + " prepravka → xray skončil";
            case XRAY_WAIT_FULL_OUTPUT: return timePrefix + "Výstup plný → xray stojí";
            case METAL_CHECK_START: return timePrefix + "Zákazník #" + p[0] + " → metalcheck začal";
            case METAL_CHECK_FAIL: return timePrefix + "Zákazník #" + p[0] + " → FAIL (pípnutie)";
            case METAL_CHECK_WAIT: return timePrefix + "Zákazník #" + p[0] + " čaká na Metalcheck";
            case PERSONAL_CHECK_START: return timePrefix + "Zákazník #" + p[0] + " → osobná prehliadka začala";
            case PERSONAL_CHECK_END: return timePrefix + "Zákazník #" + p[0] + " → osobná prehliadka skončila";
            case PICKUP_BOX: return timePrefix + "Zákazník #" + p[0] + " odobral prepravku";
            case DEPARTURE: return timePrefix + "Zákazník #" + p[0] + " → odchod";
            case OUTPUT_QUEUE_WAIT: return timePrefix + "Zákazník #" + p[0] + " → čaká na prístup k pásu";
            case BOX_TO_OUTPUT_BELT: return timePrefix + "Zákazník #" + p[0] + " prepravka → na výstupe";
            case OUTPUT_BLOCK_WAIT: return timePrefix + "Zákazník #" + p[0] + " blokuje výstup (čaká na box)";
            default: return timePrefix + "Udalosť: " + entry.getType();
        }
    }


    public void runGraphExperiment() {
        int targetCapacity = view.getTargetCapacity();
        int points = view.getGraphPointsCount();
        int replications = view.getGraphReplications();

        double minCap = targetCapacity * 0.9;
        double maxCap = targetCapacity * 1.1;
        double step = (points > 1) ? (maxCap - minCap) / (points - 1) : 0;

        view.clearGraph();
        view.setControlsRunning(true);

        new Thread(() -> {
            for (int i = 0; i < points; i++) {
                int currentCapacity = (int) Math.round(minCap + (i * step));
                AirportSimulationCore graphCore = new AirportSimulationCore(86400,warmup);
                graphCore.setVisualMode(false);
                graphCore.setMaxInputBeltSize(view.getInputBeltSize());
                graphCore.setMaxOutputBeltSize(view.getOutputBeltSize());
                graphCore.setDailyCapacity(currentCapacity);


                graphCore.runSimulation(replications);

                double avgTime = graphCore.getAvgSystemTime();
                double avgOutQ = graphCore.getGlobalAvgOutputQueueLen();
                double avgInitQ = graphCore.getGlobalAvgInitQueueLen();

                SwingUtilities.invokeLater(() -> view.addGraphPoint(currentCapacity, avgTime, avgOutQ, avgInitQ));
            }
            SwingUtilities.invokeLater(() -> view.setControlsRunning(false));
        }).start();
    }


    public void runExperiments() {
        int startCapacity = view.getExpStart();
        int endCapacity = view.getExpEnd();
        int step = (int) view.getExpStep();
        int replicationsPerStep = view.getExpReps();

        int inBeltSize = view.getInputBeltSize();
        int outBeltSize = view.getOutputBeltSize();

        view.setControlsRunning(true);
        view.clearGraph();

        new Thread(() -> {
            String filename = "analyza_citlivosti4.csv";

            try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
                writer.println("Kapacita;Cas v systeme;Rad pred RTG;Rad na vystupe;Komfort splneny");

                for (int cap = startCapacity; cap <= endCapacity; cap += step) {
                    AirportSimulationCore expCore = new AirportSimulationCore(86400, warmup);
                    expCore.setVisualMode(false);
                    expCore.setMaxInputBeltSize(inBeltSize);
                    expCore.setMaxOutputBeltSize(outBeltSize);
                    expCore.setDailyCapacity(cap);

                    expCore.runSimulation(replicationsPerStep);

                    double avgTime = expCore.getAvgSystemTime();
                    double avgInitQ = expCore.getGlobalAvgInitQueueLen();
                    double avgOutQ = expCore.getGlobalAvgOutputQueueLen();

                    final int currentCap = cap;
                    SwingUtilities.invokeLater(() ->
                            view.addGraphPoint(currentCap, avgTime, avgOutQ, avgInitQ)
                    );

                    boolean cond1 = avgTime <= 10.0;
                    boolean cond2 = (avgOutQ / 2.0) <= 10.0;
                    boolean cond3 = avgInitQ <= 20.0;
                    String komfortSplneny = (cond1 && cond2 && cond3) ? "PRAVDA" : "NEPRAVDA";

                    // Zápis do CSV
                    writer.println(String.format("%d;%.4f;%.4f;%.4f;%s",
                                    currentCap, avgTime, avgInitQ, avgOutQ, komfortSplneny)
                            .replace('.', ','));
                }

                SwingUtilities.invokeLater(() ->
                        javax.swing.JOptionPane.showMessageDialog(null, "Analýza (od " + startCapacity + " do " + endCapacity + ") bola úspešne uložená do CSV!"));

            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                SwingUtilities.invokeLater(() -> view.setControlsRunning(false));
            }
        }).start();
    }

    //graf zahrievania pre eyeballing
    public void runEyeballingObservation() {
        view.setControlsRunning(true);
        view.clearEyeballingChart();
        int step = view.getEyeballingStep();
        int numReps = view.getEyeballingReps();
        int dailyCapacity = view.getEyeballingCapacity();

        new Thread(() -> {
            double monthInSeconds = 2_678_400;
            int numSteps = (int)(monthInSeconds / step) + 1;
            double[] sumQueue = new double[numSteps];


            for (int r = 0; r < numReps; r++) {
                AirportSimulationCore eyeballingCore = new Core.AirportSimulationCore(monthInSeconds, warmup) {
                    @Override
                    protected void beforeReplication() {
                        super.beforeReplication();
                        this.planEvent(new DataCollector(step, this, step, sumQueue));
                    }
                };

                eyeballingCore.setMaxInputBeltSize(view.getInputBeltSize());
                eyeballingCore.setMaxOutputBeltSize(view.getOutputBeltSize());
                eyeballingCore.setDailyCapacity(dailyCapacity);
                eyeballingCore.setVisualMode(false);
                eyeballingCore.setWarmUpTime(0);

                eyeballingCore.runSimulation(1);
            }

            int windowSize = 50;
            for (int i = 0; i < numSteps; i++) {

                sumQueue[i] = sumQueue[i] / numReps;

                // klzavy priemer
                double smoothedValue;
                if (i >= windowSize - 1) {
                    double windowSum = 0;
                    for (int j = 0; j < windowSize; j++) {
                        windowSum += sumQueue[i - j];
                    }
                    smoothedValue = windowSum / windowSize;
                } else {
                    double tempSum = 0;
                    for (int j = 0; j <= i; j++) {
                        tempSum += sumQueue[j];
                    }
                    smoothedValue = tempSum / (i + 1);
                }

                final double finalTime = (i * step) / 3600.0;
                final double finalAvg = smoothedValue;

                javax.swing.SwingUtilities.invokeLater(() -> view.addEyeballingPoint(finalTime, finalAvg));
            }

            SwingUtilities.invokeLater(() -> {
                view.setControlsRunning(false);
                javax.swing.JOptionPane.showMessageDialog(null, "Vyhladený eyeballing úspešne dobehol!");
            });

        }).start();
    }

    private String formatTime(double totalSeconds) {
        long s = (long) totalSeconds;
        long hours = s / 3600;
        long minutes = (s % 3600) / 60;
        long seconds = s % 60;
        return String.format("[%02d:%02d:%02d] ", hours, minutes, seconds);
    }


    //pomocnu triedu pomohla implementovat AI pre vykreslenie grafu zahrievania
    private class DataCollector extends Event.Event {
        private double step;
        private double[] sums;

        public DataCollector(double time, Core.EventCore eventCore, double step, double[] sums) {
            super(time, eventCore);
            this.step = step;
            this.sums = sums;
        }

        @Override
        public void execute() {
            AirportSimulationCore sim = (Core.AirportSimulationCore) eventCore;

            int index = (int) (sim.getCurrentTime() / step);

            if (index < sums.length) {
                int ludiVSysteme = sim.getQueue1Size() + sim.getQueue2Size() +
                        sim.getMetalicQueue1Size() + sim.getMetalicQueue2Size() +
                        sim.getOutputCustomerQueue1() + sim.getOutputCustomerQueue2();

                sums[index] += ludiVSysteme;
            }

            if (sim.getCurrentTime() + step <= sim.getMaxTime()) {
                sim.planEvent(new DataCollector(sim.getCurrentTime() + step, sim, step, sums));
            }
        }
    }



}