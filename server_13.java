
import java.net.*;
import java.io.*;

public class server {
    public static void main(String[] args) {
        final int PORT = 5003;

        try {
            DatagramSocket socket = new DatagramSocket(PORT);
            byte[] buffer = new byte[2048];

            System.out.println("UDP Server Started...");
            System.out.println("Waiting for file...");

            // Receive file information
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);

            DataInputStream info = new DataInputStream(
                new ByteArrayInputStream(packet.getData(), 0, packet.getLength()));

            int type = info.readUnsignedByte();
            if (type != 1) throw new IOException("Invalid metadata");

            String fileName = info.readUTF();
            long fileSize = info.readLong();

            InetAddress clientAddress = packet.getAddress();
            int clientPort = packet.getPort();

            File folder = new File("received");
            folder.mkdir();

            File outputFile = new File(folder, new File(fileName).getName());
            FileOutputStream fos = new FileOutputStream(outputFile);

            // Acknowledge metadata
            sendAck(socket, clientAddress, clientPort, -1);

            int expectedSeq = 0;
            long receivedBytes = 0;

            while (true) {
                packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                DataInputStream din = new DataInputStream(
                    new ByteArrayInputStream(packet.getData(), 0, packet.getLength()));

                int packetType = din.readUnsignedByte();
                int seq = din.readInt();

                if (packetType == 3) {
                    sendAck(socket, clientAddress, clientPort, -2);
                    break;
                }

                if (packetType == 2) {
                    int dataLength = packet.getLength() - 5;

                    if (seq == expectedSeq) {
                        fos.write(packet.getData(), 5, dataLength);
                        receivedBytes += dataLength;
                        expectedSeq++;
                    }

                    // ACK current or duplicate packet
                    if (seq < expectedSeq) {
                        sendAck(socket, clientAddress, clientPort, seq);
                    }
                }
            }

            fos.close();

            System.out.println("File received successfully!");
            System.out.println("File: " + fileName);
            System.out.println("Bytes received: " + receivedBytes);

            socket.close();

        } catch (Exception e) {
            System.out.println("Server Error: " + e);
        }
    }

    static void sendAck(DatagramSocket socket, InetAddress address,
                        int port, int seq) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        dos.writeByte(4);
        dos.writeInt(seq);

        byte[] data = bos.toByteArray();
        socket.send(new DatagramPacket(data, data.length, address, port));
    }
}
