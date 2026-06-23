package com.example.decoder;

import java.util.concurrent.*;

public class MainTCP {
    public static void main(String[] args) throws Exception {
        StoreServerTCP server = new StoreServerTCP(9001);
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

        for (int i = 1; i <= 3; i++) {
            final int clientId = i;
            clientPool.submit(() -> {
                StoreClientTCP client = new StoreClientTCP("localhost", 9001, "Client-" + clientId);
                client.connect();

                try {
                    for (int j = 1; j <= 3; j++) {
                        Message msg = new Message(1, clientId * 100 + j, "hello from client-" + clientId);
                        Packet packet = new Packet((byte) clientId, j, msg);

                        Packet response = client.send(packet);
                        System.out.println("[Client-" + clientId + "] Response: " + response.bMsg.message);

                        Thread.sleep(300);
                    }
                } catch (Exception e) {
                    System.out.println("[Client-" + clientId + "] Error: " + e.getMessage());
                } finally {
                    try {
                        client.close();
                    } catch (Exception ignored) {}
                }
            });
        }

        clientPool.shutdown();
        clientPool.awaitTermination(30, TimeUnit.SECONDS);

        System.out.println("\nsimulating server crash");
        server.stop();
        Thread.sleep(1000);

        StoreClientTCP lateClient = new StoreClientTCP("localhost", 9001, "LateClient");
        lateClient.connect();
        Thread.sleep(500);

        try {
            Packet packet = new Packet((byte) 9, 1, new Message(1, 999, "are you alive?"));
            lateClient.send(packet);
        } catch (Exception e) {
            System.out.println("[LateClient] Expected error: " + e.getMessage());
        }

        System.out.println("\nserver back online");
        StoreServerTCP server2 = new StoreServerTCP(9001);
        Thread serverThread2 = new Thread(() -> {
            try {
                server2.start();
            } catch (Exception e) { System.out.println("Server2 error: " + e.getMessage());
            }
        });
        serverThread2.setDaemon(true);
        serverThread2.start();

        System.out.println("[LateClient] Waiting for reconnect...");
        Thread.sleep(3000);

        try {
            Packet packet = new Packet((byte) 9, 2, new Message(1, 999, "reconnected!"));
            Packet response = lateClient.send(packet);
            System.out.println("[LateClient] Success after reconnect: " + response.bMsg.message);
        } catch (Exception e) {
            System.out.println("[LateClient] Still failing: " + e.getMessage());
        }

        lateClient.close();
        server2.stop();
    }
}