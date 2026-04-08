package GUI;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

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
    private JLabel lblGlobInitQueueCI;
    private JLabel lblGlobOutputQueueCI;

    // Modely Linka 1 a 2
    private DefaultTableModel tmInit1, tmXray1, tmMetalic1, tmOutputBox1, tmOutputCustomer1;
    private JProgressBar pbInit1, pbXray1, pbMetalic1, pbOutputBox1, pbOutputCustomer1;

    private DefaultTableModel tmInit2, tmXray2, tmMetalic2, tmOutputBox2, tmOutputCustomer2;
    private JProgressBar pbInit2, pbXray2, pbMetalic2, pbOutputBox2, pbOutputCustomer2;
    private JLabel lblGlobOutputQueue;

    // Pole textov pre slider
    private final String[] speedLabels = {"0.1x", "0.25x", "0.5x", "1.0x", "2x", "5x", "10x", "25x", "50x", "100x", "200x"};


    // Nové atribúty v MainGUI
    private JLabel lblCurSystemTime;
    private JLabel lblCurInitQueue;
    private JLabel lblCurOutputQueue;
    private JLabel lblCurServed;

    // Atribúty pre globálne štatistiky (tie už asi máš)
    private JLabel lblGlobSystemTime;
    private JLabel lblGlobSystemTimeCI; // Pre interval spoľahlivosti
    private JLabel lblGlobInitQueue;
    private JButton btnExperiment;

    //graf:

    private JTextField tfTargetCapacity, tfGraphPoints, tfGraphReplications;
    private JButton btnDrawGraph;
    private XYSeries seriesTime, seriesOutQ, seriesInitQ;

    //zahrievanie:
    private XYSeries eyeballingSeries;
    private JTextField tfEyeballingStep, tfEyeballingReps, tfEyeballingCapacity;
    private JTextField tfDailyCapacity;
    private JTextField tfExpStart, tfExpEnd, tfExpStep, tfExpReps;
    private JLabel lblGlobalServed,lblGlobServedCI;


    public MainGUI() {
        setTitle("Airport Security Simulation - MVP");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1350, 900);

        // Vytvorenie záložiek
        JTabbedPane tabbedPane = new JTabbedPane();

        // --- ZÁLOŽKA 1: Pôvodná simulácia ---
        JPanel tabSimulation = new JPanel(new BorderLayout(10, 10));
        tabSimulation.add(buildControlPanel(), BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.add(buildStatsPanel(), BorderLayout.NORTH);
        visualPanel = buildVisualPanel();
        visualPanel.setVisible(false);
        centerWrapper.add(visualPanel, BorderLayout.CENTER);

        tabSimulation.add(centerWrapper, BorderLayout.CENTER);

        // --- ZÁLOŽKA 2: Graf závislosti ---
        JPanel tabGraph = buildGraphTab();

        // Pridanie do okna
        tabbedPane.addTab("Beh simulácie", tabSimulation);
        tabbedPane.addTab("Grafická závislosť (Citlivosť)", tabGraph);

        JPanel warmUpPanel = new JPanel(new BorderLayout());

// Horný panel s ovládaním
        JPanel warmUpControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        warmUpControls.setBorder(BorderFactory.createTitledBorder("Vizuálny odhad (Eyeballing)"));

        tfEyeballingStep = new JTextField("3600", 5);
        tfEyeballingReps = new JTextField("1", 4);
        tfEyeballingCapacity = new JTextField("5760", 6);

        warmUpControls.add(new JLabel("Krok (s):"));
        warmUpControls.add(tfEyeballingStep);
        warmUpControls.add(new JLabel("Replikácie:"));
        warmUpControls.add(tfEyeballingReps);
        warmUpControls.add(new JLabel("Kapacita:"));
        warmUpControls.add(tfEyeballingCapacity);

        JButton btnRunEyeballing = new JButton("Spustiť pozorovanie");
        btnRunEyeballing.addActionListener(e -> presenter.runEyeballingObservation());
        warmUpControls.add(btnRunEyeballing);


        warmUpPanel.add(warmUpControls, BorderLayout.NORTH);

// Graf pre eyeballing
        eyeballingSeries = new XYSeries("Priemerný počet ľudí v radoch");
        XYSeriesCollection eyeballingDataset = new XYSeriesCollection(eyeballingSeries);
        JFreeChart eyeballingChart = ChartFactory.createXYLineChart(
                "Sledovanie ustáleného stavu", "Simulačný čas (hodiny)", "Počet osôb v systéme (ks)",
                eyeballingDataset, PlotOrientation.VERTICAL, true, true, false
        );

        XYPlot eyeballingPlot = eyeballingChart.getXYPlot();

        // Pevná X-os na 24 hodín (86 400 sekúnd)
        NumberAxis xWAAxis = (NumberAxis) eyeballingPlot.getDomainAxis();
        //xWAAxis.setRange(0, 1440);
        xWAAxis.setAutoRange(true);

        ChartPanel chartPanel = new ChartPanel(eyeballingChart);
        chartPanel.setDisplayToolTips(true);

        // Y-os musí začínať od nuly (aby graf nelietal vo vzduchu)
        NumberAxis yWAAxis = (NumberAxis) eyeballingPlot.getRangeAxis();
        yWAAxis.setAutoRangeIncludesZero(true);

        warmUpPanel.add( chartPanel , BorderLayout.CENTER);

        tabbedPane.addTab("Zahrievanie", warmUpPanel);


        add(tabbedPane);
        setVisible(true);
    }

    private JPanel buildGraphTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // 1. Horný ovládací panel pre rýchly graf
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Nastavenia grafu (rýchly náhľad)"));

        tfTargetCapacity = new JTextField("1000", 6);
        tfGraphPoints = new JTextField("5", 4);
        tfGraphReplications = new JTextField("100", 6);
        btnDrawGraph = new JButton("Vykresliť graf");

        topPanel.add(new JLabel("Cieľová kapacita:")); topPanel.add(tfTargetCapacity);
        topPanel.add(Box.createHorizontalStrut(15));
        topPanel.add(new JLabel("Počet bodov:")); topPanel.add(tfGraphPoints);
        topPanel.add(Box.createHorizontalStrut(15));
        topPanel.add(new JLabel("Replikácie na bod:")); topPanel.add(tfGraphReplications);
        topPanel.add(Box.createHorizontalStrut(15));
        topPanel.add(btnDrawGraph);

        btnDrawGraph.addActionListener(e -> {
            if (presenter != null) presenter.runGraphExperiment();
        });

        // 2. NOVÝ PANEL: Ovládanie pre hromadný export (CSV)
        JPanel exportPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        exportPanel.setBorder(BorderFactory.createTitledBorder("Hromadný export (Detailná analýza do CSV)"));

        tfExpStart = new JTextField("5700", 5);
        tfExpEnd = new JTextField("5750", 5);
        tfExpStep = new JTextField("1.0", 4);
        tfExpReps = new JTextField("500", 5);
        // btnExperiment je už inicializovaný v konštruktore/atribútoch

        exportPanel.add(new JLabel("Štart:")); exportPanel.add(tfExpStart);
        exportPanel.add(Box.createHorizontalStrut(10));
        exportPanel.add(new JLabel("Koniec:")); exportPanel.add(tfExpEnd);
        exportPanel.add(Box.createHorizontalStrut(10));
        exportPanel.add(new JLabel("Krok:")); exportPanel.add(tfExpStep);
        exportPanel.add(Box.createHorizontalStrut(10));
        exportPanel.add(new JLabel("Replikácie:")); exportPanel.add(tfExpReps);
        exportPanel.add(Box.createHorizontalStrut(15));
        exportPanel.add(btnExperiment);


        // Spojenie oboch panelov do jedného horného kontajnera
        JPanel combinedTop = new JPanel(new GridLayout(2, 1));
        combinedTop.add(topPanel);
        combinedTop.add(exportPanel);
        panel.add(combinedTop, BorderLayout.NORTH);

        // --- Vytvorenie JFreeChart (bezo zmien) ---
        seriesTime = new XYSeries("Čas v systéme (min)");
        seriesOutQ = new XYSeries("Rad na batožinu (osoby)");
        seriesInitQ = new XYSeries("Rad pred RTG (osoby)");

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(seriesTime);

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Citlivosť systému na zmenu kapacity",
                "Kapacita (osoby/deň)",
                "Čas v systéme (HH:MM:SS)",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false
        );

        XYPlot plot = chart.getXYPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesPaint(0, Color.RED);
        plot.setRenderer(renderer);
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        NumberAxis xAxis = (NumberAxis) plot.getDomainAxis();
        xAxis.setAutoRange(true);
        xAxis.setLowerMargin(0.01);
        xAxis.setUpperMargin(0.01);

        NumberAxis yAxis = (NumberAxis) plot.getRangeAxis();
        yAxis.setAutoRange(true);
        yAxis.setAutoRangeIncludesZero(false);
        yAxis.setNumberFormatOverride(new java.text.NumberFormat() {
            @Override
            public StringBuffer format(double number, StringBuffer toAppendTo, java.text.FieldPosition pos) {
                long totalSeconds = (long) (number * 60);
                long h = totalSeconds / 3600;
                long m = (totalSeconds % 3600) / 60;
                long s = totalSeconds % 60;

                // Naformátujeme to ako HH:MM:SS (napr. 00:07:30)
                return toAppendTo.append(String.format("%02d:%02d:%02d", h, m, s));
            }

            @Override
            public StringBuffer format(long number, StringBuffer toAppendTo, java.text.FieldPosition pos) {
                return format((double) number, toAppendTo, pos);
            }

            @Override
            public Number parse(String source, java.text.ParsePosition parsePosition) {
                return null;
            }
        });

        ChartPanel chartPanel = new ChartPanel(chart);
        panel.add(chartPanel, BorderLayout.CENTER);

        return panel;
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
        btnExperiment = new JButton("Experimenty (CSV)");
        btnExperiment.setBackground(new Color(230, 240, 255));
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

        lblSimTime = new JLabel("Čas: 00:00:00");
        lblSimTime.setFont(new Font("Monospaced", Font.BOLD, 14));

        btnStart.addActionListener(e -> { if(presenter != null) presenter.startSimulation(); });
        btnStop.addActionListener(e -> { if(presenter != null) presenter.stopSimulation(); });
        btnPause.addActionListener(e -> { if(presenter != null) presenter.pauseSimulation(); });
        btnExperiment.addActionListener(e -> {
            // Ak už je tlačidlo vypnuté (alebo beží iná simulácia), druhý klik sa odignoruje
            if (btnExperiment.isEnabled() && presenter != null) {
                presenter.runExperiments();
            }
        });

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
        topPanel.add(Box.createHorizontalStrut(15));
        topPanel.add(btnExperiment); // Pridanie tlačidla do riadku
        topPanel.add(Box.createHorizontalStrut(25));

        // DRUHÝ RIADOK: Parametre simulácie cez JTextField
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Nastavenia simulácie"));

        tfReplications = new JTextField("1000", 6);
        tfInputBelt = new JTextField("4", 3);
        tfOutputBelt = new JTextField("5", 3);
        tfDailyCapacity = new JTextField("5760", 5);

        bottomPanel.add(new JLabel("Počet replikácií:")); bottomPanel.add(tfReplications);
        bottomPanel.add(Box.createHorizontalStrut(15));
        bottomPanel.add(new JLabel("Kapacita:")); bottomPanel.add(tfDailyCapacity);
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
        JPanel wrapper = new JPanel(new GridLayout(1, 2, 20, 0)); // Rozdelíme na 2 polovice (Priebežné a Globálne)

        // 1. POLOVICA - Priebežné štatistiky
        JPanel curPanel = new JPanel(new GridLayout(4, 1));
        curPanel.setBorder(BorderFactory.createTitledBorder("Priebežné štatistiky (Aktuálna 1 replikácia)"));

        lblCurSystemTime = new JLabel("Čas v systéme: -");
        lblCurInitQueue = new JLabel("Rad pred RTG: -");
        lblCurOutputQueue = new JLabel("Rad na výstupe: -");
        lblCurServed = new JLabel("Vybavených: 0");

        curPanel.add(lblCurSystemTime);
        curPanel.add(lblCurInitQueue);
        curPanel.add(lblCurOutputQueue);
        curPanel.add(lblCurServed);

        JPanel globPanel = new JPanel(new GridLayout(5, 2, 10, 5));
        globPanel.setBorder(BorderFactory.createTitledBorder("Globálne štatistiky (Všetky replikácie)"));

        // Inicializácia labelov
        lblGlobSystemTime = new JLabel("Priemerný čas v systéme: -");
        lblGlobSystemTimeCI = new JLabel("IS 95%: -");

        lblGlobInitQueue = new JLabel("Priemerný rad pred RTG: -");
        lblGlobInitQueueCI = new JLabel("IS 95%: -");

        lblGlobOutputQueue = new JLabel("Priemerný rad na výstupe: -");
        lblGlobOutputQueueCI = new JLabel("IS 95%: -");

        lblReplications = new JLabel("Dokončené replikácie: 0");

        lblGlobalServed = new JLabel("Priem. vybavených: -");
        lblGlobServedCI = new JLabel("IS 95%: -");

        // 1. riadok: Čas v systéme
        globPanel.add(lblGlobSystemTime);
        globPanel.add(lblGlobSystemTimeCI);

