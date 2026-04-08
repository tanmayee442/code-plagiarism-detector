package com.plagiarism.ui;

import com.plagiarism.model.ComparisonResult;
import com.plagiarism.service.PlagiarismService;
import com.plagiarism.service.ResultService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.io.File;

public class MainFrame extends JFrame {
    private JLabel lbl1 = new JLabel("No file selected");
    private JLabel lbl2 = new JLabel("No file selected");
    private File file1, file2;
    private JTextArea resultArea = new JTextArea(6, 50);
    private JTable historyTable = new JTable();
    private final PlagiarismService service = new PlagiarismService();
    private final ResultService resultService = new ResultService();

    public MainFrame() {
        setTitle("Code Plagiarism Detector");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Detect", buildDetectPanel());
        tabs.addTab("History", buildHistoryPanel());

        add(tabs);
        setVisible(true);
    }

    private JPanel buildDetectPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // File selection
        JPanel filePanel = new JPanel(new GridLayout(2, 3, 10, 10));
        filePanel.setBorder(BorderFactory.createTitledBorder("Select Source Files"));

        JButton btn1 = new JButton("Browse File 1");
        JButton btn2 = new JButton("Browse File 2");
        btn1.addActionListener(e -> { file1 = chooseFile(); if (file1!=null) lbl1.setText(file1.getName()); });
        btn2.addActionListener(e -> { file2 = chooseFile(); if (file2!=null) lbl2.setText(file2.getName()); });

        filePanel.add(btn1); filePanel.add(lbl1); filePanel.add(new JLabel("(.java or .cpp)"));
        filePanel.add(btn2); filePanel.add(lbl2); filePanel.add(new JLabel("(.java or .cpp)"));

        // Result
        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        resultArea.setBorder(new EmptyBorder(8,8,8,8));
        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createTitledBorder("Analysis Result"));

        JButton analyzeBtn = new JButton("Analyze for Plagiarism");
        analyzeBtn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        analyzeBtn.setBackground(new Color(52, 120, 246));
        analyzeBtn.setForeground(Color.WHITE);
        analyzeBtn.setOpaque(true);
        analyzeBtn.addActionListener(e -> runAnalysis());

        panel.add(filePanel, BorderLayout.NORTH);
        panel.add(resultScroll, BorderLayout.CENTER);
        panel.add(analyzeBtn, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JButton refresh = new JButton("Refresh History");
        refresh.addActionListener(e -> loadHistory());

        panel.add(refresh, BorderLayout.NORTH);
        panel.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        loadHistory();
        return panel;
    }

    private void runAnalysis() {
        if (file1 == null || file2 == null) {
            JOptionPane.showMessageDialog(this, "Please select both files first.");
            return;
        }
        try {
            ComparisonResult result = service.compare(file1, file2);
            resultArea.setText(
                "File 1 : " + result.file1 + "\n" +
                "File 2 : " + result.file2 + "\n" +
                "─────────────────────────────────────────\n" +
                "Jaccard Similarity   : " + String.format("%.2f%%", result.jaccardScore * 100) + "\n" +
                "Cosine Similarity    : " + String.format("%.2f%%", result.cosineScore * 100) + "\n" +
                "Levenshtein Match    : " + String.format("%.2f%%", result.levenshteinScore * 100) + "\n" +
                "─────────────────────────────────────────\n" +
                "Overall Score        : " + String.format("%.2f%%", result.overallScore * 100) + "\n" +
                "Verdict              : " + result.verdict
            );

            // Color code verdict
            if (result.verdict.contains("HIGH")) resultArea.setForeground(Color.RED);
            else if (result.verdict.contains("MODERATE")) resultArea.setForeground(new Color(200, 100, 0));
            else resultArea.setForeground(new Color(0, 130, 0));

            loadHistory();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void loadHistory() {
        try {
            historyTable.setModel(resultService.getHistoryTableModel());
            // Color code verdict column
            historyTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable t, Object v,
                        boolean sel, boolean foc, int row, int col) {
                    super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                    String val = v == null ? "" : v.toString();
                    setForeground(val.contains("HIGH") ? Color.RED :
                                  val.contains("MODERATE") ? new Color(200,100,0) : new Color(0,130,0));
                    return this;
                }
            });
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private File chooseFile() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Source files (*.java, *.cpp)", "java", "cpp"));
        return fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION ? fc.getSelectedFile() : null;
    }
}