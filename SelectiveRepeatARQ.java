
import java.net.*;
import java.io.*;
import java.util.*;

public class SelectiveRepeatARQ {

    static final int PORT = 5002;
    static final int TOTAL = 8;
    static final int WINDOW_SIZE = 4;

    // Receiver function
    static void receiver(DatagramSocket server) {

        boolean[] received = new boolean[TOTAL];

        int expected = 0;
        int count = 0;
        boolean dropFrame = true;

        System.out.println("\n--- RECEIVER STARTED ---");

        while (count < TOTAL) {

            try {
                byte[] buffer = new byte[1024];

                DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

                server.receive(packet);

                String data = new String(
                    packet.getData(), 0, packet.getLength()
                );

                String[] parts = data.split("\\|", 3);

                if (parts.length < 3 || !parts[0].equals("D"))
                    continue;

                int seq = Integer.parseInt(parts[1]);
                String message = parts[2];

                System.out.println("\nReceived frame: " + data);

                // Simulate loss of first transmission of frame 2
                if (seq == 2 && dropFrame) {

                    System.out.println(
                        "Frame 2 lost! No ACK sent."
                    );

                    dropFrame = false;
                    continue;
                }

                if (seq >= 0 && seq < TOTAL) {

                    if (!received[seq]) {

                        received[seq] = true;
                        count++;

                        System.out.println(
                            "Frame accepted and buffered: " + message
                        );

                    } else {

                        System.out.println("Duplicate frame received.");
                    }

                    // Deliver frames in correct order
                    while (expected < TOTAL && received[expected]) {

                        System.out.println(
                            "Frame " + expected + " delivered in order."
                        );

                        expected++;
                    }

                    // Send individual ACK
                    String ack = "A|" + seq;

                    byte[] ackData = ack.getBytes();

                    DatagramPacket ackPacket =
                        new DatagramPacket(
                            ackData,
                            ackData.length,
                            packet.getAddress(),
                            packet.getPort()
                        );

                    server.send(ackPacket);

                    System.out.println("ACK sent: " + ack);
                }

            } catch (IOException e) {

                System.out.println("Receiver error: " + e.getMessage());
                break;
            }
        }

        System.out.println("\nAll frames received successfully!");
    }

    // Sender function
    static void sender(DatagramSocket client) {

        try {

            InetAddress address =
                InetAddress.getByName("127.0.0.1");

            String[] messages = {
                "Frame Zero",
                "Frame One",
                "Frame Two",
                "Frame Three",
                "Frame Four",
                "Frame Five",
                "Frame Six",
                "Frame Seven"
            };

            boolean[] acked = new boolean[TOTAL];

            int base = 0;

            client.setSoTimeout(1500);

            System.out.println("\n--- SENDER STARTED ---");
            System.out.println("Window Size: " + WINDOW_SIZE);

            while (base < TOTAL) {

                int end = Math.min(
                    base + WINDOW_SIZE, TOTAL
                );

                // Send all unacknowledged frames in window
                for (int i = base; i < end; i++) {

                    if (!acked[i]) {

                        String data =
                            "D|" + i + "|" + messages[i];

                        byte[] sendData = data.getBytes();

                        DatagramPacket sendPacket =
                            new DatagramPacket(
                                sendData,
                                sendData.length,
                                address,
                                PORT
                            );

                        client.send(sendPacket);

                        System.out.println(
                            "\nSending frame: " + i
                        );
                    }
                }

                // Receive individual ACKs
                while (true) {

                    boolean complete = true;

                    for (int i = base; i < end; i++) {

                        if (!acked[i]) {
                            complete = false;
                            break;
                        }
                    }

                    if (complete)
                        break;

                    try {

                        byte[] buffer = new byte[1024];

                        DatagramPacket ackPacket =
                            new DatagramPacket(
                                buffer, buffer.length
                            );

                        client.receive(ackPacket);

                        String ack = new String(
                            ackPacket.getData(),
                            0,
                            ackPacket.getLength()
                        );

                        String[] parts = ack.split("\\|");

                        if (parts.length == 2 &&
                            parts[0].equals("A")) {

                            int seq =
                                Integer.parseInt(parts[1]);

                            if (seq >= base && seq < end) {

                                acked[seq] = true;

                                System.out.println(
                                    "ACK received for frame: " + seq
                                );
                            }
                        }

                    } catch (SocketTimeoutException e) {

                        System.out.println(
                            "\nTIMEOUT OCCURRED!"
                        );

                        System.out.println(
                            "Retransmitting only unacknowledged frames."
                        );

                        for (int i = base; i < end; i++) {

                            if (!acked[i]) {

                                String data =
                                    "D|" + i + "|" + messages[i];

                                byte[] sendData = data.getBytes();

                                DatagramPacket sendPacket =
                                    new DatagramPacket(
                                        sendData,
                                        sendData.length,
                                        address,
                                        PORT
                                    );

                                client.send(sendPacket);

                                System.out.println(
                                    "Retransmitting frame: " + i
                                );
                            }
                        }
                    }
                }

                // Slide the window
                while (base < TOTAL && acked[base]) {
                    base++;
                }

                System.out.println(
                    "\nSliding window moved. New base: " + base
                );
            }

            System.out.println(
                "\nAll frames transmitted successfully!"
            );

        } catch (IOException e) {

            System.out.println("Sender error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {

        try {

            // Create receiver socket
            DatagramSocket server =
                new DatagramSocket(PORT);

            // Create sender socket
            DatagramSocket client =
                new DatagramSocket();

            System.out.println(
                "===================================="
            );

            System.out.println(
                "    SELECTIVE REPEAT ARQ PROTOCOL"
            );

            System.out.println(
                "===================================="
            );

            // Start receiver thread
            Thread receiverThread = new Thread(
                () -> receiver(server)
            );

            receiverThread.start();

            Thread.sleep(500);

            // Start sender
            sender(client);

            // Wait for receiver to finish
            receiverThread.join();

            client.close();
            server.close();

            System.out.println(
                "\nProgram terminated successfully!"
            );

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}
