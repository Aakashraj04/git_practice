/*Store 5 marks in an array; write methods findMax() and findAverage(); print results.*/
import java.util.*;
public class Assignment1811_Program01 {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int[] arr=new int[5];
        System.out.print("Enter the mark in Maths: ");arr[0]=in.nextInt();
        System.out.print("Enter the mark in Biology: ");arr[1]=in.nextInt();
        System.out.print("Enter the mark in Physics: ");arr[2]=in.nextInt();
        System.out.print("Enter the mark in Tamil: ");arr[3]=in.nextInt();
        System.out.print("Enter the mark in English: ");arr[4]=in.nextInt();
        System.out.println();
        System.out.println("Max Mark is: "+findMax(arr));
        System.out.println("Average Mark is : "+findAverage(arr));
    }
    static int findMax(int[] arr)
    {
        int max=arr[0];
        for(int i:arr)
        {
            if(i>max) max=i;
        }
        return max;
    }
    static float findAverage(int[] arr) {
        int sum = 0;
        for (int i : arr) sum += i;
        return sum / 5;
    }
}

