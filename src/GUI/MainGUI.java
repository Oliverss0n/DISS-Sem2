package GUI;

import Core.AirportSimulationCore;
import Core.EventCore;
import Core.ISimDelegate;
import Event.EventSleep;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class MainGUI extends JFrame implements ISimDelegate {

    //CTRL + W

    private AirportSimulationCore core;
    private EventSleep sleepEvent;

    // --- CardLayout ---
    private CardLayout cardLayout;
    private JPanel cardPanel;

    // --- Ovládanie ---
    private JSlider speedSlider;
    private JButton btnPause;
    private JButton btnStart;
    private JButton btnStop;
    private JRadioButton rbFastMode;
    private JRadioButton rbVisualMode;
    private JLabel lblSimTime;
    private JLabel lblReplications;

    // --- Fast panel ---
    private JLabel lblAvgWait;
    private JLabel lblAvgQueueLen;

    // --- Visual panel - Linka 1 ---
    private JProgressBar pbInitQueue1;
    private JProgressBar pbXrayQueue1;
    private JProgressBar pbMetalicQueue1;
    private JLabel lblGiveBox1;
    private JLabel lblMetalic1;
    private JLabel lblBoxCheck1;
    private JTextArea taQueue1Customers;
    private JTextArea taXrayQueue1;
    private JTextArea taMetalicQueue1;

    // --- Visual panel - Linka 2 ---
    private JProgressBar pbInitQueue2;
    private JProgressBar pbXrayQueue2;
    private JProgressBar pbMetalicQueue2;
    private JLabel lblGiveBox2;
    private JLabel lblMetalic2;
    private JLabel lblBoxCheck2;
    private JTextArea taQueue2Customers;
    private JTextArea taXrayQueue2;
    private JTextArea taMetalicQueue2;

    // --- Log ---
    private JTextArea taLog;

    public MainGUI() {
        this.core = new AirportSimulationCore(10000);
        core.registerDelegate(this);

        setTitle("Airport Simulation");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLayout(new BorderLayout(5, 5));

        add(buildControlPanel(), BorderLayout.NORTH);
        add(buildCardPanel(), BorderLayout.CENTER);

        setVisible(true);
    }

    // ===================== CONTROL PANEL =====================
    private JPanel buildControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        rbFastMode = new JRadioButton("Rýchly režim", true);
        rbVisualMode = new JRadioButton("Vizuálny režim");
        ButtonGroup group = new ButtonGroup();
        group.add(rbFastMode);
        group.add(rbVisualMode);

        btnStart = new JButton("Spustiť");
        btnStop = new JButton("Zastaviť");
        btnPause = new JButton("Pauza");
        btnStop.setEnabled(false);
        btnPause.setEnabled(false);

        speedSlider = new JSlider(1, 499, 100);
        speedSlider.setVisible(false);
        speedSlider.setPreferredSize(new Dimension(150, 25));

        lblSimTime = new JLabel("Čas: 0.00");
        lblReplications = new JLabel("Replikácie: 0");

        btnStart.addActionListener(e -> onStart());
        btnStop.addActionListener(e -> onStop());
        btnPause.addActionListener(e -> onPause());

        rbFastMode.addActionListener(e -> {
            cardLayout.show(cardPanel, "fast");
            speedSlider.setVisible(false);
        });
        rbVisualMode.addActionListener(e -> {
            cardLayout.show(cardPanel, "visual");
            speedSlider.setVisible(true);
        });

        speedSlider.addChangeListener(e -> {
            if (sleepEvent != null)
                sleepEvent.setSleepTime(500 - speedSlider.getValue());
        });

        panel.add(rbFastMode);
        panel.add(rbVisualMode);
        panel.add(btnStart);
        panel.add(btnStop);
        panel.add(btnPause);
        panel.add(new JLabel("Rýchlosť:"));
        panel.add(speedSlider);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(lblSimTime);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(lblReplications);

        return panel;
    }

    // ===================== CARD PANEL =====================
    private JPanel buildCardPanel() {
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        cardPanel.add(buildFastPanel(), "fast");
        cardPanel.add(buildVisualPanel(), "visual");

        cardLayout.show(cardPanel, "fast");
        return cardPanel;
    }

    // ===================== FAST PANEL =====================
    private JPanel buildFastPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Dokončené replikácie:"));
        lblReplications = new JLabel("0");
        panel.add(lblReplications);

        panel.add(new JLabel("Priem. čakanie:"));
        lblAvgWait = new JLabel("-");
        panel.add(lblAvgWait);

        panel.add(new JLabel("Priem. počet v rade:"));
        lblAvgQueueLen = new JLabel("-");
        panel.add(lblAvgQueueLen);

        return panel;
    }

    // ===================== VISUAL PANEL =====================
    private JPanel buildVisualPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // linky
        JPanel linkyPanel = new JPanel(new GridLayout(1, 2, 5, 0));
        linkyPanel.add(buildLinkaPanel(1));
        linkyPanel.add(buildLinkaPanel(2));
        panel.add(linkyPanel, BorderLayout.CENTER);

        // log
        panel.add(buildLogPanel(), BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildLinkaPanel(int linkaNum) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new TitledBorder("Linka " + linkaNum));

        // stav staníc
        JPanel statusPanel = new JPanel(new GridLayout(3, 2, 5, 3));
        statusPanel.setBorder(new TitledBorder("Stav staníc"));

        if (linkaNum == 1) {
            lblGiveBox1 = new JLabel("voľný", SwingConstants.CENTER);
            lblBoxCheck1 = new JLabel("voľný", SwingConstants.CENTER);
            lblMetalic1 = new JLabel("voľný", SwingConstants.CENTER);
            statusPanel.add(new JLabel("GiveBox:")); statusPanel.add(lblGiveBox1);
            statusPanel.add(new JLabel("XRay:"));    statusPanel.add(lblBoxCheck1);
            statusPanel.add(new JLabel("Metalic:")); statusPanel.add(lblMetalic1);
        } else {
            lblGiveBox2 = new JLabel("voľný", SwingConstants.CENTER);
            lblBoxCheck2 = new JLabel("voľný", SwingConstants.CENTER);
            lblMetalic2 = new JLabel("voľný", SwingConstants.CENTER);
            statusPanel.add(new JLabel("GiveBox:")); statusPanel.add(lblGiveBox2);
            statusPanel.add(new JLabel("XRay:"));    statusPanel.add(lblBoxCheck2);
            statusPanel.add(new JLabel("Metalic:")); statusPanel.add(lblMetalic2);
        }

        // fronty
        JPanel queuesPanel = new JPanel(new GridLayout(3, 1, 0, 5));

        if (linkaNum == 1) {
            pbInitQueue1    = new JProgressBar(0, 20); pbInitQueue1.setStringPainted(true);
            pbXrayQueue1    = new JProgressBar(0, 4);  pbXrayQueue1.setStringPainted(true);
            pbMetalicQueue1 = new JProgressBar(0, 20); pbMetalicQueue1.setStringPainted(true);
            taQueue1Customers = new JTextArea(3, 10); taQueue1Customers.setEditable(false);
            taXrayQueue1      = new JTextArea(2, 10); taXrayQueue1.setEditable(false);
            taMetalicQueue1   = new JTextArea(3, 10); taMetalicQueue1.setEditable(false);
            queuesPanel.add(buildQueuePanel("Init fronta",         pbInitQueue1,    taQueue1Customers));
            queuesPanel.add(buildQueuePanel("XRay fronta (max 4)", pbXrayQueue1,    taXrayQueue1));
            queuesPanel.add(buildQueuePanel("Metalic fronta",      pbMetalicQueue1, taMetalicQueue1));
        } else {
            pbInitQueue2    = new JProgressBar(0, 20); pbInitQueue2.setStringPainted(true);
            pbXrayQueue2    = new JProgressBar(0, 4);  pbXrayQueue2.setStringPainted(true);
            pbMetalicQueue2 = new JProgressBar(0, 20); pbMetalicQueue2.setStringPainted(true);
            taQueue2Customers = new JTextArea(3, 10); taQueue2Customers.setEditable(false);
            taXrayQueue2      = new JTextArea(2, 10); taXrayQueue2.setEditable(false);
            taMetalicQueue2   = new JTextArea(3, 10); taMetalicQueue2.setEditable(false);
            queuesPanel.add(buildQueuePanel("Init fronta",         pbInitQueue2,    taQueue2Customers));
            queuesPanel.add(buildQueuePanel("XRay fronta (max 4)", pbXrayQueue2,    taXrayQueue2));
            queuesPanel.add(buildQueuePanel("Metalic fronta",      pbMetalicQueue2, taMetalicQueue2));
        }

        panel.add(statusPanel, BorderLayout.NORTH);
        panel.add(queuesPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildQueuePanel(String title, JProgressBar pb, JTextArea ta) {
        JPanel panel = new JPanel(new BorderLayout(3, 3));
        panel.setBorder(new TitledBorder(title));
        ta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        panel.add(pb, BorderLayout.NORTH);
        panel.add(new JScrollPane(ta), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("Log udalostí"));
        panel.setPreferredSize(new Dimension(0, 150));
        taLog = new JTextArea();
        taLog.setEditable(false);
        taLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        panel.add(new JScrollPane(taLog), BorderLayout.CENTER);
        JButton btnClear = new JButton("Vymazať");
        btnClear.addActionListener(e -> taLog.setText(""));
        panel.add(btnClear, BorderLayout.EAST);
        return panel;
    }

    // ===================== OBSERVER =====================
    @Override
    public void refresh(EventCore core) {
        AirportSimulationCore sim = (AirportSimulationCore) core;
        SwingUtilities.invokeLater(() -> {
            lblSimTime.setText(String.format("Čas: %.2f", sim.getCurrentTime()));
            lblReplications.setText("Replikácie: " + sim.getCompletedReplications());

            if (rbVisualMode.isSelected()) {
                updateVisual(sim);
            } else {
                lblAvgWait.setText(String.format("%.2f min", sim.getAvgWaitTime()));
                lblAvgQueueLen.setText(String.format("%.4f", sim.getAvgQueueLen()));
            }
        });
    }

    private void updateVisual(AirportSimulationCore sim) {
        updateStavLabel(lblGiveBox1, sim.isGiveBox1Available());
        updateStavLabel(lblGiveBox2, sim.isGiveBox2Available());
        updateStavLabel(lblBoxCheck1, sim.isBoxCheck1Available());
        updateStavLabel(lblBoxCheck2, sim.isBoxCheck2Available());
        updateStavLabel(lblMetalic1, sim.isMetalCheck1Available());
        updateStavLabel(lblMetalic2, sim.isMetalCheck2Available());

        updateProgressBar(pbInitQueue1, sim.getQueue1Size());
        updateProgressBar(pbInitQueue2, sim.getQueue2Size());
        updateProgressBar(pbXrayQueue1, sim.getXrayQueue1Size());
        updateProgressBar(pbXrayQueue2, sim.getXrayQueue2Size());
        updateProgressBar(pbMetalicQueue1, sim.getMetalicQueue1Size());
        updateProgressBar(pbMetalicQueue2, sim.getMetalicQueue2Size());

        updateCustomerList(taQueue1Customers, sim.getQueue1());
        updateCustomerList(taQueue2Customers, sim.getQueue2());
        updateCustomerList(taMetalicQueue1, sim.getMetalicQueue1());
        updateCustomerList(taMetalicQueue2, sim.getMetalicQueue2());
        taXrayQueue1.setText("Prepravky: " + sim.getXrayQueue1Size());
        taXrayQueue2.setText("Prepravky: " + sim.getXrayQueue2Size());

        for (String log : sim.drainLogs()) {
            taLog.append(log + "\n");
        }
        taLog.setCaretPosition(taLog.getDocument().getLength());
    }

    private void updateStavLabel(JLabel lbl, boolean available) {
        lbl.setText(available ? "voľný" : "obsadený");
        lbl.setForeground(available ? new Color(0, 150, 0) : Color.RED);
    }

    private void updateProgressBar(JProgressBar pb, int value) {
        int max = pb.getMaximum();
        pb.setValue(Math.min(value, max));
        pb.setString(value + " / " + max);
        pb.setForeground(value >= max ? Color.RED : value > max / 2 ? Color.ORANGE : new Color(0, 150, 0));
    }

    private void updateCustomerList(JTextArea ta, LinkedList<?> queue) {
        try {
            Object[] snapshot = queue.toArray();
            StringBuilder sb = new StringBuilder();
            for (Object o : snapshot) sb.append("#").append(o).append(" ");
            ta.setText(sb.toString());
        } catch (Exception e) {
            // preskočíme ak simulácia práve modifikuje frontu
        }
    }

    // ===================== AKCIE =====================
    private void onStart() {
        btnStart.setEnabled(false);
        btnStop.setEnabled(true);
        boolean visual = rbVisualMode.isSelected();
        btnPause.setEnabled(visual);

        if (visual) {
            sleepEvent = new EventSleep(0, core, 0.5, new long[]{500 - speedSlider.getValue()});
            core.setSleepEvent(sleepEvent);
        } else {
            core.setSleepEvent(null);
            sleepEvent = null;
        }

        new Thread(() -> {
            core.runSimulation(visual ? 1 : 100000);
            SwingUtilities.invokeLater(() -> {
                refresh(core);
                btnStart.setEnabled(true);
                btnStop.setEnabled(false);
                btnPause.setEnabled(false);
                btnPause.setText("Pauza");
            });
        }) {{
            setDaemon(true);
            setPriority(Thread.NORM_PRIORITY); // ← zmeň MAX na NORM
        }}.start();
    }

    private void onStop() { core.stop(); }

    private void onPause() {
        boolean paused = core.isPaused();
        core.setPaused(!paused);
        btnPause.setText(paused ? "Pauza" : "Pokračovať");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainGUI::new);
    }
}