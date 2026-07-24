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




// Client does this:

//out.println("message-1");
//1. PrintWriter takes "message-1"
//        2. Adds \n → "message-1\n"
//        3. Converts to bytes
//4. Copies bytes into kernel SEND BUFFER
//5. Kernel picks it up, wraps in TCP packet, sends over network
//6. Server's kernel receives packet, puts bytes in RECEIVE BUFFER

// Server does this:
//String line = in.readLine();
//7. BufferedReader asks InputStreamReader for chars
//8. InputStreamReader pulls bytes from kernel RECEIVE BUFFER
//9. Converts bytes to chars
//10. BufferedReader collects chars... "m","e","s","s","a","g","e","-","1","\n"
//        11. Sees \n → returns "message-1" (strips the \n)


// Server responds:
//        out.println(line.toUpperCase());
//
//        12. Same process in reverse direction → client gets "MESSAGE-1"
