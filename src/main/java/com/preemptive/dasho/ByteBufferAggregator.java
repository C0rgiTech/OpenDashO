package com.preemptive.dasho;

import com.preemptive.dasho.ByteBufferPool;
import com.preemptive.dasho.GzipDecoder;
import com.preemptive.dasho.HttpInput;
import java.nio.ByteBuffer;
import org.eclipse.jetty.util.component.Destroyable;

public class ByteBufferAggregator
implements HttpInput.ContentInterceptor,
Destroyable {
    private final AggregateBufferWriter writer;
    private ByteBuffer pendingBuffer;

    public ByteBufferAggregator(ByteBufferPool param1, int param2) {
        this.writer = new AggregateBufferWriter(param1, param2);
    }

    @Override
    public HttpInput.Content intercept(HttpInput.Content param1) {
        this.writer.complete(param1.getByteBuffer());
        final ByteBuffer v2 = this.pendingBuffer;
        if (v2 == null) {
            return null;
        }
        return new HttpInput.Content(v2){

            @Override
            public void onComplete() {
                ByteBufferAggregator.this.writer.queueBuffer(v2);
            }

            @Override
            public void onFailure(Throwable param1) {
                ByteBufferAggregator.this.writer.queueBuffer(v2);
            }
        };
    }

    @Override
    public void destroy() {
        this.writer.destroy();
    }

    public static /* synthetic */ ByteBuffer setPendingBuffer(ByteBufferAggregator param0, ByteBuffer param1) {
        param0.pendingBuffer = param1;
        return param1;
    }

    private class AggregateBufferWriter
    extends GzipDecoder {
        private AggregateBufferWriter(ByteBufferPool param2, int param3) {
            super(param2, param3);
        }

        @Override
        public boolean addInput(ByteBuffer param1) {
            ByteBufferAggregator.setPendingBuffer(ByteBufferAggregator.this, param1);
            return true;
        }

        @Override
        public void complete(ByteBuffer param1) {
            ByteBufferAggregator.setPendingBuffer(ByteBufferAggregator.this, null);
            super.complete(param1);
        }

    }
}

