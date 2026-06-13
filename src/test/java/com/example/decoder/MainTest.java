//package com.example.decoder;
//
//import org.junit.jupiter.api.Test;
//
//import java.util.concurrent.*;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//public class MainTest {
//
//    @Test
//    public void testMultipleThreadsSendMessages() throws InterruptedException {
//        BlockingQueue<byte[]> rawQueue = new ArrayBlockingQueue<>(100);
//        BlockingQueue<Packet> decryptedQueue = new ArrayBlockingQueue<>(100);
//        BlockingQueue<Packet> processedQueue = new ArrayBlockingQueue<>(100);
//        BlockingQueue<byte[]> outQueue = new ArrayBlockingQueue<>(100);
//
//        MockReceiver receiver = new MockReceiver(rawQueue);
//        Decoder decoder = new Decoder(rawQueue, decryptedQueue);
//        Processor processor = new Processor(decryptedQueue, processedQueue);
//        Encoder encoder = new Encoder(processedQueue, outQueue);
//
//        ExecutorService pool = Executors.newFixedThreadPool(5);
//        pool.submit(receiver);
//        pool.submit(decoder);
//        pool.submit(processor);
//        pool.submit(encoder);
//
//        int received = 0;
//        long deadline = System.currentTimeMillis() + 5000;
//
//        while (received < 10 && System.currentTimeMillis() < deadline) {
//            byte[] result = outQueue.poll(1, TimeUnit.SECONDS);
//            if (result != null) {
//                received++;
//                assertNotNull(result);
//                assertTrue(result.length > 0);
//            }
//        }
//
//        pool.shutdownNow();
//        pool.awaitTermination(5, TimeUnit.SECONDS);
//
//        assertEquals(10, received);
//    }
//}