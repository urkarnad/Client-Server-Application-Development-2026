package com.example.decoder;

import java.util.Random;
import java.util.concurrent.BlockingQueue;


public class MockReceiver implements Receiver, Runnable{
    private final Random rand = new Random();
    private long packetId = 0;
    private final BlockingQueue<byte[]> queue;

    public MockReceiver(BlockingQueue<byte[]> queue) {
        this.queue = queue;
    }


    @Override
    public void run(){
        while(!Thread.currentThread().isInterrupted()) {
            receiveMessage();
        }
    }

    @Override
    public void receiveMessage() {
        try {
            Packet fakePacket = generatePacket();
            byte[] encoded = Encoder.encode(fakePacket);
            queue.put(encoded);
            Thread.sleep(500);
        }
        catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }
        catch (Exception e) {
            System.out.println("MockReceiver error: " + e.getMessage());
        }
    }

    private Packet generatePacket(){
        byte bSrc = (byte) rand.nextInt(255);
        long bPktId = packetId++;

        int cType = rand.nextInt(6);
        int bUserId = rand.nextInt(6767);
        String message = "some fake message from a little kitty-customer meow meow";

        Message msg = new Message(cType, bUserId, message);

        return new Packet(bSrc, bPktId, msg);
    }
}
