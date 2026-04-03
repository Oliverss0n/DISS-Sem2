package GUI;

import Core.AirportSimulationCore;
import Core.EventCore;
import Core.ISimDelegate;
import Event.Box;
import Event.Customer;
import Event.EventSleep;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

public class SimPresenter implements ISimDelegate {

    private ISimView view;
    private AirportSimulationCore core;
    private long lastRefreshMillis = 0;

    public SimPresenter(ISimView view) {
        this.view = view;
        this.view.setPresenter(this);
    }

    public void startSimulation() {
        core = new AirportSimulationCore(86400); // 24 hodin
        core.registerDelegate(this);

        boolean visual = view.isVisualMode();
        if (visual) {
            long ms = calculateSleepTime(view.getSpeedSliderValue());
            EventSleep.setGlobalSleepTime(ms);
            core.setSleepEvent(new EventSleep(0, core, 0.5));
        } else {
            core.setSleepEvent(null);
        }

        view.setControlsRunning(true);

        new Thread(() -> {
            core.runSimulation(visual ? 1 : 1000); // 1000 replikácií pre Turbo
            SwingUtilities.invokeLater(() -> {
                refresh(core); // Posledný update po skončení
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

    public void speedChanged(int value) {
        EventSleep.setGlobalSleepTime(calculateSleepTime(value));
    }

    private long calculateSleepTime(int sliderValue) {
        if (sliderValue <= 0) return 1000;
        if (sliderValue >= 100) return 0;
        double percent = sliderValue / 100.0;
        return (long) (1000 * Math.pow(1.0 - percent, 2));
    }

    @Override
    public void refresh(EventCore eventCore) {
        AirportSimulationCore sim = (AirportSimulationCore) eventCore;
        long currentMillis = System.currentTimeMillis();
        boolean visual = view.isVisualMode();

        // Throttle pre Turbo mód
        if (visual || currentMillis - lastRefreshMillis > 100) {
            lastRefreshMillis = currentMillis;

            // 1. ZÍSKANIE DÁT V BEZPEČÍ SIMULAČNÉHO VLÁKNA
            double time = sim.getCurrentTime();
            int reps = sim.getCompletedReplications();
            double wait = sim.getAvgWaitTime();
            double len = sim.getAvgQueueLen();

            List<String[]> init1 = null, xray1 = null, metal1 = null, outB1 = null, outC1 = null;
            List<String[]> init2 = null, xray2 = null, metal2 = null, outB2 = null, outC2 = null;
            int[] pb1 = null, pb2 = null;
            List<String> logs = null;

            // Fotky zoznamov robíme len ak je zapnutý vizuál, aby sme šetrili procesor
            if (visual) {
                // Tieto mapovacie metódy premenia objekty na čisté texty
                init1 = mapCustomers(sim.getQueue1());
                xray1 = mapBoxes(sim.getXrayQueue1());
                metal1 = mapCustomers(sim.getMetalicQueue1());
                outB1 = mapBoxes(sim.getOutputBoxQueue1());
                outC1 = mapCustomers(sim.getOutputCustomersQueue1());
                pb1 = new int[]{sim.getQueue1Size(), sim.getXrayQueue1Size(), sim.getMetalicQueue1Size(), sim.getOutputQueue1Size(), sim.getOutputCustomerQueue1()};

                init2 = mapCustomers(sim.getQueue2());
                xray2 = mapBoxes(sim.getXrayQueue2());
                metal2 = mapCustomers(sim.getMetalicQueue2());
                outB2 = mapBoxes(sim.getOutputBoxQueue2());
                outC2 = mapCustomers(sim.getOutputCustomersQueue2());
                pb2 = new int[]{sim.getQueue2Size(), sim.getXrayQueue2Size(), sim.getMetalicQueue2Size(), sim.getOutputQueue2Size(), sim.getOutputCustomerQueue2()};

                logs = sim.drainLogs();
            }

            // 2. ODOVZDANIE "MŔTVYCH" DÁT DO GUI (Už nehrozí ConcurrentModificationException)
            final List<String[]> fInit1 = init1, fXray1 = xray1, fMetal1 = metal1, fOutB1 = outB1, fOutC1 = outC1;
            final List<String[]> fInit2 = init2, fXray2 = xray2, fMetal2 = metal2, fOutB2 = outB2, fOutC2 = outC2;
            final int[] fPb1 = pb1, fPb2 = pb2;
            final List<String> fLogs = logs;

            SwingUtilities.invokeLater(() -> {
                view.updateGlobalStats(time, reps, wait, len);
                if (visual) {
                    view.updateLine1(fInit1, fXray1, fMetal1, fOutB1, fOutC1, fPb1);
                    view.updateLine2(fInit2, fXray2, fMetal2, fOutB2, fOutC2, fPb2);
                    view.appendLogs(fLogs);
                }
            });
        }
    }

    // --- POMOCNÉ MAPOVACIE METÓDY (DTO pattern) ---
    private List<String[]> mapCustomers(LinkedList<Customer> list) {
        List<String[]> res = new ArrayList<>();
        if (list == null) return res;
        for (Customer c : list) {
            String boxesStatus;
            if (!c.getBoxes().isEmpty()) {
                boxesStatus = c.getBoxes().stream().map(b -> String.valueOf(b.getId())).collect(Collectors.joining(", ", "[", "]"));
            } else {
                boxesStatus = "V röntgene: " + (c.getTotalBoxesAtStart() - c.getFinishedBoxesCount());
            }
            res.add(new String[]{"#" + c.getId(), boxesStatus, c.getRemainingBoxes() + " ks"});
        }
        return res;
    }

    private List<String[]> mapBoxes(LinkedList<Box> list) {
        List<String[]> res = new ArrayList<>();
        if (list == null) return res;
        for (Box b : list) {
            res.add(new String[]{"Box " + b.getId(), "Zákazník #" + b.getOwner().getId()});
        }
        return res;
    }
}