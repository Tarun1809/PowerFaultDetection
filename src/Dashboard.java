import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class Dashboard extends JFrame {

    // GUI Components
    private JLabel statusLabel, faultTypeLabel;
    private JPanel chartPanel;
    private DefaultTableModel faultModel;
    private JTable faultTable;
    private Thread alarmThread;
    private boolean alarmRunning = false;
    private boolean blink = false;
    private Timer liveTimer;
    private boolean liveRunning = false;

    public Dashboard() {
        setTitle("AI Based Fault Detection in Power System");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(240, 240, 240));

        // Header
        JLabel title = new JLabel("⚡ Fault Detection in Power System – Java Simulation", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setOpaque(true);
        title.setBackground(new Color(35, 35, 120));
        title.setForeground(Color.WHITE);
        title.setPreferredSize(new Dimension(100, 70));
        add(title, BorderLayout.NORTH);

        // Left Panel (Inputs)
        JPanel leftPanel = new JPanel();
        leftPanel.setPreferredSize(new Dimension(260, 0));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setLayout(new GridLayout(15, 1, 10, 10));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField voltageField = new JTextField();
        JTextField currentField = new JTextField();
        JTextField impedanceField = new JTextField();
        String[] faults = {"No Fault", "LG Fault", "LL Fault", "LLG Fault", "LLL Fault"};
        JComboBox<String> faultCombo = new JComboBox<>(faults);

        leftPanel.add(new JLabel("Phase Voltage (V):"));
        leftPanel.add(voltageField);
        leftPanel.add(new JLabel("Phase Current (A):"));
        leftPanel.add(currentField);
        leftPanel.add(new JLabel("Impedance (Z):"));
        leftPanel.add(impedanceField);
        leftPanel.add(new JLabel("Select Fault Type:"));
        leftPanel.add(faultCombo);

        JButton detectBtn = new JButton("Detect Fault");
        detectBtn.setBackground(new Color(35, 150, 80));
        detectBtn.setForeground(Color.WHITE);
        detectBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        leftPanel.add(detectBtn);

        JButton resetBtn = new JButton("Reset System");
        resetBtn.setBackground(new Color(200, 80, 60));
        resetBtn.setForeground(Color.WHITE);
        resetBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        leftPanel.add(resetBtn);

        JButton liveBtn = new JButton("Live Monitoring Mode");
        liveBtn.setBackground(new Color(120, 60, 180));
        liveBtn.setForeground(Color.WHITE);
        liveBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        leftPanel.add(liveBtn);

        JButton pdfBtn = new JButton("Export PDF Report");
        pdfBtn.setBackground(new Color(50, 100, 180));
        pdfBtn.setForeground(Color.WHITE);
        pdfBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        leftPanel.add(pdfBtn);

        add(leftPanel, BorderLayout.WEST);

        // Middle Panel (Status + Fault Table)
        JPanel midPanel = new JPanel(new BorderLayout());
        midPanel.setPreferredSize(new Dimension(300, 0));
        midPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        statusLabel = new JLabel("System Status: NORMAL", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        statusLabel.setOpaque(true);
        statusLabel.setBackground(new Color(220, 255, 220));
        midPanel.add(statusLabel, BorderLayout.NORTH);

        faultTypeLabel = new JLabel("Fault Type: NONE", SwingConstants.CENTER);
        faultTypeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        faultTypeLabel.setOpaque(true);
        faultTypeLabel.setBackground(new Color(220, 235, 255));
        midPanel.add(faultTypeLabel, BorderLayout.CENTER);

        // Fault Table
        faultModel = new DefaultTableModel(new String[]{"Time","Voltage","Fault Type","Status"},0);
        faultTable = new JTable(faultModel);
        JScrollPane scroll = new JScrollPane(faultTable);
        scroll.setPreferredSize(new Dimension(300,200));
        midPanel.add(scroll, BorderLayout.SOUTH);

        add(midPanel, BorderLayout.CENTER);

        // Right Panel (Chart)
        chartPanel = new JPanel();
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setPreferredSize(new Dimension(450, 0));
        chartPanel.setBorder(BorderFactory.createTitledBorder("Waveform Visualization"));
        add(chartPanel, BorderLayout.EAST);

        // -------- Button Actions --------
        detectBtn.addActionListener(e -> detectFault(voltageField, faultCombo));
        resetBtn.addActionListener(e -> resetSystem());
        liveBtn.addActionListener(e -> toggleLiveMonitoring(voltageField, faultCombo, liveBtn));
        pdfBtn.addActionListener(e -> PDFReport.generate(
                faultCombo.getSelectedItem().toString(),
                voltageField.getText(),
                currentField.getText(),
                impedanceField.getText()
        ));

        setVisible(true);
    }

    private void detectFault(JTextField voltageField, JComboBox<String> faultCombo) {
        String selectedFault = faultCombo.getSelectedItem().toString();
        double voltage = Double.parseDouble(voltageField.getText());
        List<Double> waveform = FaultCalculator.getWaveform(selectedFault);
        JPanel newChart = ChartGenerator.generateWaveform(waveform);

        chartPanel.removeAll();
        chartPanel.add(newChart);
        chartPanel.revalidate();
        chartPanel.repaint();

        if(selectedFault.equals("No Fault")) {
            statusLabel.setText("System Status: NORMAL");
            statusLabel.setBackground(new Color(220, 255, 220));
            faultTypeLabel.setText("Fault Type: NONE");
            alarmRunning = false;
        } else {
            statusLabel.setText("System Status: FAULT DETECTED");
            statusLabel.setBackground(new Color(255, 220, 220));
            faultTypeLabel.setText("Fault Type: "+selectedFault);

            if(!alarmRunning){
                alarmRunning = true;
                alarmThread = new Thread(() -> {
                    try {
                        while(alarmRunning){
                            Toolkit.getDefaultToolkit().beep();
                            Thread.sleep(700);
                        }
                    } catch (Exception ex){}
                });
                alarmThread.start();
            }
        }

        CSVLogger.log(selectedFault, voltageField.getText(), "N/A","N/A");
        faultModel.addRow(new Object[]{java.time.LocalTime.now().withNano(0), voltage, selectedFault, selectedFault.equals("No Fault")?"Normal":"Active"});
    }

    private void resetSystem() {
        alarmRunning = false;
        if(liveTimer!=null) liveTimer.stop();
        statusLabel.setText("System Status: NORMAL");
        statusLabel.setBackground(new Color(220,255,220));
        faultTypeLabel.setText("Fault Type: NONE");
        chartPanel.removeAll();
        chartPanel.revalidate();
        chartPanel.repaint();
    }

    private void toggleLiveMonitoring(JTextField voltageField, JComboBox<String> faultCombo, JButton liveBtn) {
        if(!liveRunning){
            liveRunning = true;
            liveBtn.setText("Stop Live Monitoring");
            liveTimer = new Timer(2000, e -> detectFault(voltageField,faultCombo));
            liveTimer.start();
        } else {
            liveRunning = false;
            liveBtn.setText("Live Monitoring Mode");
            if(liveTimer!=null) liveTimer.stop();
        }
    }
}
