package com.kargo.ui;

import com.kargo.model.City;
import com.kargo.service.QueueManager;
import com.kargo.service.SortingService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

final class ConsolePanel extends JPanel {
    private final QueueManager queueManager;
    private final SortingService sortingService;
    private final ParcelEntryPanel entryPanel;
    private final GatesPanel gatesPanel;
    private final ReportPanel reportPanel;
    private final ConveyorPanel conveyor;
    private final JLabel inputs = metricValue(), accepted = metricValue(), waiting = metricValue(),
            delivered = metricValue(), rejected = metricValue();
    private final JLabel statusLabel = UiTheme.label("Hazır", 12, Font.PLAIN, UiTheme.MUTED);
    private final DateTimeFormatter clock = DateTimeFormatter.ofPattern("HH:mm:ss");

    ConsolePanel(QueueManager queueManager, SortingService sortingService) {
        super(new BorderLayout());
        this.queueManager = queueManager;
        this.sortingService = sortingService;
        setBackground(UiTheme.BG);
        reportPanel = new ReportPanel();
        conveyor = new ConveyorPanel(queueManager);
        entryPanel = new ParcelEntryPanel(sortingService, this::handleEvent, conveyor::animateAccepted);
        gatesPanel = new GatesPanel(sortingService, queueManager, this::handleEvent);

        add(buildHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBackground(UiTheme.BG);
        content.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));
        content.add(buildMetrics(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD));
        tabs.addTab("Operasyon", buildOperation());
        tabs.addTab("Rapor ve işlem kayıtları", reportPanel);
        content.add(tabs, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setBackground(UiTheme.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.LINE),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        footer.add(statusLabel, BorderLayout.CENTER);
        footer.add(UiTheme.label("FIFO • Yerel simülasyon", 12, Font.PLAIN, UiTheme.MUTED), BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
        refreshAll();
    }

    private JPanel buildHeader() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(UiTheme.NAVY);
        bar.setPreferredSize(new Dimension(0, 68));
        bar.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));

        JPanel words = new JPanel(new BorderLayout(0, 2));
        words.setOpaque(false);
        words.add(UiTheme.label("Aktarma Merkezi", 23, Font.BOLD, Color.WHITE), BorderLayout.CENTER);
        words.add(UiTheme.label("Operasyon kontrolü    •    " + City.values().length
                + " çıkış kapısı    •    Kapı kapasitesi: " + queueManager.getCapacityPerGate(),
                12, Font.PLAIN, new Color(191, 211, 224)), BorderLayout.SOUTH);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        tools.setOpaque(false);
        JButton refresh = new JButton("Yenile");
        refresh.addActionListener(e -> {
            refreshAll();
            log("Rapor yenilendi.");
            setStatus("Rapor yenilendi.", UiTheme.MUTED);
        });
        JButton reset = new JButton("Verileri temizle");
        reset.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(this,
                    "Tüm kabul, ret ve teslim kayıtları silinecek. Devam edilsin mi?",
                    "Verileri temizle", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (option == JOptionPane.YES_OPTION) clearAll();
        });
        tools.add(refresh);
        tools.add(reset);
        bar.add(words, BorderLayout.CENTER);
        bar.add(tools, BorderLayout.EAST);
        return bar;
    }

    private static JLabel metricValue() {
        return UiTheme.label("0", 25, Font.BOLD, UiTheme.INK);
    }

    private JPanel buildMetrics() {
        JPanel strip = UiTheme.surface(new GridLayout(1, 5, 0, 0));
        strip.setPreferredSize(new Dimension(0, 70));
        strip.add(metric("Toplam giriş", inputs, UiTheme.INK, true));
        strip.add(metric("Kabul edilen", accepted, UiTheme.GREEN, true));
        strip.add(metric("Kuyrukta", waiting, UiTheme.BLUE, true));
        strip.add(metric("Teslim alınan", delivered, UiTheme.INK, true));
        strip.add(metric("Reddedilen", rejected, UiTheme.RED, false));
        return strip;
    }

    private JPanel metric(String name, JLabel value, Color color, boolean separator) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, separator ? 1 : 0, UiTheme.LINE),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)));
        p.add(UiTheme.label(name, 12, Font.PLAIN, UiTheme.MUTED));
        value.setForeground(color);
        p.add(value);
        return p;
    }

    private JPanel buildOperation() {
        JPanel operations = new JPanel(new BorderLayout(12, 0));
        operations.setBackground(UiTheme.BG);
        operations.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JScrollPane entryScroll = new JScrollPane(entryPanel);
        entryScroll.setBorder(null);
        entryScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        entryScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        entryScroll.setPreferredSize(new Dimension(285, 0));
        entryScroll.getVerticalScrollBar().setUnitIncrement(14);
        operations.add(entryScroll, BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        JPanel diagram = UiTheme.surface(new BorderLayout(0, 4));
        diagram.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.LINE), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        JPanel diagramHeading = new JPanel(new BorderLayout());
        diagramHeading.setOpaque(false);
        diagramHeading.add(UiTheme.title("Ayrıştırma hattı"), BorderLayout.WEST);
        diagramHeading.add(UiTheme.label("Şematik görünüm", 11, Font.PLAIN, UiTheme.MUTED), BorderLayout.EAST);
        diagram.add(diagramHeading, BorderLayout.NORTH);
        diagram.add(conveyor, BorderLayout.CENTER);

        center.add(diagram, BorderLayout.CENTER);
        gatesPanel.setPreferredSize(new Dimension(0, 244));
        center.add(gatesPanel, BorderLayout.SOUTH);
        operations.add(center, BorderLayout.CENTER);
        return operations;
    }

    private void handleEvent(String message) {
        if (message.startsWith("Kabul")) setStatus(message, UiTheme.GREEN);
        else if (message.startsWith("Red")) {
            setStatus(message, UiTheme.RED);
            conveyor.animateRejected();
        } else if (message.startsWith("Hata")) setStatus(message, UiTheme.RED);
        else setStatus(message, UiTheme.INK);
        log(message);
        refreshAll();
    }

    private void log(String message) {
        reportPanel.appendLog(LocalTime.now().format(clock) + "  " + message);
    }

    private void refreshAll() {
        int ok = sortingService.getAcceptedCount();
        int no = sortingService.getRejectedCount();
        inputs.setText(Integer.toString(ok + no));
        accepted.setText(Integer.toString(ok));
        waiting.setText(Integer.toString(queueManager.totalInQueue()));
        delivered.setText(Integer.toString(sortingService.getDeliveredCount()));
        rejected.setText(Integer.toString(no));
        gatesPanel.refresh();
        conveyor.repaint();
        reportPanel.setReport(sortingService.generateReport());
    }

    private void clearAll() {
        sortingService.reset();
        queueManager.reset();
        entryPanel.reset();
        conveyor.resetAnimation();
        reportPanel.clearLog();
        refreshAll();
        setStatus("Tüm veriler temizlendi.", UiTheme.MUTED);
        log("Temizlendi.");
    }

    private void setStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setToolTipText(message);
        statusLabel.setForeground(color);
    }
}
