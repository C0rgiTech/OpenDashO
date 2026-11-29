package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.io.AvailableLength;
import com.preemptive.dasho.support.io.ByteAccumulator;
import com.preemptive.dasho.support.io.GrowableCharBuffer;
import com.preemptive.dasho.support.collections.LongAccumulator;
import com.preemptive.dasho.support.logging.MessageCharacterCodingException;
import com.preemptive.dasho.support.validation.Preconditions3;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CoderResult;

public class SessionInputBufferImpl
implements SessionInputBuffer,
AvailableLength {
    private final LongAccumulator metrics;
    private final byte[] buffer;
    private final ByteAccumulator byteBuffer;
    private final int bufferSize;
    private final MessageConstraints decoder;
    private final CharsetDecoder charsetDecoder;
    private InputStream inputStream;
    private int bufferPos;
    private int bufferLen;
    private CharBuffer charBuffer;

    public SessionInputBufferImpl(LongAccumulator param1, int param2, int param3, MessageConstraints param4, CharsetDecoder param5) {
        ArgumentAssertions.checkNotNull(param1, "HTTP transport metrcis");
        ArgumentAssertions.checkPositiveInt(param2, "Buffer size");
        this.metrics = param1;
        this.buffer = new byte[param2];
        this.bufferPos = 0;
        this.bufferLen = 0;
        this.bufferSize = param3 >= 0 ? param3 : 512;
        this.decoder = param4 != null ? param4 : MessageConstraints.DEFAULT;
        this.byteBuffer = new ByteAccumulator(param2);
        this.charsetDecoder = param5;
    }

    public void bindStream(InputStream param1) {
        this.inputStream = param1;
    }

    public boolean isBound() {
        if (this.inputStream == null) return false;
        return true;
    }

    @Override
    public int available() {
        return this.bufferLen - this.bufferPos;
    }

    private final int readFromStream(byte[] param1, int param2, int param3) throws IOException {
        Preconditions3.checkNotNull(this.inputStream, "Input stream");
        return this.inputStream.read(param1, param2, param3);
    }

    public int fillBuffer() throws IOException {
        int v3;
        int v2;
        int v1;
        if (this.bufferPos > 0) {
            v1 = this.bufferLen - this.bufferPos;
            if (v1 > 0) {
                System.arraycopy(this.buffer, this.bufferPos, this.buffer, 0, v1);
            }
            this.bufferPos = 0;
            this.bufferLen = v1;
        }
        if ((v1 = this.readFromStream(this.buffer, v2 = this.bufferLen, v3 = this.buffer.length - v2)) == -1) {
            return -1;
        }
        this.bufferLen = v2 + v1;
        this.metrics.add(v1);
        return v1;
    }

    public boolean hasBufferedData() {
        if (this.bufferPos >= this.bufferLen) return false;
        return true;
    }

    public void clearBuffer() {
        this.bufferPos = 0;
        this.bufferLen = 0;
    }

    @Override
    public int read() throws IOException {
        while (!this.hasBufferedData()) {
            int v1 = this.fillBuffer();
            if (v1 != -1) continue;
            return -1;
        }
        return this.buffer[this.bufferPos++] & 0xFF;
    }

    @Override
    public int read(byte[] param1, int param2, int param3) throws IOException {
        if (param1 == null) {
            return 0;
        } else if (this.hasBufferedData()) {
            int v7 = Math.min(param3, this.bufferLen - this.bufferPos);
            System.arraycopy(this.buffer, this.bufferPos, param1, param2, v7);
            this.bufferPos += v7;
            return v7;
        } else if (param3 > this.bufferSize) {
            int v6 = this.readFromStream(param1, param2, param3);
            if (v6 > 0) {
                this.metrics.add(v6);
            }
            return v6;
        } else {
            while (!this.hasBufferedData()) {
                int v4 = this.fillBuffer();
                if (v4 == -1) {
                    return -1;
                }
            }
            int v5 = Math.min(param3, this.bufferLen - this.bufferPos);
            System.arraycopy(this.buffer, this.bufferPos, param1, param2, v5);
            this.bufferPos += v5;
            return v5;
        }
    }

    @Override
   public int readLine(GrowableCharBuffer param1) throws IOException {
      ArgumentAssertions.checkNotNull(param1, "Char array buffer");
      int v2 = this.decoder.getMaxLineLength();
      int v3 = 0;
      boolean v4 = true;

      while (v4) {
         int v5 = -1;

         for (int v6 = this.bufferPos; v6 < this.bufferLen; v6++) {
            if (this.buffer[v6] == 10) {
               v5 = v6;
               break;
            }
         }

         if (v2 > 0) {
            int var7 = this.byteBuffer.getLength() + (v5 >= 0 ? v5 : this.bufferLen) - this.bufferPos;
            if (var7 >= v2) {
               throw new MessageCharacterCodingException("Maximum line length limit exceeded");
            }
         }

         if (v5 != -1) {
            if (this.byteBuffer.isEmpty()) {
               return this.readLineFromBuffer(param1, v5);
            }

            v4 = false;
            int var8 = v5 + 1 - this.bufferPos;
            this.byteBuffer.writeBytes(this.buffer, this.bufferPos, var8);
            this.bufferPos = v5 + 1;
         } else {
            if (this.hasBufferedData()) {
               int var9 = this.bufferLen - this.bufferPos;
               this.byteBuffer.writeBytes(this.buffer, this.bufferPos, var9);
               this.bufferPos = this.bufferLen;
            }

            v3 = this.fillBuffer();
            if (v3 == -1) {
               v4 = false;
            }
         }
      }

      return v3 == -1 && this.byteBuffer.isEmpty() ? -1 : this.fillLineBuffer(param1);
   }

    private final int fillLineBuffer(GrowableCharBuffer param1) throws IOException {
        int v2 = this.byteBuffer.getLength();
        if (v2 > 0) {
            if (this.byteBuffer.toInt(v2 - 1) == 10) {
                v2 += -1;
            }
            if (v2 > 0 && this.byteBuffer.toInt(v2 - 1) == 13) {
                v2 += -1;
            }
        }
        if (this.charsetDecoder == null) {
            param1.appendCoderResult(this.byteBuffer, 0, v2);
        } else {
            ByteBuffer v3 = ByteBuffer.wrap(this.byteBuffer.toByteArray(), 0, v2);
            v2 = this.appendDecoded(param1, v3);
        }
        this.byteBuffer.resetBuffer();
        return v2;
    }

    private final int readLineFromBuffer(GrowableCharBuffer param1, int param2) throws IOException {
        int v3 = param2;
        int v4 = this.bufferPos;
        this.bufferPos = v3 + 1;
        if (v3 > v4 && this.buffer[v3 - 1] == 13) {
            v3 += -1;
        }
        int v5 = v3 - v4;
        if (this.charsetDecoder != null) {
            ByteBuffer v6 = ByteBuffer.wrap(this.buffer, v4, v5);
            return this.appendDecoded(param1, v6);
        }
        param1.appendBytes(this.buffer, v4, v5);
        return v5;
    }

    private final int appendDecoded(GrowableCharBuffer param1, ByteBuffer param2) throws IOException {
        if (!param2.hasRemaining()) {
            return 0;
        }
        if (this.charBuffer == null) {
            this.charBuffer = CharBuffer.allocate(1024);
        }
        this.charsetDecoder.reset();
        int v3 = 0;
        while (true) {
            CoderResult v4;
            if (!param2.hasRemaining()) {
                v4 = this.charsetDecoder.flush(this.charBuffer);
                this.charBuffer.clear();
                return v3 += this.handleCoderResult(v4, param1, param2);
            }
            v4 = this.charsetDecoder.decode(param2, this.charBuffer, true);
            v3 += this.handleCoderResult(v4, param1, param2);
        }
    }

    private final int handleCoderResult(CoderResult param1, GrowableCharBuffer param2, ByteBuffer param3) throws IOException {
        if (param1.isError()) {
            param1.throwException();
        }
        this.charBuffer.flip();
        int v4 = this.charBuffer.remaining();
        while (true) {
            if (!this.charBuffer.hasRemaining()) {
                this.charBuffer.compact();
                return v4;
            }
            param2.appendChar(this.charBuffer.get());
        }
    }
}
