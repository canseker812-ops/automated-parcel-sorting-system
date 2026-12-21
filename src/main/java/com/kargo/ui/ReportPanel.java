package com.kargo.ui;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Font;

public class ReportPanel extends JPanel {
    private static final Font MONO_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 12);

    private final JTextArea reportArea = new JTextArea(24, 44);
    private final JTextArea logArea = new JTextArea(5, 44);

    public ReportPanel() {
        super(new BorderLayout(6, 6));
        reportArea.setEditable(false);
        reportArea.setFont(MONO_FONT);
        reportArea.setLineWrap(true);
        reportArea.setWrapStyleWord(true);
        logArea.setEditable(false);
        logArea.setFont(MONO_FONT);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        JPanel reportHolder = new JPanel(new BorderLayout());
        reportHolder.setBorder(BorderFactory.createTitledBorder("Rapor"));
        reportHolder.add(new JScrollPane(reportArea), BorderLayout.CENTER);

        JPanel logHolder = new JPanel(new BorderLayout());
        logHolder.setBorder(BorderFactory.createTitledBorder("Son İşlem Logu"));
        logHolder.add(new JScrollPane(logArea), BorderLayout.CENTER);

        add(reportHolder, BorderLayout.CENTER);
        add(logHolder, BorderLayout.SOUTH);
    }

    public void setReport(String text) {
        reportArea.setText(text);
        reportArea.setCaretPosition(0);
    }

    public void appendLog(String line) {
        logArea.append(line + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public void clearLog() {
        logArea.setText("");
    }
}
