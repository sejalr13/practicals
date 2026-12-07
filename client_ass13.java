
import java.net.*;
import java.io.*;

public class client {
    static final int PORT = 5003;
    static final int CHUNK = 1000;
    static final int TIMEOUT = 1000;
    static final int MAX_RETRIES = 10;

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java client <filename> [server-ip]");
            return;
        }

        File file = new File(args[0]);
        String serverIP = args.length >= 2 ? args[1] : "127.0.0.1";

        if (!file.exists() || !file.isFile()) {
            System.out.println("File not found!");
            return;
        }

        try {
            DatagramSocket socket = new DatagramSocket();
            socket.setSoTimeout(TIMEOUT);

            InetAddress address = InetAddress.getByName(serverIP);

            // Send file metadata
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            DataOutputStream dos = new DataOutputStream(bos);
            dos.writeByte(1);
            dos.writeUTF(file.getName());
            dos.writeLong(file.length());

            sendReliable(socket, address, bos.toByteArray(), -1);

            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[CHUNK];
            int count;
            int seq = 0;

            while ((count = fis.read(buffer)) != -1) {
                bos = new ByteArrayOutputStream();
                dos = new DataOutputStream(bos);

                dos.writeByte(2);
                dos.writeInt(seq);
                dos.write(buffer, 0, count);

                sendReliable(socket, address, bos.toByteArray(), seq);
                seq++;
            }

            fis.close();

            // Send end-of-file packet
            bos = new ByteArrayOutputStream();
            dos = new DataOutputStream(bos);
            dos.writeByte(3);
            dos.writeInt(-2);

            sendReliable(socket, address, bos.toByteArray(), -2);

            System.out.println("File sent successfully!");
            System.out.println("File: " + file.getName());
            System.out.println("Size: " + file.length() + " bytes");

            socket.close();

        } catch (Exception e) {
            System.out.println("Client Error: " + e);
        }
    }

    static void sendReliable(DatagramSocket socket, InetAddress address,
                             byte[] data, int expectedAck) throws IOException {
        DatagramPacket outgoing =
            new DatagramPacket(data, data.length, address, PORT);

        byte[] ackBuffer = new byte[100];

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            socket.send(outgoing);

            try {
                DatagramPacket ack =
                    new DatagramPacket(ackBuffer, ackBuffer.length);
                socket.receive(ack);

                DataInputStream din = new DataInputStream(
                    new ByteArrayInputStream(
                        ack.getData(), 0, ack.getLength()));

                int type = din.readUnsignedByte();
                int ackSeq = din.readInt();

                if (type == 4 && ackSeq == expectedAck) {
                    return;
                }

            } catch (SocketTimeoutException e) {
                System.out.println("Retrying packet, attempt " + attempt);
            }
        }

        throw new IOException("No ACK received for packet " + expectedAck);
    }
}
