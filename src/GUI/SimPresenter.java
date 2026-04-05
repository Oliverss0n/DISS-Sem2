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

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;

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
        double stepB = view.getSimStep();
        core.setSimStep(stepB);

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

    private long calculateSleepTime(int sliderIndex) {
        // Multiplikátory rýchlosti
        double[] mults = {0.1, 0.25, 0.5, 1.0, 2.0, 5.0, 10.0, 25.0, 50.0, 100.0, 0.0};

        // 1. Získame krok B z GUI hneď na začiatku
        double simStepB = view.getSimStep();

        // 2. Ak je index mimo rozsah, vrátime "normálnu" rýchlosť (1.0x) pre daný krok B
        if (sliderIndex < 0 || sliderIndex >= mults.length) {
            return (long) (simStepB * 1000.0);
        }

        double m = mults[sliderIndex];

        // 3. MAX rýchlosť - žiadne čakanie
        if (m == 0.0) return 0;

        // 4. Výpočet pauzy (A) v milisekundách na základe B a m
        return (long) ((simStepB / m) * 1000.0);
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

        double curWait = sim.getCurrentAvgSystemTime();
        double curInitQ = sim.getCurrentInitQueueLen();
        double curOutQ = sim.getCurrentOutputQueueLen();
        int curServed = sim.getServedCustomersCount();

        double globWait = sim.getAvgSystemTime();
        double ciLow = sim.getSystemTimeCILower();
        double ciHigh = sim.getSystemTimeCIUpper();
        double globInitQ = sim.getGlobalAvgInitQueueLen();
        int completedReps = sim.getCompletedReplications();

        double time = sim.getCurrentTime();
        int reps = sim.getCompletedReplications();
        double wait = sim.getAvgSystemTime();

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

            List<Core.SimLog> rawLogs = sim.drainLogs(); // Stiahneme surové dáta z jadra
            logs = new ArrayList<>();
            for (Core.SimLog logEntry : rawLogs) {
                logs.add(formatLog(logEntry)); // Preložíme každý objekt na textovú vetu
            }
        }

        final List<String[]> fInit1 = init1, fXray1 = xray1, fMetal1 = metal1, fOutB1 = outB1, fOutC1 = outC1;
        final List<String[]> fInit2 = init2, fXray2 = xray2, fMetal2 = metal2, fOutB2 = outB2, fOutC2 = outC2;
        final int[] fPb1 = pb1, fPb2 = pb2;
        final List<String> fLogs = logs;

        SwingUtilities.invokeLater(() -> {
            // Globálne štatistiky posielame vždy (aj v turbe, aj vo vizuále)
            view.updateGlobalStats(globWait, ciLow, ciHigh, globInitQ, completedReps, time);

            if (visual) {
                // Priebežné štatistiky posielame len vo vizuále
                view.updateCurrentRepStats(curWait, curInitQ, curOutQ, curServed);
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
    private String formatLog(Core.SimLog entry) {
        String timePrefix = String.format("[%8.2f] ", entry.getTime());
        Object[] p = entry.getParams(); // Parametre, ktoré sme poslali (napr. ID zákazníka)

        switch (entry.getType()) {
            case ARRIVAL:
                return timePrefix + "Zákazník #" + p[0] + " prišiel → linka " + p[1];
            case GIVE_BOX_START:
                return timePrefix + "Zákazník #" + p[0] + " položil prepravku na pás";
            case GIVE_BOX_WAIT:
                return timePrefix + "Zákazník #" + p[0] + " - pás plný, čaká s prepravkou";
            case GIVE_BOX_DONE:
                return timePrefix + "Zákazník #" + p[0] + " odovzdal všetko → Metalcheck ihneď";
            case GIVE_BOX_NEXT:
                return timePrefix + "Uvoľnený vstup → nastupuje zákazník #" + p[0];
            case XRAY_START:
                return timePrefix + "Zákazník #" + p[0] + " prepravka → xray začal";
            case XRAY_END:
                return timePrefix + "Zákazník #" + p[0] + " prepravka → xray skončil";
            case XRAY_WAIT_FULL_OUTPUT:
                return timePrefix + "Výstupný pás plný → xray stojí prázdny a čaká na miesto";
            case METAL_CHECK_START:
                return timePrefix + "Zákazník #" + p[0] + " → metalcheck začal";
            case METAL_CHECK_FAIL:
                return timePrefix + "Zákazník #" + p[0] + " → FAIL (pípnutie) → osobná prehliadka";
            case METAL_CHECK_WAIT:
                return timePrefix + "Zákazník #" + p[0] + " odovzdal všetko → čaká na Metalcheck";
            case PERSONAL_CHECK_START:
                return timePrefix + "Zákazník #" + p[0] + " → osobná prehliadka začala";
            case PERSONAL_CHECK_END:
                return timePrefix + "Zákazník #" + p[0] + " → osobná prehliadka skončila";
            case PICKUP_BOX:
                return timePrefix + "Zákazník #" + p[0] + " odobral prepravku z pásu";
            case DEPARTURE:
                return timePrefix + "Zákazník #" + p[0] + " → má všetko a odchádza";
            case OUTPUT_QUEUE_WAIT:
                return timePrefix + "Zákazník #" + p[0] + " → čaká v rade na prístup k výstupnému pásu";
            case BOX_TO_OUTPUT_BELT:
                return timePrefix + "Zákazník #" + p[0] + " prepravka → dorazila na výstupný pás";
            case OUTPUT_BLOCK_WAIT:
                return timePrefix + "Zákazník #" + p[0] + " blokuje výstup a čaká na svoju prepravku";
            default:
                return timePrefix + "Neznáma udalosť: " + entry.getType();
        }
    }

    public void runGraphExperiment() {
        // Načítanie vstupov od používateľa
        int targetCapacity = view.getTargetCapacity();
        int points = view.getGraphPointsCount();
        int replications = view.getGraphReplications();

        // Výpočet hraničných hodnôt (-10% a +10%)
        double minCap = targetCapacity * 0.9;
        double maxCap = targetCapacity * 1.1;

        // Výpočet kroku medzi bodmi
        double step = (points > 1) ? (maxCap - minCap) / (points - 1) : 0;

        // Vyčistenie starého grafu
        view.clearGraph();
        view.setControlsRunning(true);

        // Spustenie vo vedľajšom vlákne, aby nezamrzlo GUI
        new Thread(() -> {
            System.out.println("Začínam vykresľovať graf...");

            for (int i = 0; i < points; i++) {
                int currentCapacity = (int) Math.round(minCap + (i * step));

                // Inicializácia čistého jadra pre túto kapacitu
                AirportSimulationCore graphCore = new AirportSimulationCore(86400); // 1 deň = 86400 sekúnd
                graphCore.setVisualMode(false); // Turbo režim
                graphCore.setMaxInputBeltSize(view.getInputBeltSize());
                graphCore.setMaxOutputBeltSize(view.getOutputBeltSize());
                graphCore.setDailyCapacity(currentCapacity);

                // Spustenie replikácií
                graphCore.runSimulation(replications);

                // Získanie výsledkov
                double avgTime = graphCore.getAvgSystemTime();
                double avgOutQ = graphCore.getGlobalAvgOutputQueueLen();
                double avgInitQ = graphCore.getGlobalAvgInitQueueLen();

                // Vykreslenie bodu do grafu (cez SwingUtilities kvôli bezpečnosti vlakien)
                SwingUtilities.invokeLater(() -> {
                    view.addGraphPoint(currentCapacity, avgTime, avgOutQ, avgInitQ);
                });

                System.out.println("Bod " + (i+1) + "/" + points + " vypočítaný (Kapacita: " + currentCapacity + ")");
            }

            System.out.println("Graf kompletne vykreslený.");
            SwingUtilities.invokeLater(() -> view.setControlsRunning(false));

        }).start();
    }

    public void runExperiments() {
        // Zakážeme ovládanie počas exportu
        view.setControlsRunning(true);

        new Thread(() -> {
            // Počiatočné nastavenia experimentu
            int startCapacity = 4000;
            int endCapacity = 8000;
            int step = 200;
            int replicationsPerStep = 500; // Koľkokrát overíme každú kapacitu

            String filename = "citlivostna_analyza.csv";

            try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
                // Hlavička CSV (používame bodkočiarku, aby to európsky Excel hneď rozdelil do stĺpcov)
                writer.println("Kapacita (osob/den);Cas v systeme (min);Rad na batozinu (osoby);Rad na prehliadku (osoby)");

                System.out.println("Začínam citlivostnú analýzu...");

                for (int cap = startCapacity; cap <= endCapacity; cap += step) {
                    // Vytvoríme čisté jadro pre danú kapacitu
                    AirportSimulationCore expCore = new AirportSimulationCore(86400);
                    expCore.setVisualMode(false); // Turbo režim
                    expCore.setMaxInputBeltSize(view.getInputBeltSize());
                    expCore.setMaxOutputBeltSize(view.getOutputBeltSize());

                    // Nastavíme, akú kapacitu ideme testovať
                    expCore.setDailyCapacity(cap);

                    // Spustíme simuláciu (napr. 500 replikácií)
                    expCore.runSimulation(replicationsPerStep);

                    // Získame globálne výsledky
                    double avgTime = expCore.getAvgSystemTime();
                    double avgOutQueue = expCore.getGlobalAvgOutputQueueLen();
                    double avgInitQueue = expCore.getGlobalAvgInitQueueLen();

                    // Dáme to do formátu s čiarkami (pre európsky Excel sú desatinné miesta s čiarkou lepšie)
                    String line = String.format("%d;%.2f;%.2f;%.2f", cap, avgTime, avgOutQueue, avgInitQueue)
                            .replace('.', ',');

                    // Zápis do súboru
                    writer.println(line);
                    System.out.println("Otestovaná kapacita: " + cap + " -> Hotovo.");
                }

                System.out.println("Export úspešný: " + filename);
                SwingUtilities.invokeLater(() -> {
                    javax.swing.JOptionPane.showMessageDialog(null,
                            "Export do CSV bol úspešne dokončený!\nSúbor: " + filename);
                });

            } catch (IOException e) {
                e.printStackTrace();
                SwingUtilities.invokeLater(() -> {
                    javax.swing.JOptionPane.showMessageDialog(null,
                            "Chyba pri zápise CSV: " + e.getMessage());
                });
            } finally {
                // Po dokončení odomkneme GUI
                SwingUtilities.invokeLater(() -> view.setControlsRunning(false));
            }
        }).start();
    }
}