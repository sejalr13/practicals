
import java.net.*;
import java.io.*;

public class server {
    public static void main(String[] args) {
        try {
            ServerSocket ss = new ServerSocket(5002);
            System.out.println("File Server Started...");
            System.out.println("Waiting for client...");

            Socket s = ss.accept();
            System.out.println("Client Connected!");

            DataInputStream in = new DataInputStream(
                s.getInputStream());

            String fileName = in.readUTF();
            long fileSize = in.readLong();

            File folder = new File("received");
            folder.mkdir();

            FileOutputStream fos = new FileOutputStream(
                new File(folder, new File(fileName).getName()));

            byte[] buffer = new byte[4096];
            long remaining = fileSize;

            while (remaining > 0) {
                int count = in.read(
                    buffer, 0,
                    (int)Math.min(buffer.length, remaining));

                if (count == -1) {
                    throw new EOFException("File transfer incomplete");
                }

                fos.write(buffer, 0, count);
                remaining -= count;
            }

            fos.close();

            System.out.println("File received successfully!");
            System.out.println("File Name: " + fileName);
            System.out.println("File Size: " + fileSize + " bytes");

            s.close();
            ss.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
