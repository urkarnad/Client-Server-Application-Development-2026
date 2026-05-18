package com.example.decoder;


public class Packet {
    byte bSrc;
    long bPktId;
    Message bMsg;

    public Packet(byte bSrc, long bPktId, Message bMsg) {
        this.bSrc = bSrc;
        this.bPktId = bPktId;
        this.bMsg = bMsg;
    }
}
