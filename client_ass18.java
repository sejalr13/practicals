
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class client {

    public static void main(String[] args) {

        try {
            Socket socket = new Socket("127.0.0.1", 5004);

            DataInputStream in =
                new DataInputStream(socket.getInputStream());

            DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

            Scanner sc = new Scanner(System.in);

            // Thread for receiving messages
            Thread receiver = new Thread(() -> {
                try {
                    while (true) {
                        String msg = in.readUTF();
                        System.out.println("\nReceived: " + msg);
                    }
                } catch (IOException e) {
                    System.out.println("\nDisconnected from server.");
                }
            });

            receiver.start();

            // Main thread for sending messages
            while (true) {
                System.out.print("Enter message: ");
                String message = sc.nextLine();

                out.writeUTF(message);
                out.flush();

                if (message.equalsIgnoreCase("exit")) {
                    break;
                }
            }

            socket.close();
            sc.close();

        } catch (Exception e) {
            System.out.println("Client Error: " + e);
        }
    }
}
