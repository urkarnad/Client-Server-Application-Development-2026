package com.example.decoder;

import java.net.InetAddress;
import java.util.concurrent.BlockingQueue;


public class MockSender implements Sender, Runnable {
    private final BlockingQueue<byte[]> inputQueue;

    public MockSender(BlockingQueue<byte[]> inputQueue) {
        this.inputQueue = inputQueue;
    }

    @Override
    public void run(){
        while(!Thread.currentThread().isInterrupted()) {
            try {
                byte[] message = inputQueue.take();
                sendMessage(message, InetAddress.getLocalHost());
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.out.println("Sender error: " + e.getMessage());
            }
        }
    }

    @Override
    public void sendMessage(byte[] message, InetAddress target) {
        System.out.println("Send little kitty message to " + target + " meow meow ");
    }
}
