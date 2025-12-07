/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package matrixmulitiablication;

/**
 *
 * @author lofed
 */
public class Matrix {
    private int [][] mat;
    
    public Matrix(int [][]mat){
        this.mat=mat;
        
        
    }
    public int getRowCount(){
     
        return mat.length;
        
    }
    public int getColCount(){
        if(mat.length==0)return 0;
        return mat[0].length;
        
    }
    public int getElement(int r, int c){
    return mat[r][c];
}

}
