package com.example.decoder;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.*;


public class StoreServerTCP {
    private final int port;
    private ServerSocket serverSocket;
    private final ExecutorService threadPool;

    public StoreServerTCP(int port) {
        this.port = port;
        this.threadPool = Executors.newCachedThreadPool();
    }

    private void startPipeline(Socket socket) {
        try {
            BlockingQueue<byte[]> rawQueue = new ArrayBlockingQueue<>(100);
            BlockingQueue<Packet> packetQueue = new ArrayBlockingQueue<>(100);
            BlockingQueue<Packet> processedQueue = new ArrayBlockingQueue<>(100);
            BlockingQueue<byte[]> outQueue = new ArrayBlockingQueue<>(100);

            TcpReceiver receiver = new TcpReceiver(socket, rawQueue);
            Decoder decoder = new Decoder(rawQueue, packetQueue);
            Processor processor = new Processor(packetQueue, processedQueue);
            Encoder encoder = new Encoder(processedQueue, outQueue);
            TcpSender sender = new TcpSender(socket, outQueue);

            ExecutorService pipeline = Executors.newFixedThreadPool(5);
            pipeline.submit(receiver);
            pipeline.submit(decoder);
            pipeline.submit(processor);
            pipeline.submit(encoder);
            pipeline.submit(sender);

            pipeline.awaitTermination(Long.MAX_VALUE, TimeUnit.SECONDS);
        } catch (IOException e) {
            System.out.println("failed to start pipeline: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("Server started on port: " + port);

        while(true) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("Client connected: " + clientSocket.getRemoteSocketAddress());

            threadPool.submit(() -> startPipeline(clientSocket));
        }
    }

    public void stop() throws IOException {
        threadPool.shutdownNow();
        if (serverSocket != null) {
            serverSocket.close();
        }
        System.out.println("Sercer stopped :)");
    }
}
