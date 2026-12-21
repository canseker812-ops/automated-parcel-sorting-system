package com.kargo.ui;

import com.kargo.model.City;
import com.kargo.model.Parcel;
import com.kargo.model.RejectedParcel;
import com.kargo.service.SortingService;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;
import java.util.function.Consumer;

public class ParcelEntryPanel extends JPanel {
    private final SortingService sortingService;
    private final Consumer<String> onEvent;
    private final Consumer<City> onAccepted;
    private final JTextField barcodeField = new JTextField();
    private final JComboBox<City> cityBox = new JComboBox<>(City.values());
    private final JTextField weightField = new JTextField();
    private final JTextField widthField = new JTextField();
    private final JTextField heightField = new JTextField();
    private final JTextField lengthField = new JTextField();
    private final JTextArea resultArea = new JTextArea(2, 10);
    private int sampleNumber = 101;

    public ParcelEntryPanel(SortingService sortingService, Consumer<String> onEvent) {
        this(sortingService, onEvent, city -> {});
    }

    public ParcelEntryPanel(SortingService sortingService, Consumer<String> onEvent,
                            Consumer<City> onAccepted) {
        super(new BorderLayout(0, 7));
        this.sortingService = sortingService;
        this.onEvent = onEvent;
        this.onAccepted = onAccepted;
        setBackground(UiTheme.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.LINE),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        cityBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                return super.getListCellRendererComponent(list,
                        value instanceof City city ? city.getDisplayName() : value,
                        index, selected, focus);
            }
        });

        JLabel title = UiTheme.title("Koli kabul");
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 7, 0);
        addField(form, c, "Barkod", barcodeField);
        barcodeField.putClientProperty("JTextField.placeholderText", "BRK-101");
        addField(form, c, "Varış şehri", cityBox);
        addField(form, c, "Ağırlık (kg)", weightField);

        JPanel dimensions = new JPanel(new GridLayout(1, 3, 7, 0));
        dimensions.setOpaque(false);
        dimensions.add(field("En", widthField));
        dimensions.add(field("Boy", lengthField));
        dimensions.add(field("Yük.", heightField));
        JPanel dp = new JPanel(new BorderLayout(0, 6));
        dp.setOpaque(false);
        dp.add(UiTheme.label("Boyutlar (cm)", 12, Font.BOLD, UiTheme.INK), BorderLayout.NORTH);
        dp.add(dimensions, BorderLayout.CENTER);
        c.gridy++;
        form.add(dp, c);

        JButton addButton = UiTheme.primary("Koli ekle");
        addButton.setPreferredSize(new Dimension(100, 34));
        JButton sampleButton = new JButton("Örnek doldur");
        sampleButton.setPreferredSize(new Dimension(100, 30));
        addButton.addActionListener(e -> addParcel());
        sampleButton.addActionListener(e -> fillSample());
        for (JTextField input : new JTextField[]{barcodeField, weightField, widthField, heightField, lengthField})
            input.addActionListener(e -> addParcel());

        c.gridy++;
        c.insets = new Insets(2, 0, 7, 0);
        form.add(addButton, c);
        c.gridy++;
        form.add(sampleButton, c);

        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        c.gridy++;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        form.add(spacer, c);

        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setBackground(UiTheme.BG);
        resultArea.setForeground(UiTheme.MUTED);
        resultArea.setText("Henüz işlem yapılmadı.");
        resultArea.setMargin(new Insets(5, 6, 5, 6));
        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createLineBorder(UiTheme.LINE));
        JPanel result = new JPanel(new BorderLayout(0, 7));
        result.setOpaque(false);
        result.add(UiTheme.label("Son kabul sonucu", 12, Font.BOLD, UiTheme.INK), BorderLayout.NORTH);
        result.add(resultScroll, BorderLayout.CENTER);

        add(form, BorderLayout.CENTER);
        add(result, BorderLayout.SOUTH);
    }

    private JPanel field(String label, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(UiTheme.label(label, 12, Font.BOLD, UiTheme.INK), BorderLayout.NORTH);
        input.setPreferredSize(new Dimension(30, 29));
        p.add(input, BorderLayout.CENTER);
        return p;
    }

    private void addField(JPanel form, GridBagConstraints c, String name, JComponent input) {
        c.gridy = c.gridy == GridBagConstraints.RELATIVE ? 0 : c.gridy + 1;
        form.add(field(name, input), c);
    }

    private void addParcel() {
        City city = (City) cityBox.getSelectedItem();
        String barcode = barcodeField.getText();
        Optional<Parcel> result = sortingService.registerParcel(
                barcode, city == null ? null : city.getDisplayName(),
                parseNumber(weightField.getText()), parseNumber(widthField.getText()),
                parseNumber(heightField.getText()), parseNumber(lengthField.getText()));

        if (result.isPresent()) {
            Parcel parcel = result.get();
            showResult("Kabul edildi: " + parcel, UiTheme.GREEN);
            onEvent.accept("Kabul: " + parcel);
            onAccepted.accept(city);
            clearFields();
            barcodeField.requestFocusInWindow();
        } else {
            String reason = sortingService.getLastRejection()
                    .map(RejectedParcel::reason).orElse("Bilinmeyen hata");
            String shownBarcode = barcode == null || barcode.isBlank() ? "(boş barkod)" : barcode.trim();
            showResult("Reddedildi: " + reason, UiTheme.RED);
            onEvent.accept("Red: " + shownBarcode + " -> " + reason);
        }
    }

    private void showResult(String text, Color color) {
        resultArea.setForeground(color);
        resultArea.setText(text);
        resultArea.setCaretPosition(0);
    }

    private void fillSample() {
        String id;
        boolean used;
        do {
            id = "BRK-" + sampleNumber++;
            final String candidate = id;
            used = sortingService.getAcceptedParcels().stream()
                    .anyMatch(p -> p.getBarcode().equals(candidate));
        } while (used);
        barcodeField.setText(id);
        weightField.setText("5.5");
        widthField.setText("20");
        heightField.setText("15");
        lengthField.setText("30");
        barcodeField.requestFocusInWindow();
    }

    private void clearFields() {
        for (JTextField input : new JTextField[]{barcodeField, weightField, widthField, heightField, lengthField})
            input.setText("");
    }

    public void reset() {
        clearFields();
        cityBox.setSelectedIndex(0);
        sampleNumber = 101;
        showResult("Henüz işlem yapılmadı.", UiTheme.MUTED);
    }

    private static double parseNumber(String raw) {
        if (raw == null || raw.isBlank()) return Double.NaN;
        try {
            return Double.parseDouble(raw.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }
}
