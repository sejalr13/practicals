
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class client {
    public static void main(String[] args) {
        try {
            Socket s = new Socket("127.0.0.1", 5000);

            BufferedReader in = new BufferedReader(
                new InputStreamReader(s.getInputStream()));

            PrintWriter out = new PrintWriter(
                s.getOutputStream(), true);

            Scanner sc = new Scanner(System.in);

            while (true) {
                System.out.println("\n--- TCP CALCULATOR ---");
                System.out.println("1. Addition");
                System.out.println("2. Subtraction");
                System.out.println("3. Multiplication");
                System.out.println("4. Division");
                System.out.println("5. Sin");
                System.out.println("6. Cos");
                System.out.println("7. Tan");
                System.out.println("8. Exit");

                System.out.print("Enter choice: ");
                int ch = sc.nextInt();

                if (ch == 8) {
                    out.println("EXIT");
                    break;
                }

                String request = "";

                if (ch >= 1 && ch <= 4) {
                    System.out.print("Enter first number: ");
                    double a = sc.nextDouble();

                    System.out.print("Enter second number: ");
                    double b = sc.nextDouble();

                    switch (ch) {
                        case 1: request = "ADD"; break;
                        case 2: request = "SUB"; break;
                        case 3: request = "MUL"; break;
                        case 4: request = "DIV"; break;
                    }

                    request += " " + a + " " + b;

                } else if (ch >= 5 && ch <= 7) {
                    System.out.print("Enter angle in degrees: ");
                    double angle = sc.nextDouble();

                    switch (ch) {
                        case 5: request = "SIN"; break;
                        case 6: request = "COS"; break;
                        case 7: request = "TAN"; break;
                    }

                    request += " " + angle;

                } else {
                    System.out.println("Invalid Choice!");
                    continue;
                }

                out.println(request);

                String response = in.readLine();
                System.out.println("Server Response: " + response);
            }

            s.close();
            sc.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
