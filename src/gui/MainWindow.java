package gui;

import crypto.CryptoUtils;
import exception.CryptoAppException;
import service.FileEncryptionService;
import utility.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * The single application window. Left side handles free-form text
 * encryption/decryption, right side handles whole-file encryption/decryption.
 * All actual crypto work is delegated to CryptoUtils / FileEncryptionService
 * so this class only deals with layout and event wiring.
 */
public class MainWindow extends JFrame {

    private final JTextArea inputArea = new JTextArea(10, 46);
    private final JTextArea outputArea = new JTextArea(10, 46);
    private final JPasswordField passwordField = new JPasswordField(24);
    private final JCheckBox showPasswordBox = new JCheckBox("Show");
    private final JLabel statusLabel = new JLabel("Ready");

    private final FileEncryptionService fileService = new FileEncryptionService();
    private final ActivityLogPanel activityLogPanel = new ActivityLogPanel();

    public MainWindow() {
        super("Encryption Decryption Tool (AES-GCM)");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Encrypt / Decrypt", buildMainPanel());
        tabs.addTab("Activity Dashboard", activityLogPanel);
        add(tabs, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }

    // -----------------------------------------------------------------
    // Layout
    // -----------------------------------------------------------------

    private JPanel buildMainPanel() {
        JPanel root = new JPanel(new GridLayout(1, 2, 16, 16));
        root.setBorder(new EmptyBorder(14, 14, 14, 14));
        root.add(buildTextPanel());
        root.add(buildFilePanel());
        return root;
    }

    private JPanel buildTextPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Text Encryption / Decryption"));

        JPanel pwRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pwRow.add(new JLabel("Password:"));
        pwRow.add(passwordField);
        showPasswordBox.addActionListener(e ->
                passwordField.setEchoChar(showPasswordBox.isSelected() ? (char) 0 : '\u2022'));
        pwRow.add(showPasswordBox);
        panel.add(pwRow);
        panel.add(Box.createVerticalStrut(8));

        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setEditable(true);

        panel.add(new JLabel("Plaintext / Ciphertext Input:"));
        panel.add(new JScrollPane(inputArea));
        panel.add(Box.createVerticalStrut(8));
        panel.add(new JLabel("Output:"));
        panel.add(new JScrollPane(outputArea));
        panel.add(Box.createVerticalStrut(8));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonRow.add(makeButton("Encrypt Text", this::onEncryptText));
        buttonRow.add(makeButton("Decrypt Text", this::onDecryptText));
        buttonRow.add(makeButton("Copy Output", e -> copyToClipboard(outputArea.getText())));
        buttonRow.add(makeButton("Clear", e -> {
            inputArea.setText("");
            outputArea.setText("");
            setStatus("Cleared");
        }));
        panel.add(buttonRow);

        return panel;
    }

