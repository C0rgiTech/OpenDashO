package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AvailableLength;
import com.preemptive.dasho.ByteAccumulator;
import com.preemptive.dasho.BytecodeSink;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.LongAccumulator;
import com.preemptive.dasho.Preconditions3;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CoderResult;

public class OutputStreamBytecodeSink
implements BytecodeSink,
AvailableLength {
    private static final byte[] INSTANCE = new byte[]{13, 10};
    private final LongAccumulator outputStream;
    private final ByteAccumulator buffer;
    private final int count;
    private final CharsetEncoder encoder;
    private OutputStream encoderState;
    private ByteBuffer flags;

    public OutputStreamBytecodeSink(LongAccumulator param1, int param2, int param3, CharsetEncoder param4) {
        ArgumentAssertions.checkPositiveInt(param2, "Buffer size");
        ArgumentAssertions.checkNotNull(param1, "HTTP transport metrcis");
        this.outputStream = param1;
        this.buffer = new ByteAccumulator(param2);
        this.count = param3 >= 0 ? param3 : 0;
        this.encoder = param4;
    }

    public void writeTo(OutputStream param1) {
        this.encoderState = param1;
    }

    public boolean isOpen() {
        if (this.encoderState == null) return false;
        return true;
    }

    @Override
    public int available() {
        return this.buffer.getLength();
    }

    private final void writeBytes(byte[] param1, int param2, int param3) throws IOException {
        Preconditions3.checkNotNull(this.encoderState, "Output stream");
        this.encoderState.write(param1, param2, param3);
    }

    private final void flush2() throws IOException {
        if (this.encoderState != null) {
            this.encoderState.flush();
        }
    }

    private final void close() throws IOException {
        int v1 = this.buffer.getLength();
        if (v1 > 0) {
            this.writeBytes(this.buffer.toByteArray(), 0, v1);
            this.buffer.resetBuffer();
            this.outputStream.add(v1);
        }
    }

    @Override
    public void flush() throws IOException {
        this.close();
        this.flush2();
    }

    @Override
    public void encodeBytes(byte[] param1, int param2, int param3) throws IOException {
        if (param1 == null) {
            return;
        }
        if (param3 <= this.count && param3 <= this.buffer.getOffset()) {
            int v4 = this.buffer.getOffset() - this.buffer.getLength();
            if (param3 > v4) {
                this.close();
            }
            this.buffer.writeBytes(param1, param2, param3);
            return;
        }
        this.close();
        this.writeBytes(param1, param2, param3);
        this.outputStream.add(param3);
    }

    public void encodeByte(byte[] param1) throws IOException {
        if (param1 == null) {
            return;
        }
        this.encodeBytes(param1, 0, param1.length);
    }

    @Override
    public void writeByte(int param1) throws IOException {
        if (this.count > 0) {
            if (this.buffer.isReady()) {
                this.close();
            }
            this.buffer.setLength(param1);
        } else {
            this.close();
            this.encoderState.write(param1);
        }
    }

    @Override
    public void writeString(String param1) throws IOException {
        if (param1 == null) {
            return;
        }
        if (param1.length() > 0) {
            if (this.encoder == null) {
                for (int v2 = 0; v2 < param1.length(); ++v2) {
                    this.writeByte(param1.charAt(v2));
                }
            } else {
                CharBuffer v2 = CharBuffer.wrap(param1);
                this.putChars(v2);
            }
        }
        this.encodeByte(INSTANCE);
    }

    @Override
    public void writeEntry(GrowableCharBuffer param1) throws IOException {
        if (param1 == null) {
            return;
        }
        if (this.encoder != null) {
            CharBuffer v2 = CharBuffer.wrap(param1.getChars(), 0, param1.length());
            this.putChars(v2);
        } else {
            int v4;
            int v2 = 0;
            for (int v3 = param1.length(); v3 > 0; v2 += v4, v3 -= v4) {
                v4 = this.buffer.getOffset() - this.buffer.getLength();
                if ((v4 = Math.min(v4, v3)) > 0) {
                    this.buffer.appendTo(param1, v2, v4);
                }
                if (!this.buffer.isReady()) continue;
                this.close();
            }
        }
        this.encodeByte(INSTANCE);
    }

    private final void putChars(CharBuffer param1) throws IOException {
        if (!param1.hasRemaining()) {
            return;
        }
        if (this.flags == null) {
            this.flags = ByteBuffer.allocate(1024);
        }
        this.encoder.reset();
        while (true) {
            CoderResult v2;
            if (!param1.hasRemaining()) {
                v2 = this.encoder.flush(this.flags);
                this.handleCoderResult(v2);
                this.flags.clear();
                return;
            }
            v2 = this.encoder.encode(param1, this.flags, true);
            this.handleCoderResult(v2);
        }
    }

    private final void handleCoderResult(CoderResult param1) throws IOException {
        if (param1.isError()) {
            param1.throwException();
        }
        this.flags.flip();
        while (true) {
            if (!this.flags.hasRemaining()) {
                this.flags.compact();
                return;
            }
            this.writeByte(this.flags.get());
        }
    }
}

