package matrixmulitiablication.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Random;

/**
 * Modal dialog that allows editing an integer matrix. Returns int[][] result via getResult().
 */
public class MatrixEditorDialog extends JDialog {

    private final DefaultTableModel model;
    private final JTable table;
    private int[][] result = null;

    public MatrixEditorDialog(Frame owner, String title, int rows, int cols, int[][] existing) {
        super(owner, title, true);
        setSize(600, 400);
        setLocationRelativeTo(owner);

        model = new DefaultTableModel();
        table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        // Ensure spinner max >= initial value to avoid IllegalArgumentException
        int defaultMaxRows = Math.max(200, rows);
        int defaultMaxCols = Math.max(200, cols);
        int initRows = Math.max(1, Math.min(rows, defaultMaxRows));
        int initCols = Math.max(1, Math.min(cols, defaultMaxCols));
        SpinnerNumberModel rs = new SpinnerNumberModel(initRows, 1, defaultMaxRows, 1);
        SpinnerNumberModel cs = new SpinnerNumberModel(initCols, 1, defaultMaxCols, 1);
        JSpinner spRows = new JSpinner(rs);
        JSpinner spCols = new JSpinner(cs);
        JButton btnApplySize = new JButton("Apply Size");
        JButton btnFillRandom = new JButton("Fill Random");
        top.add(new JLabel("Rows:")); top.add(spRows);
        top.add(new JLabel("Cols:")); top.add(spCols);
        top.add(btnApplySize); top.add(btnFillRandom);

        JScrollPane sc = new JScrollPane(table);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
        bottom.add(ok); bottom.add(cancel);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(sc, BorderLayout.CENTER);
        getContentPane().add(bottom, BorderLayout.SOUTH);

        // initialize model
        applySizeToModel(initRows, initCols, existing);

        btnApplySize.addActionListener((ActionEvent e) -> {
            int r = (Integer) spRows.getValue();
            int c = (Integer) spCols.getValue();
            applySizeToModel(r, c, null);
        });

        btnFillRandom.addActionListener((ActionEvent e) -> {
            Random rnd = new Random();
            int r = model.getRowCount();
            int c = model.getColumnCount();
            for (int i = 0; i < r; i++) {
                for (int j = 0; j < c; j++) {
                    model.setValueAt(rnd.nextInt(10), i, j);
                }
            }
        });

        ok.addActionListener((ActionEvent e) -> {
            try {
                int r = model.getRowCount();
                int c = model.getColumnCount();
                int[][] out = new int[r][c];
                for (int i = 0; i < r; i++) {
                    for (int j = 0; j < c; j++) {
                        Object val = model.getValueAt(i, j);
                        if (val instanceof Number) out[i][j] = ((Number) val).intValue();
                        else if (val != null) out[i][j] = Integer.parseInt(val.toString().trim());
                        else out[i][j] = 0;
                    }
                }
                result = out;
                setVisible(false);
                dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please ensure all cells contain integers.", "Input error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancel.addActionListener((ActionEvent e) -> {
            result = null;
            setVisible(false);
            dispose();
        });
    }

    private void applySizeToModel(int rows, int cols, int[][] existing) {
        // setup column identifiers
        Object[] colNames = new Object[cols];
        for (int j = 0; j < cols; j++) colNames[j] = "C" + j;
        model.setDataVector(new Object[0][cols], colNames);
        // add rows
        for (int i = 0; i < rows; i++) {
            Object[] row = new Object[cols];
            for (int j = 0; j < cols; j++) {
                int v = 0;
                if (existing != null) {
                    if (i < existing.length && j < existing[0].length) v = existing[i][j];
                }
                row[j] = v;
            }
            model.addRow(row);
        }
    }

    public int[][] getResult() {
        return result;
    }
}
