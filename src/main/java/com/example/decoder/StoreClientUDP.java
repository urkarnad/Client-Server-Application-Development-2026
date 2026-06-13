package com.example.decoder;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.util.concurrent.atomic.AtomicLong;

public class StoreClientUDP {
    private final InetAddress serverAddress;
    private final int serverPort;
    private final String name;
    private final DatagramSocket socket;

    private final AtomicLong pktIdCounter = new AtomicLong(1);

    public StoreClientUDP(String host, int port, String name) throws Exception {
        this.serverAddress = InetAddress.getByName(host);
        this.serverPort = port;
        this.name = name;
        this.socket = new DatagramSocket();
        this.socket.setSoTimeout(1000);
    }

    public Packet send(Packet packet) throws Exception {
        long pktId = pktIdCounter.getAndIncrement();
        Packet outPacket = new Packet(packet.bSrc, pktId, packet.bMsg);
        byte[] data = Encoder.encode(outPacket);

        DatagramPacket datagram = new DatagramPacket(data, data.length, serverAddress, serverPort);

        for (int attempt = 1; attempt <= 5; attempt++) {
            try {
                System.out.println(name + "sending pktId=" + pktId + " attempt=" + attempt + "/5");

                socket.send(datagram);

                byte[] buffer = new byte[65535];
                DatagramPacket response = new DatagramPacket(buffer, buffer.length);
                socket.receive(response);

                byte[] responseData = new byte[response.getLength()];
                System.arraycopy(response.getData(),0, responseData, 0, response.getLength());
                Packet responsePacket = Decoder.decode(responseData);

                if (responsePacket.bPktId == pktId) {
                    return responsePacket;
                }

            } catch (SocketTimeoutException e) {
                System.out.println(name + " Timeout for pktId=" + pktId);
            }
        }
        throw new IOException(name + " Failed to deliver pktId=" + pktId);
    }

    public void close() {
        socket.close();
    }
}