// 2. riadok: Rad pred RTG
        globPanel.add(lblGlobInitQueue);
        globPanel.add(lblGlobInitQueueCI);

// 3. riadok: Rad na výstupe
        globPanel.add(lblGlobOutputQueue);
        globPanel.add(lblGlobOutputQueueCI);

// 4. riadok: Replikácie a prázdne miesto (aby bol pravý stĺpec plný)
        globPanel.add(lblReplications);
        globPanel.add(new JLabel("")); // <-- TOTO MUSÍ ZOSTAŤ, drží to tvar tabuľky!

// 5. riadok: Vybavení a ich IS (ktorý sme práve pridali)
        globPanel.add(lblGlobalServed);
        globPanel.add(lblGlobServedCI);

        wrapper.add(curPanel);
        wrapper.add(globPanel);
        return wrapper;
    }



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
    public void updateGlobalStats(double avgSysTime, double sysCiLow, double sysCiHigh,
                                  double avgInitQ, double initQCiLow, double initQCiHigh,
                                  double avgOutQ, double outQCiLow, double outQCiHigh,
                                  int reps, double currentTime,
                                  double avgServed, double servedCiLow, double servedCiHigh) {

        // --- Čas v systéme ---
        lblGlobSystemTime.setText(String.format("Priemerný čas v systéme: %.2f min", avgSysTime));
        lblGlobSystemTimeCI.setText(formatCI("IS 95% (Čas)", sysCiLow, sysCiHigh));

        // --- Rad pred RTG ---
        lblGlobInitQueue.setText(String.format("Priemerný rad pred RTG: %.2f osôb", avgInitQ));
        lblGlobInitQueueCI.setText(formatCI("IS 95% (RTG rad)", initQCiLow, initQCiHigh));

        // --- Rad na výstupe ---
        lblGlobOutputQueue.setText(String.format("Priemerný rad na výstupe: %.2f osôb", avgOutQ));
        lblGlobOutputQueueCI.setText(formatCI("IS 95% (Výst. rad)", outQCiLow, outQCiHigh));

        lblReplications.setText("Dokončené replikácie: " + reps);

        // ZMENA TU: Formátovanie simulačného času na HH:MM:SS
        lblSimTime.setText("Čas: " + formatTime(currentTime));

        if (lblGlobalServed != null) {
            lblGlobalServed.setText(String.format("Priem. vybavených: %.0f", avgServed));
            lblGlobServedCI.setText(formatCI("IS 95% (Vybavení)", servedCiLow, servedCiHigh));
        }
    }

    private String formatCI(String label, double low, double high) {
        if (Double.isNaN(low) || Double.isNaN(high)) return label + ": počítam...";
        return String.format("%s: <%.3f, %.3f>", label, low, high);
    }


    @Override public int getTargetCapacity() { return parseSafe(tfTargetCapacity.getText(), 1000); }
    @Override public int getGraphPointsCount() { return Math.max(1, parseSafe(tfGraphPoints.getText(), 5)); }
    @Override public int getGraphReplications() { return Math.max(1, parseSafe(tfGraphReplications.getText(), 100)); }

    @Override
    public void clearGraph() {
        seriesTime.clear();
        seriesOutQ.clear();
        seriesInitQ.clear();
    }

    @Override
    public void addGraphPoint(double capacity, double time, double outQ, double initQ) {
        seriesTime.add(capacity, time);
        seriesOutQ.add(capacity, outQ);
        seriesInitQ.add(capacity, initQ);
    }


    @Override
    public void clearEyeballingChart() {
        if (eyeballingSeries != null) {
            eyeballingSeries.clear();
        }
    }

    @Override
    public void addEyeballingPoint(double time, double value) {
        if (eyeballingSeries != null) {
            eyeballingSeries.add(time, value);
        }
    }

    @Override public int getEyeballingStep() { return parseSafe(tfEyeballingStep.getText(), 3600); }
    @Override public int getEyeballingReps() { return parseSafe(tfEyeballingReps.getText(), 1); }
    @Override public int getEyeballingCapacity() { return parseSafe(tfEyeballingCapacity.getText(), 5760); }

    @Override
    public int getDailyCapacity() {
        return parseSafe(tfDailyCapacity.getText(), 5706);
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
            return 0.5;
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


    public void updateCurrentRepStats(double sysTimeMinutes, double initQ, double outQ, int served) {
        // Premenis minuty na sekundy a sformatujes
        String formattedTime = formatTime(sysTimeMinutes * 60);

        lblCurSystemTime.setText("Čas v systéme: " + formattedTime);
        lblCurInitQueue.setText(String.format("Rad pred RTG: %.2f osôb", initQ));
        lblCurOutputQueue.setText(String.format("Rad na výstupe: %.2f osôb", outQ));
        lblCurServed.setText("Vybavených: " + served);
    }

    private String formatTime(double totalSeconds) {
        long s = (long) totalSeconds;
        long hours = s / 3600;
        long minutes = (s % 3600) / 60;
        long seconds = s % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }


    public int getExpStart() { return parseSafe(tfExpStart.getText(), 5700); }
    public int getExpEnd() { return parseSafe(tfExpEnd.getText(), 5750); }
    public double getExpStep() {
        try { return Double.parseDouble(tfExpStep.getText().trim()); }
        catch(Exception e) { return 1.0; }
    }
    public int getExpReps() { return parseSafe(tfExpReps.getText(), 500); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainGUI view = new MainGUI();
            new SimPresenter(view);
        });
    }
}