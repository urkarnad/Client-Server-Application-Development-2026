package com.example.decoder;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.concurrent.BlockingQueue;

public class UdpSender implements Sender, Runnable{
    private final BlockingQueue<byte[]> queue;
    private final DatagramSocket socket;
    private final InetAddress clientAddress;
    private final int clientPort;

    public UdpSender(BlockingQueue<byte[]> queue, DatagramSocket socket, InetAddress clientAddress, int clientPort) {
        this.queue = queue;
        this.socket = socket;
        this.clientAddress = clientAddress;
        this.clientPort = clientPort;
    }

    @Override
    public void sendMessage(byte[] message, InetAddress target){
        try{
            DatagramPacket datagram = new DatagramPacket(message, message.length, clientAddress, clientPort);
            socket.send(datagram);
        } catch (IOException e) {
            System.out.println("UDP Sender error: " + e.getMessage());
        }
    }

    @Override
    public void run(){
        while (!Thread.currentThread().isInterrupted()) {
            try {
                byte[] data = queue.take();
                sendMessage(data, clientAddress);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
