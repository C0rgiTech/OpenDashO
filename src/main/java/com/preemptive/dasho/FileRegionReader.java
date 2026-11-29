package com.preemptive.dasho;

import com.preemptive.dasho.ByteBufferUtil;
import com.preemptive.dasho.ByteRangeCopier;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;

public class FileRegionReader
implements ByteRangeCopier {
    private final OpenOptionProvider optionProvider;
    private final int bufferSize;
    private final ByteBuffer buffer;
    private SeekableByteChannel channel;
    private long position;
    private boolean transferEnabled = true;

    public FileRegionReader(SeekableByteChannel param1, OpenOptionProvider param2) {
        this.channel = param1;
        this.optionProvider = param2;
        this.bufferSize = 65536;
        this.buffer = ByteBufferUtil.allocate(this.bufferSize);
    }

    @Override
    public void close() throws IOException {
        if (this.channel != null) {
            this.channel.close();
        }
    }

    @Override
    public void writeRangeTo(OutputStream param1, long param2, long param4) throws IOException {
        this.openChannel(param2);
        long v6 = 0L;
        while (v6 < param4) {
            ByteBufferUtil.clear(this.buffer);
            int v8 = (int)Math.min((long)this.bufferSize, param4 - v6);
            this.buffer.limit(v8);
            int v9 = this.channel.read(this.buffer);
            ByteBufferUtil.position(this.buffer, 0);
            ByteBufferUtil.writeTo(this.buffer, param1);
            v6 += (long)v9;
            this.position += (long)v9;
        }
    }

    private final void openChannel(long param1) throws IOException {
        if (this.channel == null) {
            this.channel = this.optionProvider.getChannel();
            this.position = 0L;
        }
        if (!this.transferEnabled) {
            this.openChannelAt(param1);
            return;
        }
        try {
            if (this.channel.position() == param1) return;
            this.channel.position(param1);
            this.position = param1;
            return;
        }
        catch (UnsupportedOperationException unsupportedOperationException) {
            this.transferEnabled = false;
            this.openChannelAt(param1);
            return;
        }
    }

    private final void openChannelAt(long param1) throws IOException {
        if (param1 < this.position) {
            this.channel.close();
            this.channel = this.optionProvider.getChannel();
            this.position = 0L;
        }
        if (this.position >= param1) return;
        long v3 = this.position;
        int v5 = 3;
        while (v5 > 0 && v3 < param1) {
            ByteBufferUtil.clear(this.buffer);
            int v6 = (int)Math.min((long)this.bufferSize, param1 - v3);
            this.buffer.limit(v6);
            long v7 = this.channel.read(this.buffer);
            if (v7 == 0L) {
                v5 += -1;
                continue;
            }
            if (v7 <= 0L) throw new IOException("EOF reached before SeekableByteChannel skip destination");
            v3 += v7;
            v5 = 3;
        }
        if (v5 <= 0) {
            throw new IOException("No progress made to reach SeekableByteChannel skip position " + (param1 - this.position));
        }
        this.position = param1;
    }

    public static interface OpenOptionProvider {
        public SeekableByteChannel getChannel() throws IOException;
    }
}

