package matrixmulitiablication.gui;

import matrixmulitiablication.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Controls for selecting matrix sizes, randomizing matrices, and choosing multiplier.
 */
public class ControlPanel extends JPanel {

    private final JSpinner rowsA;
    private final JSpinner colsA;
    private final JSpinner rowsB;
    private final JSpinner colsB;

    private final JButton btnRun;
    private final JButton btnCancel;
    private final JButton btnRandomize;
    private final JButton btnEdit;
    private final JButton btnSave;
    private final JButton btnLoad;
    private final JButton btnClear;

    private final JRadioButton rbSeq;
    private final JRadioButton rbForkRows;
    private final JRadioButton rbForkBlocks;

    // optional user-provided matrices (edited)
    private int[][] userMatA = null;
    private int[][] userMatB = null;

    public ControlPanel() {
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4,4,4,4);

        rowsA = new JSpinner(new SpinnerNumberModel(0, 0, 2048, 1));
        colsA = new JSpinner(new SpinnerNumberModel(0, 0, 2048, 1));
        rowsB = new JSpinner(new SpinnerNumberModel(0, 0, 2048, 1));
        colsB = new JSpinner(new SpinnerNumberModel(0, 0, 2048, 1));

        int y = 0;
        c.gridx = 0; c.gridy = y; form.add(new JLabel("Matrix A Rows"), c);
        c.gridx = 1; form.add(rowsA, c);
        y++;
        c.gridx = 0; c.gridy = y; form.add(new JLabel("Matrix A Cols"), c);
        c.gridx = 1; form.add(colsA, c);
        y++;
        c.gridx = 0; c.gridy = y; form.add(new JLabel("Matrix B Rows"), c);
        c.gridx = 1; form.add(rowsB, c);
        y++;
        c.gridx = 0; c.gridy = y; form.add(new JLabel("Matrix B Cols"), c);
        c.gridx = 1; form.add(colsB, c);

