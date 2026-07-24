package UDPSocket;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class udpServer {
    public static void main(String[] args) throws Exception {

        // bind to port 9090 — fixed port so clients know where to send
        DatagramSocket socket = new DatagramSocket(9090);
        System.out.println("UDP Server listening on 9090");

        byte[] buffer = new byte[1024]; // buffer to receive into

        while (true) {
            // create an empty packet — OS will fill this when data arrives
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            socket.receive(packet); // BLOCKS until a packet arrives

            // extract the actual data (only up to packet.getLength() bytes)
            String received = new String(packet.getData(), 0, packet.getLength());
            System.out.println("Got: " + received
                    + " from " + packet.getAddress() + ":" + packet.getPort());
        }
    }
}
