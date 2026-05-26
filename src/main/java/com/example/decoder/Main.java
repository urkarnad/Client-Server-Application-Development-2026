package com.example.decoder;

import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<byte[]> rawQueue = new ArrayBlockingQueue<>(100);
        BlockingQueue<Packet> decryptedQueue = new ArrayBlockingQueue<>(100);
        BlockingQueue<Packet> processedQueue = new ArrayBlockingQueue<>(100);
        BlockingQueue<byte[]> outQueue = new ArrayBlockingQueue<>(100);

        MockReceiver receiver = new MockReceiver(rawQueue);
        Decoder decoder = new Decoder(rawQueue, decryptedQueue);
        Processor processor = new Processor(decryptedQueue, processedQueue);
        Encoder encoder = new Encoder(processedQueue, outQueue);
        MockSender sender = new MockSender(outQueue);

        ExecutorService pool = Executors.newFixedThreadPool(5);
        pool.submit(receiver);
        pool.submit(decoder);
        pool.submit(processor);
        pool.submit(encoder);
        pool.submit(sender);

        Thread.sleep(5000);

        pool.shutdownNow();
        pool.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println("Server stopped :)");
    }
}
