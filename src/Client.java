import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;

public class Client {
    public static void main(String[] args) throws Exception {
        Socket socket = new Socket();
        socket.connect(new InetSocketAddress("localhost", 8080), 3000);
        System.out.println("Connected to server");

        try (
                socket;  // auto-closes socket too
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            for (int i = 1; i <= 5; i++) {
                String message = "message-" + i;
                out.println(message);
                String response = in.readLine();
                System.out.println("Server said: " + response);
                Thread.sleep(1000);
            }
        }

        socket.close();
    }
}
