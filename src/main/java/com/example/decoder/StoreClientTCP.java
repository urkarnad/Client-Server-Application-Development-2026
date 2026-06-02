package com.example.decoder;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;

public class StoreClientTCP {
    private final String host;
    private final int port;
    private final String name;

    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;

    private volatile boolean connected = false;


    public StoreClientTCP(String host, int port, String name) {
        this.host = host;
        this.port = port;
        this.name = name;
    }

    private void tryConnect() {
        try {
            socket = new Socket(host, port);
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());
            connected = true;
            System.out.println(name + "has connected to " + host + ":" + port);
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            connected = false;
            System.out.println(name + "cannot connect: " + e.getMessage());
        }
    }

    private void startReconnectLoop() {
        Thread reconnectThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                if (!connected) {
                    System.out.println(name + "trying to connect...");
                    tryConnect();
                }
                try{
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        reconnectThread.setDaemon(true);
        reconnectThread.start();
    }

    public Packet send(Packet packet) throws IOException {
        if (!connected) {
            throw new IOException(name + "server non-available, packet not sent :(");
        }
        try {
            byte[] data = Encoder.encode(packet);

            out.writeInt(data.length);
            out.write(data);
            out.flush();

            int responseLength = in.readInt();
            byte[] responseData = new byte[responseLength];
            in.readFully(responseData);

            return Decoder.decode(responseData);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isConnected() {
        return connected;
    }

    public void close() {
        connected = false;
        if (socket != null) {
            System.out.println(name + "is closed.");
        }
    }

    public void connect() {
        tryConnect();
        startReconnectLoop();
    }
}
