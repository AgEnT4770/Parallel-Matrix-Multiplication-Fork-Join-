package matrixmulitiablication;

import java.util.concurrent.RecursiveAction;

/**
 * Fork/Join task for multiplying a sub-range of matrix rows (Row-Based Decomposition).
 * Extends RecursiveAction because it updates the result array directly and does not return a value.
 */
public class MatrixTask extends RecursiveAction {

    // The minimum number of rows at which the calculation switches to sequential multiplication.
    private static final int THRESHOLD = 128;

    private final Matrix matA;
    private final Matrix matB;
    private final int[][] resultData;
    private final int startRow; // Inclusive start row
    private final int endRow;   // Exclusive end row

    public MatrixTask(Matrix matA, Matrix matB, int[][] resultData, int startRow, int endRow) {
        this.matA = matA;
        this.matB = matB;
        this.resultData = resultData;
        this.startRow = startRow;
        this.endRow = endRow;
    }

    @Override
    protected void compute() {
        int rowsToCompute = endRow - startRow;

        // Base Case: If the number of rows is less than or equal to the Threshold
        if (rowsToCompute <= THRESHOLD) {
            sequentialMultiply();
        } else {
            // Recursive Case: Split the task into two sub-tasks
            int middleRow = startRow + (rowsToCompute / 2);

            MatrixTask task1 = new MatrixTask(matA, matB, resultData, startRow, middleRow);
            MatrixTask task2 = new MatrixTask(matA, matB, resultData, middleRow, endRow);

            // Execute the tasks in parallel and wait for their completion
            invokeAll(task1, task2);
        }
    }

    /**
     * Performs sequential calculation for the specified row range and stores the result in resultData.
     */
    private void sequentialMultiply() {
        int colsA = matA.getColCount(); // Common/Inner dimension
        int colsB = matB.getColCount();

        for (int i = startRow; i < endRow; i++) { // Rows to be computed
            for (int j = 0; j < colsB; j++) {
                int sum = 0;
                for (int k = 0; k < colsA; k++) {
                    sum += matA.getElement(i, k) * matB.getElement(k, j);
                }
                resultData[i][j] = sum;
            }
        }
    }
}