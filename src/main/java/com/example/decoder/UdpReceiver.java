package com.example.decoder;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.concurrent.BlockingQueue;

public class UdpReceiver implements Receiver, Runnable{
    private final BlockingQueue<byte[]> queue;
    private final DatagramSocket socket;

    public UdpReceiver(BlockingQueue<byte[]> queue, DatagramSocket socket) {
        this.queue = queue;
        this.socket = socket;
    }


    @Override
    public void receiveMessage() {
        try {
            byte[] buffer = new byte[65535];
            DatagramPacket datagram = new DatagramPacket(buffer, buffer.length);

            socket.receive(datagram);

            byte[] data = new byte[datagram.getLength()];
            System.arraycopy(datagram.getData(), 0, data, 0, datagram.getLength());

            queue.put(data);
        } catch (IOException e) {
            System.out.println("UDP Receiver Error: " + e.getMessage());
            Thread.currentThread().isInterrupted();
        } catch (InterruptedException e) {
            Thread.currentThread().isInterrupted();
        }
    }

    @Override
    public void run(){
        while (!Thread.currentThread().isInterrupted()) {
            receiveMessage();
        }
    }
}
