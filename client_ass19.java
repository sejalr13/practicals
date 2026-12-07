import java.net.*;
import java.util.Scanner;

public class client {

    public static void main(String[] args) {

        try {
            String serverIP = args.length > 0
                    ? args[0] : "127.0.0.1";

            DatagramSocket socket = new DatagramSocket();

            InetAddress address =
                InetAddress.getByName(serverIP);

            Scanner sc = new Scanner(System.in);

            // Thread to receive messages
            Thread receiver = new Thread(() -> {
                try {
                    while (!socket.isClosed()) {
                        byte[] buffer = new byte[1024];

                        DatagramPacket packet =
                            new DatagramPacket(buffer, buffer.length);

                        socket.receive(packet);

                        String message = new String(
                            packet.getData(),
                            0,
                            packet.getLength());

                        System.out.println("\nReceived: " + message);
                        System.out.print("Enter message: ");
                    }

                } catch (Exception e) {
                    if (!socket.isClosed()) {
                        System.out.println("Receive Error: " + e);
                    }
                }
            });

            receiver.start();

            // Main thread to send messages
            while (true) {
                System.out.print("Enter message: ");
                String message = sc.nextLine();

                byte[] data = message.getBytes();

                DatagramPacket packet =
                    new DatagramPacket(
                        data, data.length, address, 5005);

                socket.send(packet);

                if (message.equalsIgnoreCase("exit")) {
                    break;
                }
            }

            socket.close();
            sc.close();

            System.out.println("Disconnected from chat.");

        } catch (Exception e) {
            System.out.println("Client Error: " + e);
        }
    }
}
