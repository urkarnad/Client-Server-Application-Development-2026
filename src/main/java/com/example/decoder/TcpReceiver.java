package com.example.decoder;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

public class TcpReceiver implements Receiver, Runnable{
    private final BlockingQueue<byte[]> queue;
    private final DataInputStream in;

    public TcpReceiver(Socket socket, BlockingQueue<byte[]> queue) throws IOException {
        this.queue = queue;
        this.in = new DataInputStream(socket.getInputStream());
    }

    @Override
    public void receiveMessage(){
        try {
            int length = in.readInt();
            byte[] data = new byte[length];
            in.readFully(data);

            queue.put(data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

    }

    @Override
    public void run(){
        while (!Thread.currentThread().isInterrupted()){
            receiveMessage();
        }
    }
}
