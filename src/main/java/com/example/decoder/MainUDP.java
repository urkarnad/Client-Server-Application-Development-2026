package com.example.decoder;

import java.util.concurrent.*;

public class MainUDP {
    public static void main(String[] args) throws Exception {
        StoreServerUDP server = new StoreServerUDP(9002);
        Thread serverThread = new Thread(() -> {
            try {
                server.start();
            } catch (Exception e) {
                System.out.println("Server error: " + e.getMessage());
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();

        Thread.sleep(500);

        ExecutorService clientPool = Executors.newFixedThreadPool(3);
        CountDownLatch latch = new CountDownLatch(3);

        for (int i = 1; i <= 3; i++) {
            final int clientId = i;
            clientPool.submit(() -> {
                try {
                    StoreClientUDP client = new StoreClientUDP(
                            "localhost", 9002, "UdpClient-" + clientId
                    );

                    for (int j = 1; j <= 4; j++) {
                        Message msg = new Message(1, clientId * 100 + j, "udp hello from client-" + clientId);
                        Packet packet = new Packet((byte) clientId, 0, msg);

                        try {
                            Packet response = client.send(packet);
                            System.out.println("[UdpClient-" + clientId + "] Response: " + response.bMsg.message);
                        } catch (Exception e) {
                            System.out.println("[UdpClient-" + clientId + "] Failed: " + e.getMessage());
                        }

                        Thread.sleep(200);
                    }

                    client.close();
                } catch (Exception e) {
                    System.out.println("[UdpClient-" + clientId + "] Error: " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(60, TimeUnit.SECONDS);
        clientPool.shutdown();

        server.stop();
    }
}