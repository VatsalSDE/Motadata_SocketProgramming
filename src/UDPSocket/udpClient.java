package UDPSocket;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class udpClient {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(); // OS picks ephemeral port
        InetAddress serverAddr = InetAddress.getByName("localhost");

        for (int i = 1; i <= Integer.MAX_VALUE; i++) {
            // YOUR LOGIC
            byte[] data = ("ping-" + i).getBytes();

            // packet = data + where to send it
            DatagramPacket packet = new DatagramPacket(
                    data, data.length, serverAddr, 9090
            );

            socket.send(packet); // fire and forget — no confirmation
            System.out.println("Sent: ping-" + i);
            Thread.sleep(1000);
        }

        socket.close();
    }
}
