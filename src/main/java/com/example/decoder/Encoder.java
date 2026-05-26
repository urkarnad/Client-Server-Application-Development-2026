package com.example.decoder;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.util.concurrent.BlockingQueue;


public class Encoder implements Runnable {
    private final BlockingQueue<Packet> inputQueue;
    private final BlockingQueue<byte[]> outputQueue;

    public Encoder(BlockingQueue<Packet> inputQueue, BlockingQueue<byte[]> outputQueue) {
        this.inputQueue = inputQueue;
        this.outputQueue = outputQueue;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Packet packet = inputQueue.take();
                outputQueue.put(encode(packet));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.out.println("Encrypting error: " + e.getMessage());
            }
        }
    }

    public static byte[] encode(Packet packet) throws Exception {
        byte bMagic = 0x13;

        byte[] encryptedMessage = encrypt(packet.bMsg.message.getBytes());
        int wLen = encryptedMessage.length + 8;

        ByteBuffer header = ByteBuffer.allocate(14);
        header.put(bMagic);
        header.put(packet.bSrc);
        header.putLong(packet.bPktId);
        header.putInt(wLen);

        short headerCrc16 = Crc16.calculateCrc(header.array());

        ByteBuffer payload = ByteBuffer.allocate(wLen);
        payload.putInt(packet.bMsg.cType);
        payload.putInt(packet.bMsg.bUserId);
        payload.put(encryptedMessage);

        short wCrc16Payload = Crc16.calculateCrc(payload.array());

        ByteBuffer buffer = ByteBuffer.allocate(16 + wLen + 2);
        buffer.put(header.array());
        buffer.putShort(headerCrc16);
        buffer.put(payload.array());
        buffer.putShort(wCrc16Payload);

        return buffer.array();
    }

    public static final byte[] KEY = "meowmeowmeowmeow".getBytes();

    private static byte[] encrypt(byte[] data) throws Exception {
        SecretKeySpec key = new SecretKeySpec(KEY, "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key);

        return cipher.doFinal(data);
    }
}
