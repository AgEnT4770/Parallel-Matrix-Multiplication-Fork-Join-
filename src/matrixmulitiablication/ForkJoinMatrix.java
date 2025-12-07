package matrixmulitiablication;

import java.util.concurrent.ForkJoinPool;

/**
 * Implements matrix multiplication using the Java Fork/Join framework.
 * Meets the requirement: ForkJoinMatrixMultiplier implements interfaceMatrix.
 */
public class ForkJoinMatrix implements interfaceMatrix {

    // Use the common ForkJoinPool instance.
    private static final ForkJoinPool pool = ForkJoinPool.commonPool();

    @Override
    public Matrix matrixMultiply(Matrix matA, Matrix matB) {

        // Small ass validation
        if (matA.getColCount() != matB.getRowCount()) {
            System.err.println("ERROR: Cannot multiply! Columns of A (" + matA.getColCount() +
                    ") must equal Rows of B (" + matB.getRowCount() + ").");
            return null;
        }

        int rowsC = matA.getRowCount();
        int colsC = matB.getColCount();
        int[][] matCData = new int[rowsC][colsC];

        // Create the main task covering all rows (from 0 to rowsC)
        MatrixTask mainTask = new MatrixTask(matA, matB, matCData, 0, rowsC);

        // Execute the task and wait for its completion in the pool
        pool.invoke(mainTask);

        return new Matrix(matCData);
    }
}