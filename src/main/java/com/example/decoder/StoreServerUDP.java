package com.example.decoder;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.util.concurrent.*;

public class StoreServerUDP {
    private final int port;
    private DatagramSocket serverSocket;
    private ExecutorService threadPool;


    public StoreServerUDP(int port) {
        this.port = port;
        this.threadPool = Executors.newCachedThreadPool();
    }

    public void start() throws IOException {
        serverSocket = new DatagramSocket(port);
        System.out.println("UDP Server started on port: " + port);

        while(true) {
            byte[] buffer = new byte[65535];
            DatagramPacket datagram = new DatagramPacket(buffer, buffer.length);
            serverSocket.receive(datagram);

            InetAddress clientAddress = datagram.getAddress();
            int clientPort = datagram.getPort();

            byte[] data = new byte[datagram.getLength()];
            System.arraycopy(datagram.getData(), 0, data, 0, datagram.getLength());

            System.out.println("UDP Server packet from " + clientAddress + ":" + clientPort);

            threadPool.submit(() -> handlePacket(data, clientAddress, clientPort));
        }
    }

    private void handlePacket(byte[] data, InetAddress clientAddress, int clientPort){
        try{
            BlockingQueue<byte[]> rawQueue = new ArrayBlockingQueue<>(10);
            BlockingQueue<Packet> packetQueue = new ArrayBlockingQueue<>(10);
            BlockingQueue<Packet> processedQueue = new ArrayBlockingQueue<>(10);
            BlockingQueue<byte[]> outQueue = new ArrayBlockingQueue<>(10);

            rawQueue.put(data);

            Decoder decoder = new Decoder(rawQueue, packetQueue);
            Processor processor = new Processor(packetQueue, processedQueue);
            Encoder encoder = new Encoder(processedQueue, outQueue);

            ExecutorService pipeline = Executors.newFixedThreadPool(3);
            pipeline.submit(decoder);
            pipeline.submit(processor);
            pipeline.submit(encoder);

            byte[] responseData = outQueue.poll(5, TimeUnit.SECONDS);

            pipeline.shutdown();

            if (responseData != null) {
                DatagramPacket response = new DatagramPacket(responseData, responseData.length, clientAddress, clientPort);
                serverSocket.send(response);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            System.out.println("UDP Server error: " + e.getMessage());
        }
    }

    public void stop() {
        threadPool.shutdownNow();
        if (serverSocket != null) {
            serverSocket.close();
        }
        System.out.println("UDP Server is closed.");
    }
}
