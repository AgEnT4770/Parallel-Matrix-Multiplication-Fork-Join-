package matrixmulitiablication.gui;

import matrixmulitiablication.*;

import javax.swing.*;
import java.awt.*;

/**
 * Main GUI frame for the Matrix Multiplication project.
 * Provides controls to create random matrices, choose multiplier, run multiplication,
 * and display results and logs. This is a minimal, professional starting UI.
 */
public class MatrixGui extends JFrame {

    private final ControlPanel controlPanel;
    private final ResultsPanel resultsPanel;
    private final LogPanel logPanel;

    private MatrixWorker currentWorker;

    public MatrixGui() {
        super("Matrix Multiplication — Parallel vs Sequential");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        controlPanel = new ControlPanel();
        resultsPanel = new ResultsPanel();
        logPanel = new LogPanel();

        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, (Component) resultsPanel, (Component) logPanel);
        rightSplit.setResizeWeight(0.8);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, (Component) controlPanel, rightSplit);
        mainSplit.setResizeWeight(0.3);

        getContentPane().add(mainSplit, BorderLayout.CENTER);

        controlPanel.addRunListener(e -> onStart());
        controlPanel.addCancelListener(e -> onCancel());

        // Simple menu
        setJMenuBar(createMenuBar());
    }

    private JMenuBar createMenuBar() {
        JMenuBar mb = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        file.add(exit);
        mb.add(file);
        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Matrix Multiplication GUI\nAuthor: Adham Ali, Ahmed Sameh, Faisal Khattab, Ghaida'a AlTayeb, Hana'a Babakr, Noha AlSadek\nUses Fork/Join and Sequential implementations."));
        help.add(about);
        mb.add(help);
        return mb;
    }

    private void onStart() {
        // Validate inputs and create matrices
        try {
            matrixmulitiablication.Matrix matA = controlPanel.getMatrixA();
            matrixmulitiablication.Matrix matB = controlPanel.getMatrixB();

            if (matA.getColCount() != matB.getRowCount()) {
                JOptionPane.showMessageDialog(this, "Matrix dimension mismatch: A.cols must equal B.rows",
                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }

            matrixmulitiablication.interfaceMatrix multiplier = controlPanel.getSelectedMultiplier();

            // disable controls while running
            controlPanel.setRunning(true);
            resultsPanel.clear();
            logPanel.clear();

            currentWorker = new MatrixWorker(matA, matB, multiplier, logPanel, resultsPanel, controlPanel);
            currentWorker.execute();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            logPanel.log("Error starting computation: " + ex.toString());
            controlPanel.setRunning(false);
        }
    }

    private void onCancel() {
        if (currentWorker != null && !currentWorker.isDone()) {
            currentWorker.cancel(true);
            logPanel.log("Cancellation requested.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MatrixGui g = new MatrixGui();
            g.setVisible(true);
        });
    }
}