    private JPanel buildFilePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("File Encryption / Decryption"));

        panel.add(new JLabel("Encrypts to a new file with a .enc suffix,"));
        panel.add(new JLabel("decrypts .enc files back to a .dec file."));
        panel.add(Box.createVerticalStrut(10));

        panel.add(makeButton("Encrypt File...", this::onEncryptFile));
        panel.add(Box.createVerticalStrut(6));
        panel.add(makeButton("Decrypt File...", this::onDecryptFile));
        panel.add(Box.createVerticalStrut(16));

        JTextArea tips = new JTextArea(
                "Tips:\n" +
                "1. Use the same password to decrypt.\n" +
                "2. Wrong password or tampered data\n" +
                "   fails safely with a clear error.\n" +
                "3. Nothing is ever written to disk\n" +
                "   unless the operation succeeds.");
        tips.setEditable(false);
        tips.setOpaque(false);
        tips.setFont(tips.getFont().deriveFont(Font.PLAIN, 12f));
        panel.add(tips);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(new EmptyBorder(6, 14, 8, 14));
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    private JButton makeButton(String label, java.util.function.Consumer<ActionEvent> handler) {
        JButton button = new JButton(label);
        button.addActionListener(handler::accept);
        return button;
    }

    // -----------------------------------------------------------------
    // Text actions
    // -----------------------------------------------------------------

    private void onEncryptText(ActionEvent e) {
        char[] password = passwordField.getPassword();
        try {
            InputValidator.validateText(inputArea.getText(), "Input text");
            InputValidator.validatePassword(password);
            String result = CryptoUtils.encryptText(inputArea.getText(), password);
            outputArea.setText(result);
            setStatus("Text encrypted successfully.");
            activityLogPanel.logEntry("Encrypt", "Text", inputArea.getText().length() + " chars", true);
        } catch (CryptoAppException ex) {
            showError(ex.getMessage());
            activityLogPanel.logEntry("Encrypt", "Text", ex.getMessage(), false);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void onDecryptText(ActionEvent e) {
        char[] password = passwordField.getPassword();
        try {
            InputValidator.validateText(inputArea.getText(), "Input text");
            InputValidator.validatePassword(password);
            String result = CryptoUtils.decryptText(inputArea.getText(), password);
            outputArea.setText(result);
            setStatus("Text decrypted successfully.");
            activityLogPanel.logEntry("Decrypt", "Text", result.length() + " chars restored", true);
        } catch (CryptoAppException ex) {
            showError(ex.getMessage());
            activityLogPanel.logEntry("Decrypt", "Text", ex.getMessage(), false);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    // -----------------------------------------------------------------
    // File actions
    // -----------------------------------------------------------------

    private void onEncryptFile(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a file to encrypt");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        Path input = chooser.getSelectedFile().toPath();
        Path output = input.resolveSibling(input.getFileName().toString() + ".enc");
        char[] password = passwordField.getPassword();

        try {
            InputValidator.validatePassword(password);
        } catch (CryptoAppException ex) {
            Arrays.fill(password, '\0');
            showError(ex.getMessage());
            return;
        }

        runInBackground("Encrypting file...", "Encrypt", input.getFileName().toString(), () -> {
            Path result = fileService.encryptFile(input, output, password);
            return "File encrypted to: " + result.getFileName();
        }, password);
    }

    private void onDecryptFile(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose an encrypted (.enc) file to decrypt");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        Path input = chooser.getSelectedFile().toPath();
        String baseName = input.getFileName().toString();
        String outName = baseName.endsWith(".enc")
                ? baseName.substring(0, baseName.length() - 4) + ".dec"
                : baseName + ".dec";
        Path output = input.resolveSibling(outName);
        char[] password = passwordField.getPassword();

        try {
            InputValidator.validatePassword(password);
        } catch (CryptoAppException ex) {
            Arrays.fill(password, '\0');
            showError(ex.getMessage());
            return;
        }

        runInBackground("Decrypting file...", "Decrypt", input.getFileName().toString(), () -> {
            Path result = fileService.decryptFile(input, output, password);
            return "File decrypted to: " + result.getFileName();
        }, password);
    }

    /** Runs a file task off the EDT so large files never freeze the GUI. */
    private void runInBackground(String startMessage, String action, String fileName, FileTask task, char[] password) {
        setStatus(startMessage);
        setInteractionEnabled(false);
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws CryptoAppException {
                return task.run();
            }

            @Override
            protected void done() {
                setInteractionEnabled(true);
                Arrays.fill(password, '\0');
                try {
                    String message = get();
                    setStatus(message);
                    activityLogPanel.logEntry(action, "File", fileName, true);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    showError(cause.getMessage());
                    activityLogPanel.logEntry(action, "File", fileName + " -- " + cause.getMessage(), false);
                }
            }
        };
        worker.execute();
    }

    @FunctionalInterface
    private interface FileTask {
        String run() throws CryptoAppException;
    }

    private void setInteractionEnabled(boolean enabled) {
        for (Component c : getContentPane().getComponents()) {
            setEnabledDeep(c, enabled);
        }
    }

    private void setEnabledDeep(Component c, boolean enabled) {
        c.setEnabled(enabled);
        if (c instanceof Container container) {
            for (Component child : container.getComponents()) {
                setEnabledDeep(child, enabled);
            }
        }
    }

    // -----------------------------------------------------------------
    // Small helpers
    // -----------------------------------------------------------------

    private void copyToClipboard(String text) {
        Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(text), null);
        setStatus("Output copied to clipboard.");
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void showError(String message) {
        setStatus("Error: " + message);
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
