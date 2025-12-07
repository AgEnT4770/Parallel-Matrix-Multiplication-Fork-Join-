package matrixmulitiablication;

import java.util.concurrent.ForkJoinPool;

public class ForkJoinBlockMatrix implements interfaceMatrix {

    private static final ForkJoinPool pool = ForkJoinPool.commonPool();

    @Override
    public Matrix matrixMultiply(Matrix matA, Matrix matB) {
        if (matA.getColCount() != matB.getRowCount()) {
            System.out.println("ERROR: Cannot multiply!");
            return null;
        }

        int rowsA = matA.getRowCount();
        int colsB = matB.getColCount();
        int sharedDim = matA.getColCount();
        int[][] matCData = new int[rowsA][colsB];

        // Create the main Block-Based task
        BlockBasedMatrixTask mainTask = new BlockBasedMatrixTask(
                matA, matB, matCData,
                0, rowsA, // R1, R2
                0, colsB, // C1, C2
                0, sharedDim // K1, K2
        );

        pool.invoke(mainTask);

        return new Matrix(matCData);
    }
}