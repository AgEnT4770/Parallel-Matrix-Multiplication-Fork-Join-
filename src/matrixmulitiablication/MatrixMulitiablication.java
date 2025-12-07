package matrixmulitiablication;

import java.util.*;

public class MatrixMulitiablication {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // ---------------------------
        // Read Matrix A
        // ---------------------------
        System.out.print("Enter rows of Matrix A: ");
        int rowsA = sc.nextInt();

        System.out.print("Enter columns of Matrix A: ");
        int colsA = sc.nextInt();

        int[][] matAData = new int[rowsA][colsA];

        System.out.println("Enter elements of Matrix A:");
        for (int i = 0; i < rowsA; i++) {
            for (int j = 0; j < colsA; j++) {
                matAData[i][j] = sc.nextInt();
            }
        }

        Matrix matA = new Matrix(matAData);

        // ---------------------------
        // Read Matrix B
        // ---------------------------
        System.out.print("Enter rows of Matrix B: ");
        int rowsB = sc.nextInt();

        System.out.print("Enter columns of Matrix B: ");
        int colsB = sc.nextInt();

        int[][] matBData = new int[rowsB][colsB];

        System.out.println("Enter elements of Matrix B:");
        for (int i = 0; i < rowsB; i++) {
            for (int j = 0; j < colsB; j++) {
                matBData[i][j] = sc.nextInt();
            }
        }

        Matrix matB = new Matrix(matBData);

        // ---------------------------
        // VALIDATION
        // ---------------------------

        if (matA.getColCount() != matB.getRowCount()) {
            System.out.println("ERROR: Cannot multiply! Columns of A must equal rows of B.");
            System.out.println("A is " + matA.getRowCount() + "x" + matA.getColCount());
            System.out.println("B is " + matB.getRowCount() + "x" + matB.getColCount());
            return;
        }

        // ------------------------------------------------------------------
        // 1. Multiply using Sequential implementation
        // ------------------------------------------------------------------

        interfaceMatrix seqMultiplier = new MatrixMultiSequnece();
        long startTimeSeq = System.currentTimeMillis();
        Matrix resultSeq = seqMultiplier.matrixMultiply(matA, matB);
        long endTimeSeq = System.currentTimeMillis();
        long durationSeq = endTimeSeq - startTimeSeq;

        // ------------------------------------------------------------------
        // 2. Multiply using Fork/Join (Row-Based) implementation
        // ------------------------------------------------------------------

        interfaceMatrix fjMultiplierRow = new ForkJoinMatrix();
        long startTimeFJRow = System.currentTimeMillis();
        Matrix resultFJRow = fjMultiplierRow.matrixMultiply(matA, matB);
        long endTimeFJRow = System.currentTimeMillis();
        long durationFJRow = endTimeFJRow - startTimeFJRow;

        // ------------------------------------------------------------------
        // 3. Multiply using Fork/Join (Block-Based) implementation
        // ------------------------------------------------------------------

        interfaceMatrix fjMultiplierBlock = new ForkJoinBlockMatrix();
        long startTimeFJBlock = System.currentTimeMillis();
        Matrix resultFJBlock = fjMultiplierBlock.matrixMultiply(matA, matB);
        long endTimeFJBlock = System.currentTimeMillis();
        long durationFJBlock = endTimeFJBlock - startTimeFJBlock;


        // ---------------------------
        // 1. Print (Sequential) Result
        // ---------------------------
        System.out.println("\n--- 1. Sequential Multiplication Result ---");
        System.out.println("Result Matrix :");

        for (int i = 0; i < resultSeq.getRowCount(); i++) {
            for (int j = 0; j < resultSeq.getColCount(); j++) {
                System.out.print(resultSeq.getElement(i, j) + " ");
            }
            System.out.println();
        }

        // ---------------------------
        // 2. Print (Row-Based Fork/Join) Result
        // ---------------------------
        System.out.println("\n--- 2. Fork/Join (Row-Based) Multiplication Result ---");
        System.out.println("Result Matrix :");

        for (int i = 0; i < resultFJRow.getRowCount(); i++) {
            for (int j = 0; j < resultFJRow.getColCount(); j++) {
                System.out.print(resultFJRow.getElement(i, j) + " ");
            }
            System.out.println();
        }

        // ---------------------------
        // 3. Print (Block-Based Fork/Join) Result
        // ---------------------------
        System.out.println("\n--- 3. Fork/Join (Block-Based) Multiplication Result ---");
        System.out.println("Result Matrix :");

        for (int i = 0; i < resultFJBlock.getRowCount(); i++) {
            for (int j = 0; j < resultFJBlock.getColCount(); j++) {
                System.out.print(resultFJBlock.getElement(i, j) + " ");
            }
            System.out.println();
        }


        System.out.println("\n--- Comparison Summary (Time in ms) ---");
        System.out.println("1. Sequential Time:       " + durationSeq + " ms");
        System.out.println("2. FJ (Row-Based) Time:   " + durationFJRow + " ms");
        System.out.println("3. FJ (Block-Based) Time: " + durationFJBlock + " ms");


        sc.close();
    }

}