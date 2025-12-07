package matrixmulitiablication.gui;

import matrixmulitiablication.Matrix;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ResultsPanel extends JPanel {

    private final JTable table;
    private final DefaultTableModel model;
    private final JLabel infoLabel;

    // Max preview limits - show full matrix when smaller than these thresholds
    private static final int MAX_PREVIEW_ROWS = 200;
    private static final int MAX_PREVIEW_COLS = 50; // increased from 20 to 50 so 24x24 shows all columns

    public ResultsPanel() {
        setLayout(new BorderLayout());
        model = new DefaultTableModel();
        table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane sp = new JScrollPane(table);
        infoLabel = new JLabel("No results.");
        add(sp, BorderLayout.CENTER);
        add(infoLabel, BorderLayout.SOUTH);
    }

    public void showResult(Matrix m, long elapsedMs) {
        SwingUtilities.invokeLater(() -> {
            int rows = m.getRowCount();
            int cols = m.getColCount();
            model.setRowCount(0);
            model.setColumnCount(0);

            // Determine how many columns to show in preview. Show full matrix when it's small.
            int maxC = Math.min(cols, MAX_PREVIEW_COLS);
            // For very small matrices, show all columns
            if (cols <= MAX_PREVIEW_COLS) maxC = cols;

            Object[] colNames = new Object[maxC];
            for (int c = 0; c < maxC; c++) colNames[c] = "C" + c;
            model.setColumnIdentifiers(colNames);

            int maxR = Math.min(rows, MAX_PREVIEW_ROWS);
            for (int r = 0; r < maxR; r++) {
                Object[] row = new Object[maxC];
                for (int c = 0; c < maxC; c++) row[c] = m.getElement(r, c);
                model.addRow(row);
            }

            // Adjust column widths to fit content a bit
            for (int c = 0; c < maxC; c++) {
                table.getColumnModel().getColumn(c).setPreferredWidth(60);
            }

            String note = (rows > MAX_PREVIEW_ROWS || cols > MAX_PREVIEW_COLS) ? "(preview shown)" : "(full result)";
            infoLabel.setText(String.format("Result: %dx%d, time=%d ms %s", rows, cols, elapsedMs, note));
        });
    }

    public void clear() {
        SwingUtilities.invokeLater(() -> {
            model.setRowCount(0);
            model.setColumnCount(0);
            infoLabel.setText("No results.");
        });
    }
}
