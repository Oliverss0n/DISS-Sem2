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

    public SimPresenter(ISimView view) {
        this.view = view;
        this.view.setPresenter(this);
    }

    public void startSimulation() {
        core = new AirportSimulationCore(86400);
        core.registerDelegate(this);

        // 1. Načítanie nastavení z GUI
        int reps = view.getReplicationsCount();
        int inBeltSize = view.getInputBeltSize();
        int outBeltSize = view.getOutputBeltSize();

        // 2. Aplikovanie nastavení do Jadra a do GUI
        core.setMaxInputBeltSize(inBeltSize);
        core.setMaxOutputBeltSize(outBeltSize);
        view.updateProgressBarLimits(inBeltSize, outBeltSize);

        // 3. Spustenie
        boolean visual = view.isVisualMode();
        core.setVisualMode(visual);

        EventSleep.setGlobalSleepTime(calculateSleepTime(view.getSpeedSliderValue()));

        view.setControlsRunning(true);

        new Thread(() -> {
            // Vizuálny mód pustíme vždy na zadaný počet replikácií (pri kliknutí na Vizuál sa prepne na 1)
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

    private long calculateSleepTime(int sliderValue) {
        return (long) (1000 - (sliderValue * 10));
    }

    @Override
    public void refresh(EventCore eventCore) {
        AirportSimulationCore sim = (AirportSimulationCore) eventCore;
        if (!sim.isVisualMode()) {
            return;
        }
        // Počas behu Vizuálneho módu ide o live update (isFinal = false)
        forceRefresh(sim, false);
    }

    private void forceRefresh(AirportSimulationCore sim, boolean isFinal) {
        double time = sim.getCurrentTime();
        int reps = sim.getCompletedReplications();
        double wait = sim.getAvgWaitTime();

        int served;
        double initLen;
        double outLen;

        // KĽÚČOVÁ ZMENA: Ak sme na konci (isFinal), natvrdo ťaháme globálne priemery!
        if (isFinal) {
            served = (int) sim.getGlobalServedCustomers();
            initLen = sim.getGlobalAvgInitQueueLen();
            outLen = sim.getGlobalAvgOutputQueueLen();
        } else {
            served = sim.getServedCustomersCount();
            initLen = sim.getCurrentInitQueueLen();
            outLen = sim.getCurrentOutputQueueLen();
        }

        // Tabuľky chceme updatnúť buď vo vizuále, alebo jednorázovo na samom konci Turbo módu
        boolean visual = sim.isVisualMode() || isFinal;

        List<String[]> init1 = null, xray1 = null, metal1 = null, outB1 = null, outC1 = null;
        List<String[]> init2 = null, xray2 = null, metal2 = null, outB2 = null, outC2 = null;
        int[] pb1 = null, pb2 = null;
        List<String> logs = null;

        if (visual) {
            // Používame tvoje štandardné, pôvodné gettery!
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

            logs = sim.drainLogs(); // Normálne zavolanie bez synchronized
        }

        final List<String[]> fInit1 = init1, fXray1 = xray1, fMetal1 = metal1, fOutB1 = outB1, fOutC1 = outC1;
        final List<String[]> fInit2 = init2, fXray2 = xray2, fMetal2 = metal2, fOutB2 = outB2, fOutC2 = outC2;
        final int[] fPb1 = pb1, fPb2 = pb2;
        final List<String> fLogs = logs;

        SwingUtilities.invokeLater(() -> {
            view.updateGlobalStats(time, reps, wait, served, initLen, outLen);
            if (visual) {
                view.updateLine1(fInit1, fXray1, fMetal1, fOutB1, fOutC1, fPb1);
                view.updateLine2(fInit2, fXray2, fMetal2, fOutB2, fOutC2, fPb2);
                if (fLogs != null && !fLogs.isEmpty()) view.appendLogs(fLogs);
            }
        });
    }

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