// java
package matrixmulitiablication.gui;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;

public class LogPanel extends JPanel {

    private final JTextArea logArea;

    private static final DecimalFormat DF = new DecimalFormat("0.00");

    public LogPanel() {
        super(new BorderLayout());
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(logArea);
        add(scroll, BorderLayout.CENTER);
        setPreferredSize(new Dimension(400, 150));
    }

    public void log(String msg) {
        if (msg == null) return;
        SwingUtilities.invokeLater(() -> {
            logArea.append(msg + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    public void clear() {
        SwingUtilities.invokeLater(() -> logArea.setText(""));
    }

    /**
     * Log benchmark summary: sequential time, parallel time, speedup and comparison.
     * @param sequentialMs time in milliseconds for sequential implementation
     * @param parallelMs time in milliseconds for parallel implementation
     */
    public void logBenchmark(long sequentialMs, long parallelMs) {
        SwingUtilities.invokeLater(() -> {
            logArea.append("=== Benchmark Results ===\n");
            logArea.append("Sequential: " + formatTime(sequentialMs) + " ms\n");
            logArea.append("Parallel:   " + formatTime(parallelMs) + " ms\n");

            if (sequentialMs <= 0 || parallelMs <= 0) {
                logArea.append("Speedup: N/A (invalid timing values)\n");
            } else {
                double speedup = (double) sequentialMs / (double) parallelMs;
                String speedupStr = DF.format(speedup) + "x";
                double percent = ((double) sequentialMs - parallelMs) / sequentialMs * 100.0;
                String percentStr = DF.format(Math.abs(percent)) + "%";

                logArea.append("Speedup: " + speedupStr + "\n");

                if (speedup > 1.0) {
                    logArea.append("Comparison: Parallel is " + speedupStr + " faster (" + percentStr + " faster than sequential)\n");
                } else if (speedup < 1.0) {
                    double slowerBy = 1.0 / speedup;
                    String slowerStr = DF.format(slowerBy) + "x";
                    logArea.append("Comparison: Parallel is slower. Sequential is " + slowerStr + " faster (" + percentStr + " faster than parallel)\n");
                } else {
                    logArea.append("Comparison: No speedup (parallel == sequential)\n");
                }
            }

            logArea.append("=========================\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private String formatTime(long ms) {
        return String.valueOf(ms);
    }
}
