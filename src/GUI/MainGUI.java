package GUI;

import Core.AirportSimulationCore;
import Core.EventCore;
import Core.ISimDelegate;
// Premenujeme import, aby sme sa vyhli konfliktu s javax.swing.Box
import Event.Box;
import Event.Customer;
import Event.EventSleep;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedList;
import java.util.stream.Collectors;

public class MainGUI extends JFrame implements ISimDelegate {

    private AirportSimulationCore core;
    private EventSleep sleepEvent;

    // --- Ovládanie ---
    private JSlider speedSlider;
    private JButton btnPause, btnStart, btnStop;
    private JCheckBox cbVisualMode;
    private JLabel lblSimTime, lblReplications;

    // --- Štatistiky ---
    private JLabel lblAvgWait, lblAvgQueueLen;

    // --- Tabuľkové modely (Linka 1) ---
    private DefaultTableModel tmInit1, tmXray1, tmMetalic1;
    private JProgressBar pbInit1, pbXray1, pbMetalic1;

    // --- Tabuľkové modely (Linka 2) ---
    private DefaultTableModel tmInit2, tmXray2, tmMetalic2;
    private JProgressBar pbInit2, pbXray2, pbMetalic2;

    private JTextArea taLog;
    private JPanel visualPanel;

    // za private JProgressBar pbInit1, pbXray1, pbMetalic1;
    private DefaultTableModel tmOutputBox1, tmOutputCustomer1;
    private JProgressBar pbOutputBox1, pbOutputCustomer1;

    // za private JProgressBar pbInit2, pbXray2, pbMetalic2;
    private DefaultTableModel tmOutputBox2, tmOutputCustomer2;
    private JProgressBar pbOutputBox2, pbOutputCustomer2;

    public MainGUI() {
        this.core = new AirportSimulationCore(480);//86400
        core.registerDelegate(this);

        setTitle("Airport Security Simulation - Tabular View");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1300, 900);
        setLayout(new BorderLayout(10, 10));

        add(buildControlPanel(), BorderLayout.NORTH);

        // Wrapper pre štatistiky a vizuál
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.add(buildStatsPanel(), BorderLayout.NORTH);

        visualPanel = buildVisualPanel();
        visualPanel.setVisible(false);
        centerWrapper.add(visualPanel, BorderLayout.CENTER);

        add(centerWrapper, BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel buildControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createEtchedBorder());

        btnStart = new JButton("Spustiť");
        btnStop  = new JButton("Zastaviť");
        btnPause = new JButton("Pauza");
        btnStop.setEnabled(false);
        btnPause.setEnabled(false);

        cbVisualMode = new JCheckBox("Vizuálny režim");
        speedSlider  = new JSlider(1, 499, 100);
        speedSlider.setEnabled(false);
        speedSlider.setPreferredSize(new Dimension(150, 25));

        // --- OPRAVA SLIDERA: Pridanie listenera spat ---
        speedSlider.addChangeListener(e -> {
            long ms = calculateSleepTime(speedSlider.getValue());

            // Voláme priamo triedu, nepotrebujeme objekt 'sleepEvent'
            EventSleep.setGlobalSleepTime(ms);
        });

        lblSimTime = new JLabel("Čas: 0.00s");
        lblSimTime.setFont(new Font("Monospaced", Font.BOLD, 14));

        btnStart.addActionListener(e -> onStart());
        btnStop.addActionListener(e -> onStop());
        btnPause.addActionListener(e -> onPause());

        cbVisualMode.addActionListener(e -> {
            boolean visual = cbVisualMode.isSelected();
            speedSlider.setEnabled(visual);
            btnPause.setEnabled(visual && btnStop.isEnabled());
            visualPanel.setVisible(visual);
            pack(); // Upraví veľkosť okna podľa obsahu
        });

        panel.add(btnStart); panel.add(btnStop); panel.add(btnPause);
        panel.add(javax.swing.Box.createHorizontalStrut(15)); // Oprava konfliktu Box
        panel.add(cbVisualMode);
        panel.add(new JLabel(" Rýchlosť:")); panel.add(speedSlider);
        panel.add(javax.swing.Box.createHorizontalStrut(25));
        panel.add(lblSimTime);

