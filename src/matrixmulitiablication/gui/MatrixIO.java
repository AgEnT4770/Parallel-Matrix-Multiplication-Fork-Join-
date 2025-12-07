package matrixmulitiablication.gui;

import matrixmulitiablication.Matrix;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Small CSV I/O helper for Matrix objects.
 */
public class MatrixIO {

    public static void saveMatrixToCsv(Matrix m, File f) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(f))) {
            int rows = m.getRowCount();
            int cols = m.getColCount();
            for (int i = 0; i < rows; i++) {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < cols; j++) {
                    if (j > 0) sb.append(',');
                    sb.append(m.getElement(i, j));
                }
                w.write(sb.toString());
                w.newLine();
            }
        }
    }

    public static int[][] loadMatrixFromCsv(File f) throws IOException {
        List<int[]> rows = new ArrayList<>();
        int expectedCols = -1;
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (expectedCols == -1) expectedCols = parts.length;
                if (parts.length != expectedCols) {
                    throw new IOException("Inconsistent column count in CSV");
                }
                int[] row = new int[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    String p = parts[i].trim();
                    if (p.isEmpty()) row[i] = 0;
                    else row[i] = Integer.parseInt(p);
                }
                rows.add(row);
            }
        }
        if (rows.isEmpty()) return new int[0][0];
        int[][] out = new int[rows.size()][expectedCols];
        for (int i = 0; i < rows.size(); i++) out[i] = rows.get(i);
        return out;
    }
}

