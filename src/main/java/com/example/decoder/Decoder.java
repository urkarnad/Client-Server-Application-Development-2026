package com.example.decoder;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.util.concurrent.BlockingQueue;

public class Decoder implements Runnable {
    private final BlockingQueue<byte[]> inputQueue;
    private final BlockingQueue<Packet> outputQueue;

    public Decoder(BlockingQueue<byte[]> inputQueue, BlockingQueue<Packet> outputQueue) {
        this.inputQueue = inputQueue;
        this.outputQueue = outputQueue;
    }

    @Override
    public void run(){
        while(!Thread.currentThread().isInterrupted()){
            try {
                byte[] rawMessage = inputQueue.take();
                outputQueue.put(decode(rawMessage));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.out.println("Decrypting error: " + e.getMessage());
            }
        }
    }

    public static Packet decode(byte[] input) throws Exception {
        ByteBuffer buffer = ByteBuffer.wrap(input);

        byte bMagic = buffer.get();
        if (bMagic != 0x13)
            throw new IllegalArgumentException("Invalid bMagic");

        byte bSrc = buffer.get();
        long bPktld = buffer.getLong();
        int wLen = buffer.getInt();

        short wCrc16 = buffer.getShort();
        ByteBuffer checkHeader = ByteBuffer.allocate(14);
        checkHeader.put(bMagic);
        checkHeader.put(bSrc);
        checkHeader.putLong(bPktld);
        checkHeader.putInt(wLen);
        if (Crc16.calculateCrc(checkHeader.array()) != wCrc16)
            throw new IllegalArgumentException("Invalid Crc header");

        byte[] msgBytes = new byte[wLen];

        buffer.get(msgBytes);

        short payloadCrc = buffer.getShort();
        if(Crc16.calculateCrc(msgBytes) != payloadCrc) {
            throw new IllegalArgumentException("Invalid Crc payload");
        }

        ByteBuffer msgBuffer = ByteBuffer.wrap(msgBytes);
        int cType = msgBuffer.getInt();
        int bUserId = msgBuffer.getInt();
        byte[] encryptedMessage = new byte[wLen - 8];
        msgBuffer.get(encryptedMessage);

        String message = new String(decrypt(encryptedMessage));

        return new Packet(bSrc, bPktld, new Message(cType, bUserId, message));
    }

    public static final byte[] KEY = "meowmeowmeowmeow".getBytes();

    private static byte[] decrypt(byte[] data) throws Exception {
        SecretKeySpec key = new SecretKeySpec(KEY, "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key);

        return cipher.doFinal(data);
    }
}
