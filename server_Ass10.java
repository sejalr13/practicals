
import java.net.*;
import java.io.*;

public class server {
    public static void main(String[] args) {

        try {
            ServerSocket ss = new ServerSocket(5000);

            System.out.println("Server started...");
            System.out.println("Waiting for client...");

            Socket s = ss.accept();

            System.out.println("Client connected!");

            BufferedReader in = new BufferedReader(
                new InputStreamReader(s.getInputStream())
            );

            PrintWriter out = new PrintWriter(
                s.getOutputStream(), true
            );

            String message = in.readLine();

            System.out.println("Client says: " + message);

            out.println("Hello Client!");

            System.out.println("Message sent to client.");

            s.close();
            ss.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