        // Multiplier selection
        JPanel multPanel = new JPanel(new GridLayout(0,1));
        multPanel.setBorder(BorderFactory.createTitledBorder("Multiplier"));
        rbSeq = new JRadioButton("Sequential");
        rbForkRows = new JRadioButton("ForkJoin (rows)");
        rbForkBlocks = new JRadioButton("ForkJoin (blocks)");
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbSeq); bg.add(rbForkRows); bg.add(rbForkBlocks);
        rbForkBlocks.setSelected(true);
        multPanel.add(rbSeq); multPanel.add(rbForkRows); multPanel.add(rbForkBlocks);

        // Buttons
        // Arrange buttons as vertical pairs: each small panel stacks up to two buttons.
        btnRun = new JButton("Start");
        btnCancel = new JButton("Cancel");
        btnRandomize = new JButton("Randomize Matrices");
        btnEdit = new JButton("Edit Matrices");
        btnSave = new JButton("Save...");
        btnLoad = new JButton("Load...");
        btnClear = new JButton("Clear Edits");

        // Use FlowLayout so columns pack to preferred width (minimal gaps)
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setBorder(BorderFactory.createTitledBorder("Actions"));

        // helper to create a vertical panel that stacks components and centers them
        java.util.function.Consumer<JComponent[]> addVerticalPanel = (components) -> {
            JPanel p = new JPanel();
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            p.setOpaque(false);
            for (int i = 0; i < components.length; i++) {
                components[i].setAlignmentX(Component.CENTER_ALIGNMENT);
                p.add(components[i]);
                if (i < components.length - 1) p.add(Box.createVerticalStrut(6));
            }
            p.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
            buttons.add(p);
        };

        // Visual tweaks: uniform button size (smaller to pack columns tighter), tooltips, icons
        Dimension btnSize = new Dimension(120, 28);
        btnRun.setPreferredSize(btnSize);
        btnCancel.setPreferredSize(btnSize);
        btnRandomize.setPreferredSize(btnSize);
        btnEdit.setPreferredSize(btnSize);
        btnSave.setPreferredSize(btnSize);
        btnLoad.setPreferredSize(btnSize);
        btnClear.setPreferredSize(btnSize);

        btnRun.setToolTipText("Start matrix multiplication with the selected multiplier");
        btnCancel.setToolTipText("Request cancellation of the running job");
        btnRandomize.setToolTipText("Pick a preset size for both matrices");
        btnEdit.setToolTipText("Open the matrix editor to modify values manually");
        btnSave.setToolTipText("Save the chosen matrix to a CSV file");
        btnLoad.setToolTipText("Load a matrix from a CSV file");
        btnClear.setToolTipText("Clear edited matrices and revert to generated ones");

        // small colored dot icons created at runtime
        btnRun.setIcon(createColorIcon(Color.GREEN.darker(), 12));
        btnCancel.setIcon(createColorIcon(Color.RED.darker(), 12));
        btnRandomize.setIcon(createColorIcon(new Color(102,51,153), 12)); // purple
        btnEdit.setIcon(createColorIcon(Color.GRAY, 12));
        btnSave.setIcon(createColorIcon(new Color(30,144,255), 12)); // dodger blue
        btnLoad.setIcon(createColorIcon(new Color(255,140,0), 12)); // dark orange
        btnClear.setIcon(createColorIcon(Color.BLACK, 12));

        // Further visual polish: prevent buttons from stretching, center them in their vertical panels,
        // use hand cursor and mnemonics for accessibility.
        JButton[] allButtons = {btnRun, btnCancel, btnRandomize, btnEdit, btnSave, btnLoad, btnClear};
        for (JButton b : allButtons) {
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setMaximumSize(b.getPreferredSize());
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setMargin(new Insets(4,10,4,10));
        }

        // Keyboard mnemonics (Alt+Key)
        btnRun.setMnemonic('S');      // Alt+S = Start
        btnCancel.setMnemonic('C');   // Alt+C = Cancel
        btnRandomize.setMnemonic('R');
        btnEdit.setMnemonic('E');
        btnSave.setMnemonic('V');     // Alt+V = saVe
        btnLoad.setMnemonic('L');     // Alt+L = Load
        btnClear.setMnemonic('D');    // Alt+D = Clear

        // Add padding around the control panel for nicer layout
        this.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        // Pair 1: Start / Cancel
        addVerticalPanel.accept(new JComponent[]{btnRun, btnCancel});
        // Pair 2: Randomize / Edit
        addVerticalPanel.accept(new JComponent[]{btnRandomize, btnEdit});
        // Pair 3: Save / Load
        addVerticalPanel.accept(new JComponent[]{btnSave, btnLoad});
        // Pair 4: Clear (single button, centered vertically)
        addVerticalPanel.accept(new JComponent[]{btnClear});

        add(form, BorderLayout.NORTH);
        add(multPanel, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        // Default actions
        btnRandomize.addActionListener(e -> randomizeSizes());
        btnEdit.addActionListener(e -> onEditMatrices());
        btnSave.addActionListener(e -> onSaveMatrix());
        btnLoad.addActionListener(e -> onLoadMatrix());
        btnClear.addActionListener(e -> onClearEdited());
    }

    // Create a small circular colored icon to visually identify actions
    private static ImageIcon createColorIcon(Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(color);
        g.fillOval(0, 0, size - 1, size - 1);
        g.setColor(color.darker());
        g.drawOval(0, 0, size - 1, size - 1);
        g.dispose();
        return new ImageIcon(img);
    }

    private void randomizeSizes() {
        // pick a random preset
        int[] presets = {64, 128, 256, 512};
        int pick = presets[(int)(Math.random()*presets.length)];
        rowsA.setValue(pick);
        colsA.setValue(pick);
        rowsB.setValue(pick);
        colsB.setValue(pick);
        // clear any user matrices because size changed
        userMatA = null; userMatB = null;
    }

    private void onEditMatrices() {
        // ask which matrix to edit
        Object[] options = {"Matrix A", "Matrix B", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, "Which matrix do you want to edit?",
                "Edit Matrices", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
        if (choice == 0) {
            int r = (Integer) rowsA.getValue();
            int c = (Integer) colsA.getValue();
            MatrixEditorDialog dlg = new MatrixEditorDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Matrix A", r, c, userMatA);
            dlg.setVisible(true);
            int[][] res = dlg.getResult();
            if (res != null) {
                userMatA = res;
                // update spinners to match (in case user resized)
                rowsA.setValue(res.length);
                colsA.setValue(res.length==0?0:res[0].length);
            }
        } else if (choice == 1) {
            int r = (Integer) rowsB.getValue();
            int c = (Integer) colsB.getValue();
            MatrixEditorDialog dlg = new MatrixEditorDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Matrix B", r, c, userMatB);
            dlg.setVisible(true);
            int[][] res = dlg.getResult();
            if (res != null) {
                userMatB = res;
                rowsB.setValue(res.length);
                colsB.setValue(res.length==0?0:res[0].length);
            }
        }
    }

    private void onSaveMatrix() {
        Object[] options = {"Matrix A", "Matrix B", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, "Which matrix do you want to save?",
                "Save Matrix", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
        if (choice == 2 || choice < 0) return;
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save matrix to CSV");
        int rv = fc.showSaveDialog(this);
        if (rv != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        try {
            matrixmulitiablication.Matrix m = (choice == 0) ? getMatrixA() : getMatrixB();
            MatrixIO.saveMatrixToCsv(m, f);
            JOptionPane.showMessageDialog(this, "Saved to " + f.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving matrix: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onLoadMatrix() {
        Object[] options = {"Matrix A", "Matrix B", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, "Which matrix do you want to load?",
                "Load Matrix", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
        if (choice == 2 || choice < 0) return;
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Load matrix from CSV");
        int rv = fc.showOpenDialog(this);
        if (rv != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        try {
            int[][] loaded = MatrixIO.loadMatrixFromCsv(f);
            if (loaded == null) throw new Exception("Loaded matrix was empty or invalid");
            if (choice == 0) {
                userMatA = loaded;
                rowsA.setValue(loaded.length);
                colsA.setValue(loaded.length==0?0:loaded[0].length);
            } else {
                userMatB = loaded;
                rowsB.setValue(loaded.length);
                colsB.setValue(loaded.length==0?0:loaded[0].length);
            }
            JOptionPane.showMessageDialog(this, "Loaded matrix from " + f.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading matrix: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onClearEdited() {
        Object[] options = {"Matrix A", "Matrix B", "Both", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, "Which edited matrix do you want to clear?",
                "Clear Edited Matrices", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
        if (choice == 3 || choice < 0) return;
        if (choice == 0) userMatA = null;
        else if (choice == 1) userMatB = null;
        else if (choice == 2) { userMatA = null; userMatB = null; }
        JOptionPane.showMessageDialog(this, "Cleared edited matrix selection(s). Future runs will use random/generated matrices.");
    }

    public MatrixInputs getMatrixInputs() {
        int rA = (Integer) rowsA.getValue();
        int cA = (Integer) colsA.getValue();
        int rB = (Integer) rowsB.getValue();
        int cB = (Integer) colsB.getValue();

        return new MatrixInputs(rA, cA, rB, cB);
    }

    public matrixmulitiablication.Matrix getMatrixA() {
        if (userMatA != null) return new matrixmulitiablication.Matrix(userMatA);
        // otherwise generate random
        MatrixInputs in = getMatrixInputs();
        return in.createMatrixA();
    }

    public matrixmulitiablication.Matrix getMatrixB() {
        if (userMatB != null) return new matrixmulitiablication.Matrix(userMatB);
        MatrixInputs in = getMatrixInputs();
        return in.createMatrixB();
    }

    public interfaceMatrix getSelectedMultiplier() {
        if (rbSeq.isSelected()) return new MatrixMultiSequnece();
        if (rbForkRows.isSelected()) return new ForkJoinMatrix();
        return new ForkJoinBlockMatrix();
    }

    public void addRunListener(ActionListener l) { btnRun.addActionListener(l); }
    public void addCancelListener(ActionListener l) { btnCancel.addActionListener(l); }

    public void setRunning(boolean running) {
        btnRun.setEnabled(!running);
        btnCancel.setEnabled(running);
        btnRandomize.setEnabled(!running);
        btnEdit.setEnabled(!running);
        btnSave.setEnabled(!running);
        btnLoad.setEnabled(!running);
        btnClear.setEnabled(!running);
        rbSeq.setEnabled(!running);
        rbForkRows.setEnabled(!running);
        rbForkBlocks.setEnabled(!running);
    }
}
