
import java.net.*;
import java.io.*;

public class server {
    public static void main(String[] args) {
        try {
            ServerSocket ss = new ServerSocket(5000);
            System.out.println("Calculator Server Started...");
            System.out.println("Waiting for client...");

            Socket s = ss.accept();
            System.out.println("Client Connected!");

            BufferedReader in = new BufferedReader(
                new InputStreamReader(s.getInputStream()));

            PrintWriter out = new PrintWriter(
                s.getOutputStream(), true);

            String request;

            while ((request = in.readLine()) != null) {
                if (request.equalsIgnoreCase("EXIT")) {
                    break;
                }

                String[] p = request.split(" ");
                String op = p[0];
                double a = Double.parseDouble(p[1]);
                double result = 0;

                switch (op) {
                    case "ADD":
                        result = a + Double.parseDouble(p[2]);
                        break;

                    case "SUB":
                        result = a - Double.parseDouble(p[2]);
                        break;

                    case "MUL":
                        result = a * Double.parseDouble(p[2]);
                        break;

                    case "DIV":
                        double b = Double.parseDouble(p[2]);
                        if (b == 0) {
                            out.println("Error: Division by zero");
                            continue;
                        }
                        result = a / b;
                        break;

                    case "SIN":
                        result = Math.sin(Math.toRadians(a));
                        break;

                    case "COS":
                        result = Math.cos(Math.toRadians(a));
                        break;

                    case "TAN":
                        result = Math.tan(Math.toRadians(a));
                        break;

                    default:
                        out.println("Invalid Operation");
                        continue;
                }

                out.println("Result = " + result);
                System.out.println(request + " = " + result);
            }

            s.close();
            ss.close();
            System.out.println("Server Closed.");

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
