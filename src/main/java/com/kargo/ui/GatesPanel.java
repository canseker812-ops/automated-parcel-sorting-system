package com.kargo.ui;

import com.kargo.exception.InvalidParcelException;
import com.kargo.model.City;
import com.kargo.model.Parcel;
import com.kargo.service.QueueManager;
import com.kargo.service.SortingService;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.Locale;
import java.util.function.Consumer;

public class GatesPanel extends JPanel {
    private final SortingService sortingService;
    private final QueueManager queueManager;
    private final Consumer<String> onEvent;
    private final City[] cities = City.values();
    private final JTable table;
    private final GateModel model = new GateModel();
    private final JButton deliverButton = UiTheme.primary("FIFO teslim al");

    public GatesPanel(SortingService sortingService, QueueManager queueManager, Consumer<String> onEvent) {
        super(new BorderLayout(0, 8));
        this.sortingService = sortingService;
        this.queueManager = queueManager;
        this.onEvent = onEvent;
        setBackground(UiTheme.WHITE);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UiTheme.LINE),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(UiTheme.title("Çıkış kapıları"), BorderLayout.WEST);
        deliverButton.setToolTipText("Seçili kapının kuyruğundaki ilk koliyi teslim al");
        deliverButton.addActionListener(e -> deliverSelected());
        heading.add(deliverButton, BorderLayout.EAST);
        add(heading, BorderLayout.NORTH);

        table = new JTable(model);
        table.setRowHeight(31);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(UiTheme.LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 28));
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        table.setFillsViewportHeight(true);
        int[] widths = {85, 105, 125, 150, 90};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        table.getColumnModel().getColumn(2).setCellRenderer(new FillRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean selected,
                    boolean focused, int row, int col) {
                Component out = super.getTableCellRendererComponent(tbl, value, selected, focused, row, col);
                if (!selected) out.setForeground(UiTheme.loadColor(queueManager.size(cities[row]),
                        queueManager.getCapacityPerGate()));
                return out;
            }
        });
        table.getSelectionModel().addListSelectionListener(e -> updateButton());
        table.setRowSelectionInterval(0, 0);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader());
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.LINE));
        scroll.setPreferredSize(new Dimension(630, 184));
        add(scroll, BorderLayout.CENTER);
        updateButton();
    }

    public void refresh() {
        int row = table.getSelectedRow();
        model.fireTableDataChanged();
        if (row >= 0 && row < cities.length) table.setRowSelectionInterval(row, row);
        else if (row < 0 && cities.length > 0) table.setRowSelectionInterval(0, 0);
        updateButton();
    }

    private void updateButton() {
        int row = table.getSelectedRow();
        deliverButton.setEnabled(row >= 0 && queueManager.size(cities[row]) > 0);
    }

    private void deliverSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        City city = cities[row];
        try {
            Parcel parcel = sortingService.deliverNext(city);
            onEvent.accept("Teslim alındı (" + city.getGateId() + "): " + parcel);
        } catch (InvalidParcelException e) {
            onEvent.accept("Hata (" + city.getGateId() + "): " + e.getMessage());
        }
        refresh();
    }

    private final class FillRenderer extends JComponent implements javax.swing.table.TableCellRenderer {
        private int n, max;
        private Color background, foreground;
        @Override public Component getTableCellRendererComponent(JTable tbl, Object value,
                boolean selected, boolean focused, int row, int column) {
            n = queueManager.size(cities[row]);
            max = queueManager.getCapacityPerGate();
            background = selected ? tbl.getSelectionBackground() : tbl.getBackground();
            foreground = selected ? tbl.getSelectionForeground() : tbl.getForeground();
            setFont(tbl.getFont());
            return this;
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D d = (Graphics2D) g.create();
            d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            d.setColor(background);
            d.fillRect(0, 0, getWidth(), getHeight());
            String text = n + " / " + max;
            d.setFont(getFont());
            int textWidth = d.getFontMetrics().stringWidth(text);
            int width = Math.max(12, getWidth() - textWidth - 26);
            int y = getHeight() / 2 - 3;
            d.setColor(UiTheme.LINE);
            d.fillRoundRect(7, y, width, 6, 6, 6);
            d.setColor(UiTheme.loadColor(n, max));
            if (n > 0) d.fillRoundRect(7, y, Math.max(2, (int)(width * (double)n / max)), 6, 6, 6);
            d.setColor(foreground);
            d.drawString(text, 14 + width, (getHeight() - d.getFontMetrics().getHeight()) / 2
                    + d.getFontMetrics().getAscent());
            d.dispose();
        }
    }

    private final class GateModel extends AbstractTableModel {
        private final String[] headers = {"Kapı / Bant", "Varış merkezi", "Doluluk", "Sıradaki koli", "Durum"};
        @Override public int getRowCount() { return cities.length; }
        @Override public int getColumnCount() { return headers.length; }
        @Override public String getColumnName(int c) { return headers[c]; }
        @Override public Object getValueAt(int row, int col) {
            City city = cities[row];
            int size = queueManager.size(city);
            int capacity = queueManager.getCapacityPerGate();
            return switch (col) {
                case 0 -> city.getGateId() + " / " + city.getBeltId();
                case 1 -> city.getDisplayName();
                case 2 -> size + " / " + capacity;
                case 3 -> queueManager.peekNext(city)
                        .map(p -> String.format(Locale.ROOT, "%s · %.2f kg%s", p.getBarcode(),
                                p.getWeightKg(), p.isHeavy() ? " • Ağır" : ""))
                        .orElse("—");
                case 4 -> size == 0 ? "Boş" : size >= capacity ? "Dolu"
                        : size >= capacity * 0.8 ? "Kritik" : "Hazır";
                default -> "";
            };
        }
    }
}
