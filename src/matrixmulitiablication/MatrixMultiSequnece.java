/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package matrixmulitiablication;

/**
 *
 * @author lofed
 */
public class MatrixMultiSequnece implements interfaceMatrix {

    @Override
   public Matrix matrixMultiply(Matrix matA, Matrix matB){
         int[][] matC = new int[matA.getRowCount()][matB.getColCount()];
          for(int i = 0; i < matA.getRowCount(); i++){
            for(int j = 0; j < matB.getColCount(); j++){
                matC[i][j] = 0;

                for(int k = 0; k < matA.getColCount(); k++){
                    matC[i][j] += matA.getElement(i, k) * matB.getElement(k, j);
                }
            }
        }

        return new Matrix(matC);
    }
    
    
}
