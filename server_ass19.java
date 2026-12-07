
import java.net.*;
import java.io.*;
import java.util.concurrent.ConcurrentHashMap;

public class server {

    static ConcurrentHashMap<String, InetAddress> clients =
        new ConcurrentHashMap<>();

    static ConcurrentHashMap<String, Integer> ports =
        new ConcurrentHashMap<>();

    public static void main(String[] args) {

        try {
            DatagramSocket socket = new DatagramSocket(5005);

            System.out.println("UDP Chat Server Started...");
            System.out.println("Waiting for clients...");

            while (true) {
                byte[] buffer = new byte[1024];

                DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

                socket.receive(packet);

                String message = new String(
                    packet.getData(), 0, packet.getLength());

                InetAddress address = packet.getAddress();
                int port = packet.getPort();

                String key = address.toString() + ":" + port;

                clients.put(key, address);
                ports.put(key, port);

                Thread t = new Thread(() -> {
                    try {
                        System.out.println(
                            "Received from " + key + ": " + message);

                        if (message.equalsIgnoreCase("exit")) {
                            clients.remove(key);
                            ports.remove(key);
                            return;
                        }

                        String reply = key + ": " + message;
                        byte[] data = reply.getBytes();

                        // Send message to all other clients
                        for (String k : clients.keySet()) {
                            if (!k.equals(key)) {
                                DatagramPacket response =
                                    new DatagramPacket(
                                        data,
                                        data.length,
                                        clients.get(k),
                                        ports.get(k));

                                socket.send(response);
                            }
                        }

                    } catch (Exception e) {
                        System.out.println(e);
                    }
                });

                t.start();
            }

        } catch (Exception e) {
            System.out.println("Server Error: " + e);
        }
    }
}
