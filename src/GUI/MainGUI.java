package GUI;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainGUI extends JFrame implements ISimView {

    private SimPresenter presenter;

    // --- Komponenty ---
    private JSlider speedSlider;
    private JButton btnPause, btnStart, btnStop;
    private JCheckBox cbVisualMode;
    private JLabel lblSimTime, lblReplications, lblAvgWait, lblAvgQueueLen;
    private JTextArea taLog;
    private JPanel visualPanel;

    // Modely Linka 1
    private DefaultTableModel tmInit1, tmXray1, tmMetalic1, tmOutputBox1, tmOutputCustomer1;
    private JProgressBar pbInit1, pbXray1, pbMetalic1, pbOutputBox1, pbOutputCustomer1;

    // Modely Linka 2
    private DefaultTableModel tmInit2, tmXray2, tmMetalic2, tmOutputBox2, tmOutputCustomer2;
    private JProgressBar pbInit2, pbXray2, pbMetalic2, pbOutputBox2, pbOutputCustomer2;

    public MainGUI() {
        setTitle("Airport Security Simulation - MVP");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1300, 900);
        setLayout(new BorderLayout(10, 10));

        add(buildControlPanel(), BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.add(buildStatsPanel(), BorderLayout.NORTH);

        visualPanel = buildVisualPanel();
        visualPanel.setVisible(false);
        centerWrapper.add(visualPanel, BorderLayout.CENTER);

        add(centerWrapper, BorderLayout.CENTER);
        setVisible(true);
    }

    @Override
    public void setPresenter(SimPresenter presenter) {
        this.presenter = presenter;
    }

    private JPanel buildControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createEtchedBorder());

        btnStart = new JButton("Spustiť");
        btnStop = new JButton("Zastaviť");
        btnPause = new JButton("Pauza");
        btnStop.setEnabled(false);
        btnPause.setEnabled(false);

        cbVisualMode = new JCheckBox("Vizuálny režim");
        speedSlider = new JSlider(1, 499, 100);
        speedSlider.setEnabled(false);
        speedSlider.setPreferredSize(new Dimension(150, 25));

        lblSimTime = new JLabel("Čas: 0.00s");
        lblSimTime.setFont(new Font("Monospaced", Font.BOLD, 14));

        // EVENTY SÚ PRESMEROVANÉ NA PRESENTERA
        btnStart.addActionListener(e -> { if(presenter != null) presenter.startSimulation(); });
        btnStop.addActionListener(e -> { if(presenter != null) presenter.stopSimulation(); });
        btnPause.addActionListener(e -> { if(presenter != null) presenter.pauseSimulation(); });
        speedSlider.addChangeListener(e -> { if(presenter != null) presenter.speedChanged(speedSlider.getValue()); });

        cbVisualMode.addActionListener(e -> {
            boolean visual = cbVisualMode.isSelected();
            speedSlider.setEnabled(visual);
            btnPause.setEnabled(visual && btnStop.isEnabled());
            visualPanel.setVisible(visual);
            pack();
        });

        panel.add(btnStart); panel.add(btnStop); panel.add(btnPause);
        panel.add(Box.createHorizontalStrut(15));
        panel.add(cbVisualMode);
        panel.add(new JLabel(" Rýchlosť:")); panel.add(speedSlider);
        panel.add(Box.createHorizontalStrut(25));
        panel.add(lblSimTime);

        return panel;
    }

    // ... METÓDY buildStatsPanel(), buildVisualPanel(), buildLineUI(), buildLogPanel(), createPB(), createTableSection() a createCustomer/BoxModel()
    // Tieto zostávajú na chlp ROVNAKÉ ako si mal doteraz, vlož si ich sem...
    // (Skrátil som ich, aby nebol kód príliš dlhý, len si ich prekopíruj z tvojho starého MainGUI)

    // ================= IMPLEMENTÁCIA ISimView =================

    @Override public boolean isVisualMode() { return cbVisualMode.isSelected(); }
    @Override public int getSpeedSliderValue() { return speedSlider.getValue(); }

    @Override
    public void setControlsRunning(boolean isRunning) {
        btnStart.setEnabled(!isRunning);
        btnStop.setEnabled(isRunning);
        btnPause.setEnabled(isRunning && cbVisualMode.isSelected());
        if(!isRunning) btnPause.setText("Pauza");
    }

    @Override
    public void updatePauseButton(boolean isPaused) {
        btnPause.setText(isPaused ? "Pokračovať" : "Pauza");
    }

    @Override
    public void updateGlobalStats(double time, int reps, double avgWait, double avgLen) {
        lblSimTime.setText(String.format("Čas: %.2f s", time));
        lblReplications.setText("Replikácie: " + reps);
        lblAvgWait.setText(String.format("Priem. čakanie: %.2f min", avgWait));
        lblAvgQueueLen.setText(String.format("Priem. v rade: %.4f", avgLen));
    }

    @Override
    public void updateLine1(List<String[]> initQ, List<String[]> xrayQ, List<String[]> metalQ, List<String[]> outBoxQ, List<String[]> outCustQ, int[] pbs) {
        fillTable(tmInit1, initQ);
        fillTable(tmXray1, xrayQ);
        fillTable(tmMetalic1, metalQ);
        fillTable(tmOutputBox1, outBoxQ);
        fillTable(tmOutputCustomer1, outCustQ);

        updatePB(pbInit1, pbs[0]);
        updatePB(pbXray1, pbs[1]);
        updatePB(pbMetalic1, pbs[2]);
        updatePB(pbOutputBox1, pbs[3]);
        updatePB(pbOutputCustomer1, pbs[4]);
    }

    @Override
    public void updateLine2(List<String[]> initQ, List<String[]> xrayQ, List<String[]> metalQ, List<String[]> outBoxQ, List<String[]> outCustQ, int[] pbs) {
        fillTable(tmInit2, initQ);
        fillTable(tmXray2, xrayQ);
        fillTable(tmMetalic2, metalQ);
        fillTable(tmOutputBox2, outBoxQ);
        fillTable(tmOutputCustomer2, outCustQ);

        updatePB(pbInit2, pbs[0]);
        updatePB(pbXray2, pbs[1]);
        updatePB(pbMetalic2, pbs[2]);
        updatePB(pbOutputBox2, pbs[3]);
        updatePB(pbOutputCustomer2, pbs[4]);
    }

    @Override
    public void appendLogs(List<String> logs) {
        for (String log : logs) taLog.append(log + "\n");
        taLog.setCaretPosition(taLog.getDocument().getLength());
    }

    // Univerzálna metóda na plnenie tabuliek hlúpymi textami
    private void fillTable(DefaultTableModel tm, List<String[]> rows) {
        tm.setRowCount(0);
        if (rows != null) {
            for (String[] row : rows) tm.addRow(row);
        }
    }

    private void updatePB(JProgressBar pb, int val) {
        pb.setValue(val);
        pb.setString(val + " / " + pb.getMaximum());
        pb.setForeground(val >= pb.getMaximum() ? Color.RED : new Color(0, 120, 0));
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

        JPanel tablePanel = new JPanel(new GridLayout(5, 1, 0, 10));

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
            tmOutputBox1      = createBoxModel();
            tmOutputCustomer1 = createCustomerModel();
            pbOutputBox1      = createPB(5);
            pbOutputCustomer1 = createPB(20);
            tablePanel.add(createTableSection("Výstupný pás (boxy)",  tmOutputBox1,      pbOutputBox1));
            tablePanel.add(createTableSection("Čakajúci na batozinu", tmOutputCustomer1, pbOutputCustomer1));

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
            tmOutputBox2      = createBoxModel();
            tmOutputCustomer2 = createCustomerModel();
            pbOutputBox2      = createPB(5);
            pbOutputCustomer2 = createPB(20);
            tablePanel.add(createTableSection("Výstupný pás (boxy)",  tmOutputBox2,      pbOutputBox2));
            tablePanel.add(createTableSection("Čakajúci na batozinu", tmOutputCustomer2, pbOutputCustomer2));
        }

        linePanel.add(tablePanel, BorderLayout.CENTER);
        return linePanel;
    }

    private DefaultTableModel createCustomerModel() {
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

        JButton btnClear = new JButton("Vymazať");
        btnClear.addActionListener(e -> taLog.setText(""));

        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.add(btnClear);

        panel.add(rightPanel, BorderLayout.EAST);
        return panel;
    }

    // ================= SPUSTENIE APLIKÁCIE =================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainGUI view = new MainGUI();
            // Prepájame MVP vrstvy tu v main:
            new SimPresenter(view);
        });
    }

    // NEZABUDNI SEM VLOŽIŤ SVOJE METÓDY buildStatsPanel, buildVisualPanel ATĎ!
}