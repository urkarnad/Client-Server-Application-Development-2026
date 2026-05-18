package com.example.decoder;


import org.apache.commons.codec.binary.Hex;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;


class EncoderTest {
    @Test
    void encode() throws Exception {
        Packet packet = new Packet((byte) 0x13, 1, new Message(2, 3, "meow"));
        byte[] encoded = Encoder.encode(packet);

        Assertions.assertEquals("13130000000000000001000000184a140000000200000003a699e436d6bdf1ed54d688e2f6808fb740fc", Hex.encodeHexString(encoded));
    }

}
