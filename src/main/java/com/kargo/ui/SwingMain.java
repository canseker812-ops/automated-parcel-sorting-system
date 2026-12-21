package com.kargo.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.kargo.service.QueueManager;
import com.kargo.service.SortingService;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Font;

public final class SwingMain {

    private SwingMain() {
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            FlatLightLaf.setup();

            UIManager.put("defaultFont",
                    new Font("Segoe UI", Font.PLAIN, 13));

            UIManager.put("Button.arc", 6);
            UIManager.put("Component.arc", 6);
            UIManager.put("TextComponent.arc", 6);

            QueueManager queueManager = new QueueManager();

            SortingService sortingService =
                    new SortingService(queueManager);

            MainFrame frame =
                    new MainFrame(queueManager, sortingService);

            frame.setVisible(true);
        });
    }
}