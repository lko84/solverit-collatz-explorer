package com.lko84.solverit.collatz.ui;

import com.lko84.solverit.collatz.core.BigUInt;
import com.lko84.solverit.collatz.core.CollatzCache;
import com.lko84.solverit.collatz.core.CollatzExecutor;
import com.lko84.solverit.collatz.core.CollatzResult;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.concurrent.CompletableFuture;

public class CollatzGUI extends JFrame {
    private static final Logger log = LogManager.getLogger(CollatzGUI.class);

    private final CollatzCache cache;
    private final CollatzExecutor executor;

    private JTextField rangeStartField;
    private JTextField rangeEndField;
    private JTextArea sequenceArea;
    private JTextArea resultsArea;
    private JButton calculateButton;
    private JProgressBar progressBar;
    private JLabel cacheLabel;

    public CollatzGUI() {
        this.cache = new CollatzCache();
        this.executor = new CollatzExecutor(cache);

        initComponents();
        updateCacheLabel();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                shutdown();
            }
        });
    }

    private void initComponents() {
        setTitle("Collatz Conjecture Solver");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Input panel
        JPanel inputPanel = createInputPanel();
        mainPanel.add(inputPanel, BorderLayout.NORTH);

        // Center panel with tabs
        JTabbedPane tabbedPane = new JTabbedPane();

        // Results tab
        resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setAutoscrolls(true);
        resultsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane resultsScroll = new JScrollPane(resultsArea);
        tabbedPane.addTab("Results", resultsScroll);

        // Sequence tab
        sequenceArea = new JTextArea();
        sequenceArea.setEditable(false);
        sequenceArea.setAutoscrolls(true);
        sequenceArea.setLineWrap(true);
        sequenceArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane sequenceScroll = new JScrollPane(sequenceArea);
        tabbedPane.addTab("Sequence dump", sequenceScroll);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Status panel
        JPanel statusPanel = createStatusPanel();
        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        gbc.gridx = 0;
        gbc.gridy = 0;
        rangeStartField = new JHintTextField("666802794924192159620153383706532354810021343333362923944048440954059617233504550821860533584711774575609712709954967", 10, "Range start");
        panel.add(rangeStartField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        rangeEndField = new JHintTextField("", 10, "Range end");
        panel.add(rangeEndField, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridheight = 2;
        gbc.weightx = 0.1;
        gbc.weighty = 1.0;
        calculateButton = new JButton("Calculate");
        calculateButton.addActionListener(e -> calculate());
        panel.add(calculateButton, gbc);

        return panel;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        panel.add(progressBar, BorderLayout.CENTER);

        cacheLabel = new JLabel();
        cacheLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cache.clear();
                updateCacheLabel();
            }
        });
        panel.add(cacheLabel, BorderLayout.EAST);

        return panel;
    }

    private void calculate() {
        if (rangeStartField.getText().isBlank()) {
            showError("Please enter a number");
        }
        BigUInt rangeStart = BigUInt.parseString(rangeStartField.getText().trim());
        BigUInt rangeEnd = rangeEndField.getText().isBlank() ? rangeStart : BigUInt.parseString(rangeEndField.getText().trim());


        if (rangeStart.compareTo(BigUInt.ZERO) <= 0 || rangeStart.compareTo(rangeEnd) > 0) {
            showError("Invalid range");
            return;
        }

        if (rangeEnd.subtract(rangeStart).compareTo(BigUInt.TEN_THOUSAND) >= 0) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Large range detected. This may take a while. Continue?",
                    "Confirm", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) return;
        }

        setButtonsEnabled(false);
        resultsArea.setText("Processing range...\n");
        sequenceArea.setText("");

        BigUInt total = rangeEnd.subtract(rangeStart).add(BigUInt.ONE);
        progressBar.setMaximum(total.toClampedInt());
        progressBar.setValue(0);
        progressBar.setIndeterminate(false);

        CompletableFuture.runAsync(() -> {
            resultsArea.append("Processing...\n");

            try {
                executor.solveRange(rangeStart, rangeEnd, this::dumpSequence, this::dumpResult)
                        .thenAccept(results -> SwingUtilities.invokeLater(() -> {
                            resultsArea.append("\nCompleted!\n");
                            setButtonsEnabled(true);
                            updateCacheLabel();
                        }))
                        .exceptionally(ex -> {
                            log.error("Error processing range", ex);
                            SwingUtilities.invokeLater(() -> {
                                showError("Error: " + ex.getMessage());
                                setButtonsEnabled(true);
                            });
                            return null;
                        });
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public void dumpSequence(BigUInt sequence) {
        SwingUtilities.invokeLater(() -> {
            sequenceArea.append(String.format("%s, ", sequence));
            log.info(sequence);
        });
    }

    public void dumpResult(CollatzResult result) {
        SwingUtilities.invokeLater(() -> {
            SwingUtilities.invokeLater(() -> {
                resultsArea.append(result.toString());
                resultsArea.append("\n");
                progressBar.setValue(progressBar.getValue() + 1);
            });
        });
    }

    private void setButtonsEnabled(boolean enabled) {
        calculateButton.setEnabled(enabled);
    }

    private void updateCacheLabel() {
        cacheLabel.setText(String.format("Cache: %d entries", cache.size()));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void shutdown() {
        log.info("Shutting down GUI");
        executor.shutdown();
        cache.saveCache();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                log.warn("Could not set system look and feel", e);
            }

            CollatzGUI gui = new CollatzGUI();
            gui.setVisible(true);
        });
    }
}