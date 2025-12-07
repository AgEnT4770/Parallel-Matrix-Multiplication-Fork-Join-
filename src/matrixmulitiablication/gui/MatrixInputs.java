package matrixmulitiablication.gui;

import matrixmulitiablication.Matrix;

import java.util.Random;

/**
 * Simple holder for requested matrix sizes and a factory to create random matrices.
 */
public class MatrixInputs {
    public final int rowsA, colsA, rowsB, colsB;

    public MatrixInputs(int rowsA, int colsA, int rowsB, int colsB) {
        this.rowsA = rowsA; this.colsA = colsA; this.rowsB = rowsB; this.colsB = colsB;
    }

    public Matrix createMatrixA() {
        int[][] data = new int[rowsA][colsA];
        Random r = new Random();
        for (int i = 0; i < rowsA; i++) for (int j = 0; j < colsA; j++) data[i][j] = r.nextInt(10);
        return new Matrix(data);
    }

    public Matrix createMatrixB() {
        int[][] data = new int[rowsB][colsB];
        Random r = new Random();
        for (int i = 0; i < rowsB; i++) for (int j = 0; j < colsB; j++) data[i][j] = r.nextInt(10);
        return new Matrix(data);
    }
}

