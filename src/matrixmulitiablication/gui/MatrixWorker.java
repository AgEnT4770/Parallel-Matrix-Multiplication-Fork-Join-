package matrixmulitiablication.gui;

import matrixmulitiablication.Matrix;
import matrixmulitiablication.interfaceMatrix;
import matrixmulitiablication.MatrixMultiSequnece;

import javax.swing.*;
import java.util.List;

/**
 * SwingWorker to run a matrix multiplication without blocking the EDT.
 */
public class MatrixWorker extends SwingWorker<Matrix, String> {

    private final Matrix a;
    private final Matrix b;
    private final interfaceMatrix multiplier;
    private final LogPanel logPanel;
    private final ResultsPanel resultsPanel;
    private final ControlPanel controlPanel;

    private long elapsedMs = -1;
    // store both sequential and selected (parallel) times for logging
    private long seqMs = -1;
    private long parMs = -1;

    public MatrixWorker(Matrix a, Matrix b, interfaceMatrix multiplier, LogPanel logPanel, ResultsPanel resultsPanel, ControlPanel controlPanel) {
        this.a = a;
        this.b = b;
        this.multiplier = multiplier;
        this.logPanel = logPanel;
        this.resultsPanel = resultsPanel;
        this.controlPanel = controlPanel;
    }

    @Override
    protected Matrix doInBackground() {
        publish("Starting multiplication using: " + multiplier.getClass().getSimpleName());

        // If the selected multiplier is NOT the sequential implementation, run a quick sequential baseline
        boolean selectedIsSequential = multiplier instanceof MatrixMultiSequnece;
        if (!selectedIsSequential) {
            try {
                publish("Running sequential baseline for comparison...");
                long s0 = System.nanoTime();
                // call sequential multiply for timing; don't keep the result
                new MatrixMultiSequnece().matrixMultiply(a, b);
                long s1 = System.nanoTime();
                seqMs = Math.max(1L, (s1 - s0) / 1_000_000L);
                publish("Sequential baseline completed in " + seqMs + " ms");
                // baseline is discarded (only timing used)
            } catch (Exception ex) {
                // don't fail the whole run if baseline fails; record -1 and continue
                seqMs = -1;
                publish("Sequential baseline failed: " + ex.getMessage());
            }
        }

        // Now run the selected multiplier (this is the primary result)
        long t0 = System.nanoTime();
        Matrix res = multiplier.matrixMultiply(a, b);
        long t1 = System.nanoTime();
        parMs = Math.max(1L, (t1 - t0) / 1_000_000L);
        elapsedMs = parMs;
        publish("Selected multiplier completed in " + elapsedMs + " ms");
        return res;
    }

    @Override
    protected void process(List<String> chunks) {
        for (String s : chunks) logPanel.log(s);
    }

    @Override
    protected void done() {
        controlPanel.setRunning(false);
        try {
            if (isCancelled()) {
                logPanel.log("Computation cancelled.");
                return;
            }
            Matrix result = get();
            if (result != null) {
                resultsPanel.showResult(result, elapsedMs);
                logPanel.log("Result displayed.");
            } else {
                logPanel.log("Result was null (possible dimension mismatch).");
            }

            // If we have both sequential baseline and parallel timing, log the benchmark summary
            if (seqMs > 0 && parMs > 0 && !(multiplier instanceof MatrixMultiSequnece)) {
                logPanel.logBenchmark(seqMs, parMs);
            }

        } catch (InterruptedException ex) {
            logPanel.log("Interrupted: " + ex);
        } catch (java.util.concurrent.ExecutionException ex) {
            logPanel.log("Execution error: " + ex.getCause());
        }
    }
}
