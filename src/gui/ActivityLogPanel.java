package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

/**
 * A simple in-memory "dashboard" tab that lists every encrypt/decrypt
 * operation performed in this session: timestamp, action, type,
 * a short detail (e.g. file name), and whether it succeeded.
 *
 * By design this NEVER stores passwords, plaintext, or ciphertext --
 * only operation metadata -- so it's safe to leave open or screenshot.
 * The log lives only in memory and resets when the app closes.
 */
public class ActivityLogPanel extends JPanel {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final String[] COLUMNS = {"Time", "Action", "Type", "Detail", "Status"};

    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel summaryLabel = new JLabel("0 operations this session");

    private int successCount = 0;
    private int failureCount = 0;

    public ActivityLogPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        table.setRowHeight(22);
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(60);
        table.getColumnModel().getColumn(3).setPreferredWidth(320);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);

        add(new JLabel("Session Activity Log"), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.add(summaryLabel, BorderLayout.WEST);
        JButton clearButton = new JButton("Clear Log");
        clearButton.addActionListener(e -> clear());
        footer.add(clearButton, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        JLabel note = new JLabel("Note: passwords, plaintext, and ciphertext are never recorded here.");
        note.setFont(note.getFont().deriveFont(Font.ITALIC, 11f));
        add(note, BorderLayout.PAGE_END);
    }

    /** Records one operation. Call this after every encrypt/decrypt attempt, success or failure. */
    public void logEntry(String action, String type, String detail, boolean success) {
        String time = LocalDateTime.now().format(TIME_FORMAT);
        String status = success ? "Success" : "Failed";
        model.insertRow(0, new Object[]{time, action, type, detail, status});
        if (success) successCount++; else failureCount++;
        updateSummary();
    }

    public void clear() {
        model.setRowCount(0);
        successCount = 0;
        failureCount = 0;
        updateSummary();
    }

    private void updateSummary() {
        int total = successCount + failureCount;
        summaryLabel.setText(total + " operation" + (total == 1 ? "" : "s") +
                " this session (" + successCount + " succeeded, " + failureCount + " failed)");
    }
}
