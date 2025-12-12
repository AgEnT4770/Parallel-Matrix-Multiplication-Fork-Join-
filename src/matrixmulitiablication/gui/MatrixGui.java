package matrixmulitiablication.gui;

import matrixmulitiablication.*;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;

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
        JMenuItem runBenchmark = new JMenuItem("Run Full Benchmark");
        runBenchmark.setToolTipText("Run the same multi-size benchmark from MatrixBenchmark and stream output to the log");
        runBenchmark.addActionListener(e -> onRunFullBenchmark());
        file.add(runBenchmark);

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

    private void onRunFullBenchmark() {
        // Ask for confirmation because this may take a long time
        int ans = JOptionPane.showConfirmDialog(this, "Run full benchmark (multiple sizes, may take several minutes)?", "Run Benchmark", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) return;

        // Clear log and disable controls while running
        logPanel.clear();
        controlPanel.setRunning(true);

        BenchmarkWorker bw = new BenchmarkWorker(logPanel, controlPanel);
        bw.execute();
    }

    // SwingWorker that redirects System.out/err to the LogPanel while running MatrixBenchmark.main
    private static class BenchmarkWorker extends SwingWorker<Void, String> {
        private final LogPanel logPanel;
        private final ControlPanel controlPanel;

        BenchmarkWorker(LogPanel logPanel, ControlPanel controlPanel) {
            this.logPanel = logPanel;
            this.controlPanel = controlPanel;
        }

        @Override
        protected Void doInBackground() {
            final PrintStream originalOut = System.out;
            final PrintStream originalErr = System.err;

            // OutputStream that publishes complete lines to the SwingWorker process() via publish()
            OutputStream os = new OutputStream() {
                private final StringBuilder buf = new StringBuilder();

                @Override
                public void write(int b) throws IOException {
                    char ch = (char) b;
                    buf.append(ch);
                    if (ch == '\n') {
                        String line = buf.toString();
                        buf.setLength(0);
                        publish(line.replaceAll("\r?\n$", ""));
                    }
                }

                @Override
                public void write(byte[] b, int off, int len) throws IOException {
                    String s = new String(b, off, len);
                    for (int i = 0; i < s.length(); i++) {
                        char ch = s.charAt(i);
                        buf.append(ch);
                        if (ch == '\n') {
                            String line = buf.toString();
                            buf.setLength(0);
                            publish(line.replaceAll("\r?\n$", ""));
                        }
                    }
                }

                @Override
                public void flush() throws IOException {
                    if (buf.length() > 0) {
                        publish(buf.toString());
                        buf.setLength(0);
                    }
                }

                @Override
                public void close() throws IOException {
                    flush();
                }
            };

            PrintStream ps = new PrintStream(os, true);

            try {
                System.setOut(ps);
                System.setErr(ps);

                // Call the console benchmark main (it prints to System.out)
                try {
                    MatrixBenchmark.main(new String[0]);
                } catch (Throwable t) {
                    publish("Benchmark execution error: " + t.toString());
                }

                // flush any remaining buffered output
                try { os.flush(); } catch (IOException ignored) {}
                publish("--- Benchmark finished ---");

            } finally {
                // restore streams on exit
                System.setOut(originalOut);
                System.setErr(originalErr);
                try { os.close(); } catch (IOException ignored) {}
            }

            return null;
        }

        @Override
        protected void process(List<String> chunks) {
            for (String s : chunks) {
                if (s == null) continue;
                // send each line to the log panel
                logPanel.log(s);
            }
        }

        @Override
        protected void done() {
            controlPanel.setRunning(false);
            logPanel.log("Full benchmark task completed.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MatrixGui g = new MatrixGui();
            g.setVisible(true);
        });
    }
}
