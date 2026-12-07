import java.net.*;
import java.util.Scanner;

public class dns {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            System.out.println("===== DNS LOOKUP =====");
            System.out.println("1. URL to IP Address");
            System.out.println("2. IP Address to URL");                                                  
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                System.out.print("Enter website URL: ");
                String url = sc.nextLine();

                InetAddress address = InetAddress.getByName(url);

                System.out.println("IP Address: "
                    + address.getHostAddress());

            } else if (choice == 2) {
                System.out.print("Enter IP Address: ");
                String ip = sc.nextLine();

                InetAddress address = InetAddress.getByName(ip);

                System.out.println("Host Name: "
                    + address.getCanonicalHostName());

            } else {
                System.out.println("Invalid Choice!");
            }

        } catch (UnknownHostException e) {
            System.out.println("Host not found!");
        }

        sc.close();
    }
}
