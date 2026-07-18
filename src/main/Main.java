package main;

import gui.MainWindow;
import javax.swing.*;

/**
 * Application entry point. Sets the system look and feel, then
 * starts the GUI on the Swing event dispatch thread.
 */
public class Main {
    public static void main(String[] args) {
        try {
    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
} catch (ClassNotFoundException | InstantiationException
         | IllegalAccessException | UnsupportedLookAndFeelException e) {
    // Not fatal -- fall back to the default cross-platform look and feel.
    System.err.println("Could not set system look and feel: " + e.getMessage());
}

        SwingUtilities.invokeLater(() -> {
            try {
                new MainWindow().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Failed to start application: " + e.getMessage(),
                        "Startup Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
