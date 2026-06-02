package com.example.decoder;

import java.util.concurrent.BlockingQueue;


public class Processor implements Runnable {
    private final BlockingQueue<Packet> inputQueue;
    private final BlockingQueue<Packet> outputQueue;

    public Processor(BlockingQueue<Packet> inputQueue, BlockingQueue<Packet> outputQueue) {
        this.inputQueue = inputQueue;
        this.outputQueue = outputQueue;
    }

    @Override
    public void run(){
        while(!Thread.currentThread().isInterrupted()) {
            Packet packet = null;
            try {
                packet = inputQueue.take();
                process(packet.bMsg);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void process(Message message) {
        try {
            Message response = new Message(message.cType, message.bUserId, "OK :)");
            Packet responsePacket = new Packet((byte) 0, 0L, response);
            outputQueue.put(responsePacket);
        }
        catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }
}
