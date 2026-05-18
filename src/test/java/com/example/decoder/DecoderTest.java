package com.example.decoder;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;


class DecoderTest {
    @Test
    void decode() throws Exception {
        Packet original = new Packet((byte) 0x13, 1, new Message(2, 3, "meow"));
        byte[] encoded = Encoder.encode(original);
        Packet decoded = Decoder.decode(encoded);

        Assertions.assertEquals((byte) 0x13, decoded.bSrc);
        Assertions.assertEquals(1L, decoded.bPktId);
        Assertions.assertEquals(2, decoded.bMsg.cType);
        Assertions.assertEquals(3, decoded.bMsg.bUserId);
        Assertions.assertEquals("meow", decoded.bMsg.message);
    }
}
