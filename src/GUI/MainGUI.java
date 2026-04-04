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
    private JLabel lblSimTime, lblReplications, lblAvgWait, lblServed, lblInitQueue, lblOutputQueue;
    private JLabel lblSpeedDisplay; // Nový štítok pre výpis rýchlosti
    private JTextField tfReplications, tfInputBelt, tfOutputBelt;
    private JTextField tfSimStep;
    private JTextArea taLog;
    private JPanel visualPanel;

    // Modely Linka 1 a 2
    private DefaultTableModel tmInit1, tmXray1, tmMetalic1, tmOutputBox1, tmOutputCustomer1;
    private JProgressBar pbInit1, pbXray1, pbMetalic1, pbOutputBox1, pbOutputCustomer1;

    private DefaultTableModel tmInit2, tmXray2, tmMetalic2, tmOutputBox2, tmOutputCustomer2;
    private JProgressBar pbInit2, pbXray2, pbMetalic2, pbOutputBox2, pbOutputCustomer2;

    // Pole textov pre slider
    private final String[] speedLabels = {"0.1x", "0.25x", "0.5x", "1.0x", "2x", "5x", "10x", "25x", "50x", "100x", "MAX"};

    public MainGUI() {
        setTitle("Airport Security Simulation - MVP");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1350, 900);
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
        JPanel mainWrapper = new JPanel(new GridLayout(2, 1));

        // PRVÝ RIADOK: Ovládanie (Start, Stop, Vizuál...)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnStart = new JButton("Spustiť");
        btnStop = new JButton("Zastaviť");
        btnPause = new JButton("Pauza");
        btnStop.setEnabled(false);
        btnPause.setEnabled(false);

        cbVisualMode = new JCheckBox("Vizuálny režim");

        // Slider má teraz len 11 krokov (indexy 0 až 10). Predvolený je index 3 (čo je 1.0x rýchlosť)
        speedSlider = new JSlider(0, speedLabels.length - 1, 3);
        speedSlider.setEnabled(false);
        speedSlider.setPreferredSize(new Dimension(150, 25));

        lblSpeedDisplay = new JLabel(speedLabels[3], SwingConstants.CENTER);
        lblSpeedDisplay.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblSpeedDisplay.setForeground(Color.BLUE);

        // Panel na zoskupenie slidera a jeho popisku pod neho
        JPanel speedPanel = new JPanel(new BorderLayout());
        speedPanel.add(new JLabel(" Rýchlosť:"), BorderLayout.WEST);
        speedPanel.add(speedSlider, BorderLayout.CENTER);
        speedPanel.add(lblSpeedDisplay, BorderLayout.SOUTH);

        lblSimTime = new JLabel("Čas: 0.00s");
        lblSimTime.setFont(new Font("Monospaced", Font.BOLD, 14));

        btnStart.addActionListener(e -> { if(presenter != null) presenter.startSimulation(); });
        btnStop.addActionListener(e -> { if(presenter != null) presenter.stopSimulation(); });
        btnPause.addActionListener(e -> { if(presenter != null) presenter.pauseSimulation(); });

        speedSlider.addChangeListener(e -> {
            lblSpeedDisplay.setText(speedLabels[speedSlider.getValue()]);
            if(presenter != null) presenter.speedChanged(speedSlider.getValue());
        });

        cbVisualMode.addActionListener(e -> {
            boolean visual = cbVisualMode.isSelected();
            speedSlider.setEnabled(visual);
            btnPause.setEnabled(visual && btnStop.isEnabled());
            visualPanel.setVisible(visual);
            if (presenter != null) presenter.toggleVisualMode(visual);
            if (visual) tfReplications.setText("1");
        });

        topPanel.add(btnStart); topPanel.add(btnStop); topPanel.add(btnPause);
        topPanel.add(Box.createHorizontalStrut(15));
        topPanel.add(cbVisualMode);
        topPanel.add(Box.createHorizontalStrut(15));
        topPanel.add(speedPanel); // Pridáme náš nový zgrupovaný panel
        topPanel.add(Box.createHorizontalStrut(25));
        topPanel.add(lblSimTime);

        // DRUHÝ RIADOK: Parametre simulácie cez JTextField
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Nastavenia simulácie"));

        tfReplications = new JTextField("1000", 6);
        tfInputBelt = new JTextField("4", 3);
        tfOutputBelt = new JTextField("5", 3);

        bottomPanel.add(new JLabel("Počet replikácií:")); bottomPanel.add(tfReplications);
        bottomPanel.add(Box.createHorizontalStrut(15));
        bottomPanel.add(new JLabel("Kapacita pred RTG:")); bottomPanel.add(tfInputBelt);
        bottomPanel.add(Box.createHorizontalStrut(15));
        bottomPanel.add(new JLabel("Kapacita za RTG:")); bottomPanel.add(tfOutputBelt);

        mainWrapper.add(topPanel);
        mainWrapper.add(bottomPanel);

        tfSimStep = new JTextField("0.5", 3);
        bottomPanel.add(new JLabel("Vizualny krok (par. B z cvika):"));
        bottomPanel.add(tfSimStep);

        return mainWrapper;
    }

    private JPanel buildStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 5, 10, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Globálne štatistiky"));

        lblReplications = new JLabel("Replikácie: 0", SwingConstants.CENTER);
        lblAvgWait = new JLabel("Priem. čakanie: -", SwingConstants.CENTER);
        lblServed = new JLabel("Vybavení cestujúci: -", SwingConstants.CENTER);
        lblInitQueue = new JLabel("Rad pred RTG: -", SwingConstants.CENTER);
        lblOutputQueue = new JLabel("Rad na výstupe: -", SwingConstants.CENTER);

        panel.add(lblReplications);
        panel.add(lblServed);
        panel.add(lblAvgWait);
        panel.add(lblInitQueue);
        panel.add(lblOutputQueue);
        return panel;
    }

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
    public void updateGlobalStats(double time, int reps, double avgWait, int served, double initLen, double outLen) {
        lblSimTime.setText(String.format("Čas: %.2f s", time));
        lblReplications.setText("Replikácie: " + reps);
        lblAvgWait.setText(String.format("Priem. čakanie: %.2f min", avgWait));
        lblServed.setText("Vybavení: " + served);
        lblInitQueue.setText(String.format("Rad pred RTG: %.2f", initLen));
        lblOutputQueue.setText(String.format("Rad na výstupe: %.2f", outLen));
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

    @Override
    public int getReplicationsCount() { return parseSafe(tfReplications.getText(), 1000); }

    @Override
    public int getInputBeltSize() { return parseSafe(tfInputBelt.getText(), 4); }

    @Override
    public int getOutputBeltSize() { return parseSafe(tfOutputBelt.getText(), 5); }

    private int parseSafe(String text, int defaultValue) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    @Override
    public void updateProgressBarLimits(int inputBeltMax, int outputBeltMax) {
        if (pbXray1 != null) {
            pbXray1.setMaximum(inputBeltMax);
            pbXray2.setMaximum(inputBeltMax);
            pbOutputBox1.setMaximum(outputBeltMax);
            pbOutputBox2.setMaximum(outputBeltMax);
        }
    }

    @Override
    public double getSimStep() {
        try {
            return Double.parseDouble(tfSimStep.getText().trim());
        } catch (Exception e) {
            return 0.5; // Predvolená hodnota pri chybe
        }
    }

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
            tmInit1 = createCustomerModel(); tmXray1 = createBoxModel(); tmMetalic1 = createCustomerModel();
            pbInit1 = createPB(20); pbXray1 = createPB(4); pbMetalic1 = createPB(20);
            tablePanel.add(createTableSection("Vstupná fronta (Zákazníci)", tmInit1, pbInit1));
            tablePanel.add(createTableSection("X-Ray Tunel (Boxy)", tmXray1, pbXray1));
            tablePanel.add(createTableSection("Detektor kovu (Zákazníci)", tmMetalic1, pbMetalic1));
            tmOutputBox1 = createBoxModel(); tmOutputCustomer1 = createCustomerModel();
            pbOutputBox1 = createPB(5); pbOutputCustomer1 = createPB(20);
            tablePanel.add(createTableSection("Výstupný pás (boxy)", tmOutputBox1, pbOutputBox1));
            tablePanel.add(createTableSection("Čakajúci na batozinu", tmOutputCustomer1, pbOutputCustomer1));
        } else {
            tmInit2 = createCustomerModel(); tmXray2 = createBoxModel(); tmMetalic2 = createCustomerModel();
            pbInit2 = createPB(20); pbXray2 = createPB(4); pbMetalic2 = createPB(20);
            tablePanel.add(createTableSection("Vstupná fronta (Zákazníci)", tmInit2, pbInit2));
            tablePanel.add(createTableSection("X-Ray Tunel (Boxy)", tmXray2, pbXray2));
            tablePanel.add(createTableSection("Detektor kovu (Zákazníci)", tmMetalic2, pbMetalic2));
            tmOutputBox2 = createBoxModel(); tmOutputCustomer2 = createCustomerModel();
            pbOutputBox2 = createPB(5); pbOutputCustomer2 = createPB(20);
            tablePanel.add(createTableSection("Výstupný pás (boxy)", tmOutputBox2, pbOutputBox2));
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
        taLog = new JTextArea(); taLog.setEditable(false); taLog.setFont(new Font("Monospaced", Font.PLAIN, 11));
        panel.add(new JScrollPane(taLog), BorderLayout.CENTER);
        JButton btnClear = new JButton("Vymazať");
        btnClear.addActionListener(e -> taLog.setText(""));
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.add(btnClear);
        panel.add(rightPanel, BorderLayout.EAST);
        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainGUI view = new MainGUI();
            new SimPresenter(view);
        });
    }
}