        return panel;
    }

    private JPanel buildStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Globálne štatistiky"));

        lblReplications = new JLabel("Replikácie: 0", SwingConstants.CENTER);
        lblAvgWait = new JLabel("Priem. čakanie: -", SwingConstants.CENTER);
        lblAvgQueueLen = new JLabel("Priem. v rade: -", SwingConstants.CENTER);

        panel.add(lblReplications);
        panel.add(lblAvgWait);
        panel.add(lblAvgQueueLen);
        return panel;
    }

    private JPanel buildVisualPanel() {
        JPanel main = new JPanel(new BorderLayout(5, 5));

        JPanel linesContainer = new JPanel(new GridLayout(1, 2, 10, 0));
        linesContainer.add(buildLineUI(1));
        linesContainer.add(buildLineUI(2));

        main.add(linesContainer, BorderLayout.CENTER);
        main.add(buildLogPanel(), BorderLayout.SOUTH);
        return main;
    }

    private JPanel buildLineUI(int id) {
        JPanel linePanel = new JPanel(new BorderLayout());
        linePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "BEZPEČNOSTNÁ LINKA " + id,
                TitledBorder.CENTER, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 14)));

        JPanel tablePanel = new JPanel(new GridLayout(3, 1, 0, 10));

        if (id == 1) {
            tmInit1 = createCustomerModel();
            tmXray1 = createBoxModel();
            tmMetalic1 = createCustomerModel();
            pbInit1 = createPB(20);
            pbXray1 = createPB(4);
            pbMetalic1 = createPB(20);

            tablePanel.add(createTableSection("Vstupná fronta (Zákazníci)", tmInit1, pbInit1));
            tablePanel.add(createTableSection("X-Ray Tunel (Boxy)", tmXray1, pbXray1));
            tablePanel.add(createTableSection("Detektor kovu (Zákazníci)", tmMetalic1, pbMetalic1));
        } else {
            tmInit2 = createCustomerModel();
            tmXray2 = createBoxModel();
            tmMetalic2 = createCustomerModel();
            pbInit2 = createPB(20);
            pbXray2 = createPB(4);
            pbMetalic2 = createPB(20);

            tablePanel.add(createTableSection("Vstupná fronta (Zákazníci)", tmInit2, pbInit2));
            tablePanel.add(createTableSection("X-Ray Tunel (Boxy)", tmXray2, pbXray2));
            tablePanel.add(createTableSection("Detektor kovu (Zákazníci)", tmMetalic2, pbMetalic2));
        }

        linePanel.add(tablePanel, BorderLayout.CENTER);
        return linePanel;
    }

    private DefaultTableModel createCustomerModel() {
        // Pridali sme stĺpec "Zoznam Boxov"
        return new DefaultTableModel(new String[]{"ID Zák.", "Boxy (ID)", "Zostáva ks"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private DefaultTableModel createBoxModel() {
        return new DefaultTableModel(new String[]{"ID Boxu", "Vlastník (ID)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JProgressBar createPB(int max) {
        JProgressBar pb = new JProgressBar(0, max);
        pb.setStringPainted(true);
        pb.setFont(new Font("SansSerif", Font.BOLD, 10));
        return pb;
    }

    private JPanel createTableSection(String title, DefaultTableModel model, JProgressBar pb) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(20);
        p.add(pb, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("Log udalostí"));
        panel.setPreferredSize(new Dimension(0, 150));

        taLog = new JTextArea();
        taLog.setEditable(false);

        taLog.setFont(new Font("Monospaced", Font.PLAIN, 11));

        panel.add(new JScrollPane(taLog), BorderLayout.CENTER);

        // --- NÁVRAT TLAČIDLA VYMAZAŤ ---
        JButton btnClear = new JButton("Vymazať");
        btnClear.addActionListener(e -> taLog.setText(""));

        // Ak chceš, aby tlačidlo nebolo roztiahnuté na celú výšku,
        // môžeme ho dať do malého panelu:
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.add(btnClear);

        panel.add(rightPanel, BorderLayout.EAST);
        return panel;
    }

    // ===================== LOGIKA REFRESHU =====================

    @Override
    public void refresh(EventCore core) {
        AirportSimulationCore sim = (AirportSimulationCore) core;
        SwingUtilities.invokeLater(() -> {
            lblSimTime.setText(String.format("Čas: %.2f s", sim.getCurrentTime()));
            lblReplications.setText("Replikácie: " + sim.getCompletedReplications());
            lblAvgWait.setText(String.format("Priem. čakanie: %.2f min", sim.getAvgWaitTime()));
            lblAvgQueueLen.setText(String.format("Priem. v rade: %.4f", sim.getAvgQueueLen()));

            if (cbVisualMode.isSelected()) {
                updateAll(sim);
            }
        });
    }

    private void updateAll(AirportSimulationCore sim) {
        // Linka 1
        updatePB(pbInit1, sim.getQueue1Size());
        updatePB(pbXray1, sim.getXrayQueue1Size());
        updatePB(pbMetalic1, sim.getMetalicQueue1Size());
        fillCustomerTable(tmInit1, sim.getQueue1());
        fillBoxTable(tmXray1, sim.getXrayQueue1());
        fillCustomerTable(tmMetalic1, sim.getMetalicQueue1());

        // Linka 2
        updatePB(pbInit2, sim.getQueue2Size());
        updatePB(pbXray2, sim.getXrayQueue2Size());
        updatePB(pbMetalic2, sim.getMetalicQueue2Size());
        fillCustomerTable(tmInit2, sim.getQueue2());
        fillBoxTable(tmXray2, sim.getXrayQueue2());
        fillCustomerTable(tmMetalic2, sim.getMetalicQueue2());

        for (String log : sim.drainLogs()) taLog.append(log + "\n");
        taLog.setCaretPosition(taLog.getDocument().getLength());
    }

    private void fillCustomerTable(DefaultTableModel tm, LinkedList<Customer> list) {
        tm.setRowCount(0);
        for (Customer c : list) {
            String boxesStatus;

            if (!c.getBoxes().isEmpty()) {
                // Ak ešte má prepravky u seba (v úvodnej fronte)
                boxesStatus = c.getBoxes().stream()
                        .map(b -> String.valueOf(b.getId()))
                        .collect(Collectors.joining(", ", "[", "]"));
            } else {
                // Ak už prepravky odovzdal (v rade na detektor)
                boxesStatus = "V röntgene: " + (c.getTotalBoxesAtStart() - c.getFinishedBoxesCount());
            }

            tm.addRow(new Object[]{
                    "#" + c.getId(),
                    boxesStatus,
                    c.getRemainingBoxes() + " ks"
            });
        }
    }

    private void fillBoxTable(DefaultTableModel tm, LinkedList<Box> list) {
        tm.setRowCount(0);
        for (Box b : list) {
            tm.addRow(new Object[]{ "Box " + b.getId(), "Zákazník #" + b.getOwner().getId() });
        }
    }

    private void updatePB(JProgressBar pb, int val) {
        pb.setValue(val);
        pb.setString(val + " / " + pb.getMaximum());
        if (val >= pb.getMaximum()) pb.setForeground(Color.RED);
        else pb.setForeground(new Color(0, 120, 0));
    }

    // --- Zvyšok metód onStart, onStop, onPause ostáva rovnaký ako v tvojom kóde ---
    private void onStart() {
        btnStart.setEnabled(false);
        btnStop.setEnabled(true);
        boolean visual = cbVisualMode.isSelected();
        btnPause.setEnabled(visual);

        if (visual) {
            // 1. Najprv nastavíme statickú (globálnu) rýchlosť podľa slidera
            long currentMs = calculateSleepTime(speedSlider.getValue());
            EventSleep.setGlobalSleepTime(currentMs);

            // 2. Vytvoríme event (všimni si, že už neposielame žiadne pole ani čas)
            sleepEvent = new EventSleep(0, core, 0.5);

            // 3. Odovzdáme ho jadru, aby ho mohlo naplánovať
            core.setSleepEvent(sleepEvent);
        } else {
            core.setSleepEvent(null);
            sleepEvent = null;
        }

        new Thread(() -> {
            core.runSimulation(visual ? 1 : 1000);
            SwingUtilities.invokeLater(() -> {
                refresh(core);
                btnStart.setEnabled(true);
                btnStop.setEnabled(false);
                btnPause.setEnabled(false);
                btnPause.setText("Pauza");
            });
        }).start();
    }

    private void onStop() { core.stop(); }

    private void onPause() {
        boolean paused = core.isPaused();
        core.setPaused(!paused);
        btnPause.setText(paused ? "Pokračovať" : "Pauza");
    }

    private long calculateSleepTime(int sliderValue) {
        if (sliderValue <= 0) return 1000;
        if (sliderValue >= 100) return 0;

        // Používame kvadratickú funkciu pre plynulejší pocit zrýchľovania.
        // (1.0 - percento) umocnené na druhú zabezpečí, že skoky v malých
        // číslach (rýchla simulácia) budú jemnejšie.
        double percent = sliderValue / 100.0;
        return (long) (1000 * Math.pow(1.0 - percent, 2));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainGUI::new);
    }
}