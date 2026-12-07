
import java.net.*;
import java.io.*;

public class client {
    public static void main(String[] args) {

        try {
            Socket s = new Socket("127.0.0.1", 5000);

            System.out.println("Connected to server!");

            BufferedReader in = new BufferedReader(
                new InputStreamReader(s.getInputStream())
            );

            PrintWriter out = new PrintWriter(
                s.getOutputStream(), true
            );

            out.println("Hello Server!");

            System.out.println("Message sent to server.");

            String reply = in.readLine();

            System.out.println("Server says: " + reply);

            s.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
