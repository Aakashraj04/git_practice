//Write the result to result.txt with FileWriter and read it back with BufferedReader.
import java.io.*;
import java.util.Scanner;

public class Assignment1811_Program03 {
    public static void main(String[] args) throws IOException
    {
        try(BufferedWriter bw=new BufferedWriter(new FileWriter("result.txt")))
        {
            bw.write("Hi, I am Aakashraj from CDW");
            bw.newLine();
            bw.write("Department : IAM Security");
        } catch (Exception e) {
            System.out.println("Error : "+ e.getMessage());
        }
        try(BufferedReader br=new BufferedReader(new FileReader("result.txt")))
        {
            String line;
            while((line=br.readLine())!=null) System.out.println(line);
        } catch (Exception e) {

            System.out.println("Error: "+e.getMessage());
        }
    }
}
