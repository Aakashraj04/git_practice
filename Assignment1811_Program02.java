//Print a 2x3 matrix using a nested loop.
import java.util.*;
public class Assignment1811_Program02 {
    public static void main(String[] args)
    {
        int[][] arr=new int[2][3];
        arr=new int[][]{{1,2,3},{4,5,6}};
        for(int[] row:arr)
        {
            for(int i:row) System.out.print(i+" ");
            System.out.println();
        }
    }
}
