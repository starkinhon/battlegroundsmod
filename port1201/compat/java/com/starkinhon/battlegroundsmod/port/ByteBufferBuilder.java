package com.starkinhon.battlegroundsmod.port;

import com.mojang.blaze3d.vertex.BufferBuilder;

// Port 1.20.1: o ByteBufferBuilder da 1.21 (a memória de um BufferBuilder). No 1.20.1 o próprio BufferBuilder tem a
// memória; "new BufferBuilder(bytes, modo, formato)" vira VX.begin(bytes, modo, formato), que abre este mesmo buffer.
public class ByteBufferBuilder extends BufferBuilder implements AutoCloseable {
    public ByteBufferBuilder(int size) {
        super(size);
    }

    @Override
    public void close() {
        // a memória volta pro GC
    }
}
