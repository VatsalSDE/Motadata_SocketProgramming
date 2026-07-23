import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket();
        serverSocket.setReuseAddress(true);

        // Actually bind to port 8080 — OS now routes 8080 traffic to this process

        serverSocket.bind(new InetSocketAddress(8080));
        System.out.println("Server started on port 8080");

        // Infinite loop — server runs forever accepting clients

        while (true) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("Client connected: " + clientSocket.getInetAddress());

            //Spawn a new thread to handle THIS client , Main thread immediately goes back to accept() for next client

            new Thread(() -> handle(clientSocket)).start();
        }
    }

    // try-with-resources auto-closes BufferedReader, PrintWriter, and Socket here

    static void handle(Socket socket) {
        try (
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                //    true = autoFlush, so println() sends immediately
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            // readLine() returns:
            //   - a String  → client sent a line
            //   - null      → client closed connection (EOF)

            String line;
            while ((line = in.readLine()) != null) {
                // line contains exactly what the client sent, without the \n
                System.out.println("Received: " + line);
                out.println(line.toUpperCase());  // send back uppercased + \n
            }
            // ===============================================

            System.out.println("Client disconnected cleanly");

        }
        catch (IOException e) {
            System.out.println("Client disconnected abruptly"+e.getMessage());
        }
    }
}
