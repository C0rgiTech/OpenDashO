package com.preemptive.dasho.support.io;

public final class ByteArrayReader {
    private final byte[] buffer;
    private int position;

    public ByteArrayReader(byte[] param1) {
        this.buffer = param1;
    }

    public int getPosition() {
        return this.position;
    }

    public void skip(int param1) {
        this.position += param1;
    }

    public int readUnsignedByte() {
        return this.buffer[this.position++] & 0xFF;
    }

    public int readInt() {
        return (this.buffer[this.position++] & 0xFF) << 24 | (this.buffer[this.position++] & 0xFF) << 16 | (this.buffer[this.position++] & 0xFF) << 8 | this.buffer[this.position++] & 0xFF;
    }

    public boolean isExhausted() {
        if (this.position < this.buffer.length) return false;
        return true;
    }
}
