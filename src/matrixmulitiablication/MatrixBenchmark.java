package matrixmulitiablication;

import java.util.Random;


public class MatrixBenchmark {

    // Minimum size to test
    private static final int START_SIZE = 64;
    // Maximum size to test
    private static final int MAX_SIZE = 1024;
    // Number of times each test will run to calculate the average time
    private static final int NUM_RUNS = 5;

    /**
     * Creates a square matrix (N x N) filled with small random integers.
     * @param size The number of rows and columns (N).
     * @return A new Matrix object.
     */
    private static Matrix createRandomMatrix(int size) {
        Random rand = new Random();
        int[][] data = new int[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                data[i][j] = rand.nextInt(10);  //  10 <-- Filling the matrix with numbers from 0 to 9
            }
        }
        return new Matrix(data);
    }

    public static void main(String[] args) {

        System.out.println("Testing from size " + START_SIZE + " up to " + MAX_SIZE + ". Each size will be tested " + NUM_RUNS + " times.");

        // Loop starting from START_SIZE and double the size (N *= 2) until MAX_SIZE is reached.
        for (int size = START_SIZE; size <= MAX_SIZE; size *= 2) {

            System.out.println("\n=====================================");
            System.out.println("TESTING SIZE: " + size + " x " + size);
            System.out.println("=====================================");

            // 1. Generate the N x N matrices
            Matrix matA = createRandomMatrix(size);
            Matrix matB = createRandomMatrix(size);

            // 2. Benchmark Sequential Multiplication
            long avgTimeSeq = benchmarkSingleMethod(new MatrixMultiSequnece(), matA, matB, "1. Sequential");

            // 3. Benchmark Fork/Join (Row-Based) Multiplication
            long avgTimeFJRow = benchmarkSingleMethod(new ForkJoinMatrix(), matA, matB, "2. FJ (Row-Based)");

            // 4. Benchmark Fork/Join (Block-Based) Multiplication
            long avgTimeFJBlock = benchmarkSingleMethod(new ForkJoinBlockMatrix(), matA, matB, "3. FJ (Block-Based)");

            // 5. Final Comparison and Speedup Calculation
            System.out.println("\n--- Comparison Summary ---");
            System.out.println("Sequential Avg Time:       " + avgTimeSeq + " ms");
            System.out.println("FJ (Row-Based) Avg Time:   " + avgTimeFJRow + " ms");
            System.out.println("FJ (Block-Based) Avg Time: " + avgTimeFJBlock + " ms");

            // ----------------------------------------
            // Speedup Calculation (Row-Based vs Sequential)
            // ----------------------------------------
            if (avgTimeFJRow > 0) {
                double speedupRow = (double) avgTimeSeq / avgTimeFJRow;
                System.out.printf("Speedup (Seq/Row-Based):   %.2fx\n", speedupRow);
            } else {
                System.out.println("Speedup (Row-Based): N/A (Time is 0 ms)");
            }

            // ----------------------------------------
            // Speedup Calculation (Block-Based vs Sequential)
            // ----------------------------------------
            if (avgTimeFJBlock > 0) {
                double speedupBlock = (double) avgTimeSeq / avgTimeFJBlock;
                System.out.printf("Speedup (Seq/Block-Based): %.2fx\n", speedupBlock);
            } else {
                System.out.println("Speedup (Block-Based): N/A (Time is 0 ms)");
            }
        }
    }


    private static long benchmarkSingleMethod(interfaceMatrix multiplier, Matrix matA, Matrix matB, String name) {
        long totalTime = 0;
        System.out.print("Running " + name + " (" + NUM_RUNS + " runs)...");

        for(int run = 0; run < NUM_RUNS; run++){
            long startTime = System.currentTimeMillis();
            // Note: We ignore the result of the multiplication here as we only measure time.
            multiplier.matrixMultiply(matA, matB);
            long endTime = System.currentTimeMillis();
            totalTime += (endTime - startTime);
            System.out.print(".");
        }
        long avgTime = totalTime / NUM_RUNS;
        System.out.println(" Done.");
        return avgTime;
    }
}