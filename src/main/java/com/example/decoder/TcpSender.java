package com.example.decoder;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

public class TcpSender implements Sender, Runnable{
    private final DataOutputStream out;
    private final BlockingQueue<byte[]> queue;

    public TcpSender(Socket socket, BlockingQueue<byte[]> queue) throws IOException {
        this.queue = queue;
        this.out = new DataOutputStream(socket.getOutputStream());
    }

    @Override
    public void sendMessage(byte[] message, InetAddress target) {
        try {
            out.writeInt(message.length);
            out.write(message);
            out.flush();
        } catch (IOException e) {
            System.out.println("TCP Sender Error: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void run(){
        while(!Thread.currentThread().isInterrupted()) {
            try{
                byte[] data = queue.take();
                sendMessage(data, null);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
