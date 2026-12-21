package com.kargo.ui;

import com.kargo.service.QueueManager;
import com.kargo.service.SortingService;

import javax.swing.JFrame;
import javax.swing.WindowConstants;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;

public class MainFrame extends JFrame {
    public MainFrame(QueueManager queueManager, SortingService sortingService) {
        super("Otomatik Kargo Ayrıştırma Merkezi");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setContentPane(new ConsolePanel(queueManager, sortingService));

        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(1060, screen.width), Math.min(690, screen.height)));
        setSize(Math.min(1380, screen.width - 24), Math.min(850, screen.height - 24));
        setLocationRelativeTo(null);
    }
}
