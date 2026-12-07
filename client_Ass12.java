
import java.net.*;
import java.io.*;

public class client {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java client <filename>");
            return;
        }

        try {
            File file = new File(args[0]);

            if (!file.exists() || !file.isFile()) {
                System.out.println("File not found!");
                return;
            }

            Socket s = new Socket("127.0.0.1", 5002);

            DataOutputStream out = new DataOutputStream(
                s.getOutputStream());

            FileInputStream fis = new FileInputStream(file);

            out.writeUTF(file.getName());
            out.writeLong(file.length());

            byte[] buffer = new byte[4096];
            int count;

            while ((count = fis.read(buffer)) != -1) {
                out.write(buffer, 0, count);
            }

            out.flush();
            fis.close();

            System.out.println("File sent successfully!");
            System.out.println("File Name: " + file.getName());
            System.out.println("File Size: " + file.length() + " bytes");

            s.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
