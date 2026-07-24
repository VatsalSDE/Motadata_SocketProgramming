package JavaNIOI;

import java.io.*;
import java.net.*;
import java.nio.*;
import java.nio.channels.*;
import java.util.*;

public class NIOServer {
    public static void main(String[] args) throws Exception {

        // Open selector
        Selector selector = Selector.open();

        // Open server channel
        ServerSocketChannel serverChannel = ServerSocketChannel.open();
        serverChannel.configureBlocking(false); // NON-BLOCKING — critical
        serverChannel.bind(new InetSocketAddress(8080));

        // Register server channel with selector for ACCEPT events
        serverChannel.register(selector, SelectionKey.OP_ACCEPT);
        System.out.println("NIO Server started on 8080");

        while (true) {
            // Block until at least one channel is ready
            selector.select();

            // Get all ready keys
            Set<SelectionKey> selectedKeys = selector.selectedKeys();
            Iterator<SelectionKey> iterator = selectedKeys.iterator();

            while (iterator.hasNext()) {
                SelectionKey key = iterator.next();
                iterator.remove(); //  removing processed key

                if (key.isAcceptable()) {
                    //new client wants to connect
                    handleAccept(key, selector);
                }

                if (key.isReadable()) {
                    //client sent data
                    handleRead(key);
                }
            }
        }
    }

    static void handleAccept(SelectionKey key, Selector selector)
            throws Exception {
        ServerSocketChannel server = (ServerSocketChannel) key.channel();

        // accept the connection — non-blocking, returns immediately
        SocketChannel client = server.accept();
        client.configureBlocking(false);

        // register this new client for READ events
        client.register(selector, SelectionKey.OP_READ);
        System.out.println("New client: " + client.getRemoteAddress());
    }

    static void handleRead(SelectionKey key) throws Exception {
        SocketChannel client = (SocketChannel) key.channel();
        ByteBuffer buffer = ByteBuffer.allocate(1024);

        int bytesRead = client.read(buffer);

        if (bytesRead == -1) {
            // client disconnected
            System.out.println("Client disconnected");
            key.cancel();
            client.close();
            return;
        }

        // YOUR LOGIC — process the data
        buffer.flip();
        byte[] data = new byte[buffer.limit()];
        buffer.get(data);
        String message = new String(data).trim();
        System.out.println("Received: " + message);

        // echo back uppercased
        ByteBuffer response = ByteBuffer.wrap(
                (message.toUpperCase() + "\n").getBytes()
        );
        client.write(response);
    }
}