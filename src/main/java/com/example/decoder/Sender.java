package com.example.decoder;

import java.net.InetAddress;


public interface Sender {
    void sendMessage(byte[] message, InetAddress target);
}
