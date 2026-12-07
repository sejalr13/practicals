
import java.net.*;
import java.io.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class server {

    static Set<ClientHandler> clients =
        ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {

        try {
            ServerSocket ss = new ServerSocket(5004);

            System.out.println("Chat Server Started...");
            System.out.println("Waiting for clients...");

            while (true) {
                Socket s = ss.accept();

                System.out.println("Client Connected: "
                        + s.getInetAddress());

                ClientHandler handler = new ClientHandler(s);
                clients.add(handler);

                Thread t = new Thread(handler);
                t.start();
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler c : clients) {
            if (c != sender) {
                c.sendMessage(message);
            }
        }
    }

    static class ClientHandler implements Runnable {

        Socket socket;
        DataInputStream in;
        DataOutputStream out;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in = new DataInputStream(socket.getInputStream());
                out = new DataOutputStream(socket.getOutputStream());

                out.writeUTF("Welcome to the chat!");
                out.flush();

                String message;

                while (true) {
                    message = in.readUTF();

                    if (message.equalsIgnoreCase("exit")) {
                        break;
                    }

                    System.out.println("Received: " + message);

                    broadcast(message, this);
                }

            } catch (Exception e) {
                System.out.println("Client disconnected.");
            } finally {
                clients.remove(this);

                try {
                    socket.close();
                } catch (Exception e) {
                    // Ignore
                }
            }
        }

        synchronized void sendMessage(String message) {
            try {
                out.writeUTF(message);
                out.flush();
            } catch (IOException e) {
                System.out.println("Message sending failed.");
            }
        }
    }
}
