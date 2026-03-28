package GUI;

import Core.AirportSimulationCore;
import Core.EventCore;
import Core.ISimDelegate;
import Event.EventSleep;

import javax.swing.*;
import java.awt.*;

public class MainGUI extends JFrame implements ISimDelegate {

    private AirportSimulationCore core;
    private EventSleep sleepEvent;

    // --- Režim 1 (rýchle replikácie) ---
    private JLabel lblReplications;
    private JLabel lblAvgWait;
    private JLabel lblAvgQueueLen;

    // --- Režim 2 (vizuálny beh) ---
    private JLabel lblSimTime;
    private JLabel lblQueueSize;
    private JSlider speedSlider;
    private JButton btnPause;

    // --- Spoločné ---
    private JButton btnStart;
    private JButton btnStop;
    private JRadioButton rbFastMode;
    private JRadioButton rbVisualMode;

    public MainGUI() {
        this.core = new AirportSimulationCore(1000);
        core.registerDelegate(this);

        setTitle("Airport Simulation");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 400);
        setLayout(new BorderLayout());

        add(buildControlPanel(), BorderLayout.NORTH);
        add(buildStatsPanel(), BorderLayout.CENTER);

        setVisible(true);
    }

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
        JLabel lblSpeed = new JLabel("Rýchlosť:");

        btnStart.addActionListener(e -> onStart());
        btnStop.addActionListener(e -> onStop());
        btnPause.addActionListener(e -> onPause());

        rbVisualMode.addActionListener(e -> speedSlider.setVisible(true));
        rbFastMode.addActionListener(e -> speedSlider.setVisible(false));

        speedSlider.addChangeListener(e -> {
            if (sleepEvent != null) {
                sleepEvent.setSleepTime(500 - speedSlider.getValue()); // vyššia hodnota = pomalšie
            }
        });

        panel.add(rbFastMode);
        panel.add(rbVisualMode);
        panel.add(btnStart);
        panel.add(btnStop);
        panel.add(btnPause);
        panel.add(lblSpeed);
        panel.add(speedSlider);

        return panel;
    }

    private JPanel buildStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JLabel("Simulačný čas:"));
        lblSimTime = new JLabel("0.00");
        panel.add(lblSimTime);

        panel.add(new JLabel("Počet v rade:"));
        lblQueueSize = new JLabel("0");
        panel.add(lblQueueSize);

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

    @Override
    public void refresh(EventCore core) {
        AirportSimulationCore sim = (AirportSimulationCore) core;
        SwingUtilities.invokeLater(() -> {
            lblSimTime.setText(String.format("%.2f", sim.getCurrentTime()));
            lblQueueSize.setText(String.valueOf(sim.getQueueSize()));
            // ďalšie fieldy dopĺňaš keď ich pridáš do jadra
        });
    }

    private void onStart() {
        btnStart.setEnabled(false);
        btnStop.setEnabled(true);

        boolean visual = rbVisualMode.isSelected();
        btnPause.setEnabled(visual);

        if (visual) {
            // GUI samo naplánuje EventSleep — jadro o tom nevie
            sleepEvent = new EventSleep(0, core, 0.5, new long[]{500 - speedSlider.getValue()});
            core.planEvent(sleepEvent);
        } else {
            sleepEvent = null;
        }

        new Thread(() -> {
            core.runSimulation(visual ? 1 : 100000);
            SwingUtilities.invokeLater(() -> {
                btnStart.setEnabled(true);
                btnStop.setEnabled(false);
                btnPause.setEnabled(false);
                btnPause.setText("Pauza");
            });
        }) {{
            setDaemon(true);
            setPriority(Thread.MAX_PRIORITY);
        }}.start();
    }

    private void onStop() {
        core.stop();
    }

    private void onPause() {
        boolean paused = core.isPaused();
        core.setPaused(!paused);
        btnPause.setText(paused ? "Pauza" : "Pokračovať");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainGUI::new);
    }
}