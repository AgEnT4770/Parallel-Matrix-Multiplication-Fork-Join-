package matrixmulitiablication;

import java.util.concurrent.RecursiveAction;

public class BlockBasedMatrixTask extends RecursiveAction {

    // Threshold for the smallest block size to be calculated sequentially
    private static final int THRESHOLD = 32;

    private final Matrix matA;
    private final Matrix matB;
    private final int[][] resultData;

    // Range for the resulting block C[r1..r2][c1..c2]
    private final int r1, r2;
    private final int c1, c2;
    // Shared dimension range (k1 to k2)
    private final int k1, k2;

    public BlockBasedMatrixTask(Matrix matA, Matrix matB, int[][] resultData,
                                int r1, int r2, int c1, int c2, int k1, int k2) {
        this.matA = matA;
        this.matB = matB;
        this.resultData = resultData;
        this.r1 = r1; this.r2 = r2;
        this.c1 = c1; this.c2 = c2;
        this.k1 = k1; this.k2 = k2;
    }

    @Override
    protected void compute() {
        int rows = r2 - r1;
        int cols = c2 - c1;

        // Base Case: If the block is small enough, calculate sequentially
        if (rows <= THRESHOLD && cols <= THRESHOLD) {
            sequentialMultiply();
            return;
        }

        // Recursive Case: Prioritize splitting the larger dimension (rows or columns)

        if (rows >= cols && rows > THRESHOLD) {
            // Split by rows
            int rm = r1 + rows / 2;
            invokeAll(new BlockBasedMatrixTask(matA, matB, resultData, r1, rm, c1, c2, k1, k2),
                    new BlockBasedMatrixTask(matA, matB, resultData, rm, r2, c1, c2, k1, k2));
        } else if (cols > THRESHOLD) {
            // Split by columns
            int cm = c1 + cols / 2;
            invokeAll(new BlockBasedMatrixTask(matA, matB, resultData, r1, r2, c1, cm, k1, k2),
                    new BlockBasedMatrixTask(matA, matB, resultData, r1, r2, cm, c2, k1, k2));
        } else {
            // If unable to split further (dimension is large) then we calculate sequentially
            sequentialMultiply();
        }
    }

    /**
     * Performs sequential multiplication for the specified block C[r1..r2][c1..c2].
     */
    private void sequentialMultiply() {
        for (int i = r1; i < r2; i++) {
            for (int j = c1; j < c2; j++) {
                int sum = 0;
                for (int k = k1; k < k2; k++) {
                    sum += matA.getElement(i, k) * matB.getElement(k, j);
                }
                resultData[i][j] += sum; // Note: using += for potential partial results if shared dim was split
            }
        }
    }
}