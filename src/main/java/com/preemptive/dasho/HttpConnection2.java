package com.preemptive.dasho;

import com.preemptive.dasho.AbstractLifeCycle;
import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.BlockingAware;
import com.preemptive.dasho.ByteBufferPool;
import com.preemptive.dasho.ByteBufferUtil;
import com.preemptive.dasho.ChannelHandlerContext;
import com.preemptive.dasho.ChunkedStream;
import com.preemptive.dasho.Connector;
import com.preemptive.dasho.ContentParseCallback;
import com.preemptive.dasho.HttpCompliance;
import com.preemptive.dasho.HttpConfiguration;
import com.preemptive.dasho.HttpConnection;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.HttpHeaderValue;
import com.preemptive.dasho.HttpInput;
import com.preemptive.dasho.HttpMessageGenerator;
import com.preemptive.dasho.HttpParser;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.NetworkConnection;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ResponseContent;
import com.preemptive.dasho.UnexpectedEndOfInputException;
import com.preemptive.dasho.WriteFlusher;
import com.preemptive.dasho.ZipExtraField;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.WritePendingException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;
import org.eclipse.jetty.http.HttpHeader;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public class HttpConnection2
extends ChannelHandlerContext
implements Runnable,
ContentParseCallback,
WriteFlusher.FlushedListener,
ChunkedStream.ByteBufferSupplier,
ChunkedStream.ByteBufferConsumer {
    private static final Logger LOG = ResourceLoader.getLogger(HttpConnection2.class);
    public static final HttpFieldHeader CONNECTION_FIELD = new ZipExtraField(HttpHeader.CONNECTION, HttpHeaderValue.CLOSE.asString());
    private static final ThreadLocal<HttpConnection2> CURRENT_CONNECTION = new ThreadLocal();
    private final HttpConfiguration connector;
    private final Connector endPoint;
    private final ByteBufferPool bufferPool;
    private final HttpInput parser;
    private final HttpMessageGenerator generator;
    private final HttpConnection channel;
    private final HttpParser transport;
    private final AtomicInteger requestCount = new AtomicInteger();
    private volatile ByteBuffer aggregateBuffer = null;
    private final ReadCallback readCallback = new ReadCallback();
    private final WriteCallback2 writeCallback = new WriteCallback2();
    private final ParseCallback parseCallback = new ParseCallback();
    private final boolean secure;
    private final LongAdder bytesIn = new LongAdder();
    private final LongAdder bytesOut = new LongAdder();

    public static HttpConnection2 getCurrentConnection() {
        return CURRENT_CONNECTION.get();
    }

    public static HttpConnection2 setCurrentConnection(HttpConnection2 param0) {
        HttpConnection2 v1 = CURRENT_CONNECTION.get();
        CURRENT_CONNECTION.set(param0);
        return v1;
    }

    public HttpConnection2(HttpConfiguration param1, Connector param2, NetworkConnection param3, HttpCompliance param4, boolean param5) {
        super(param3, param2.getExecutor());
        this.connector = param1;
        this.endPoint = param2;
        this.bufferPool = this.endPoint.getDefaultConnectionFactory();
        this.generator = this.getGenerator();
        this.channel = this.getChannel();
        this.parser = this.channel.getConnection().getConnector();
        this.transport = this.newTransport(param4);
        this.secure = param5;
        if (LOG.isDebugEnabled()) {
            LOG.debug("New HTTP Connection {}", this);
        }
    }

    @Deprecated
    public HttpCompliance getConfiguration() {
        return this.transport.getCompliance();
    }

    public HttpConfiguration getHttpConfiguration() {
        return this.connector;
    }

    public boolean isOpen() {
        return this.secure;
    }

    public HttpMessageGenerator getGenerator() {
        return new HttpMessageGenerator(this.connector.getSendXPoweredBy(), this.connector.getSendDateHeader());
    }

    public HttpConnection getChannel() {
        return new HttpConnection(this, this.getEndPoint(), this.getHttpConfiguration(), this.getConnector(), this);
    }

    public HttpParser newTransport(HttpCompliance param1) {
        return new HttpParser(this.getTransportType(), this.getHttpConfiguration().getRequestHeaderSize(), param1);
    }

    public HttpParser.RequestHandler getTransportType() {
        return this.channel;
    }

    public Connector getEndPoint() {
        return this.endPoint;
    }

    public HttpParser getTransport() {
        return this.transport;
    }

    public HttpMessageGenerator getResponseGenerator() {
        return this.generator;
    }

    @Override
    public boolean isPersistent() {
        return this.getConnector().isOptimizedForDirectBuffers();
    }

    @Override
    public ByteBuffer getAggregateBuffer() {
        if (ByteBufferUtil.isEmpty(this.aggregateBuffer)) {
            ByteBuffer v1 = ByteBuffer.allocateDirect(this.aggregateBuffer.remaining());
            v1.put(this.aggregateBuffer);
            v1.flip();
            this.releaseAggregateBuffer();
            return v1;
        }
        return null;
    }

    @Override
    public void setAggregateBuffer(ByteBuffer param1) {
        ByteBufferUtil.contentEqualsRelative(this.takeAggregateBuffer(), param1);
    }

    @Override
    public void addBytesIn(long param1) throws IOException {
        this.channel.getParser().getHttpOutput().setContentLength(param1);
    }

    public final void releaseAggregateBuffer() {
        if (this.aggregateBuffer != null && !this.aggregateBuffer.hasRemaining()) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("releaseRequestBuffer {}", this);
            }
            ByteBuffer v1 = this.aggregateBuffer;
            this.aggregateBuffer = null;
            this.bufferPool.release(v1);
        }
    }

    public ByteBuffer takeAggregateBuffer() {
        if (this.aggregateBuffer == null) {
            this.aggregateBuffer = this.bufferPool.acquire(this.getInvokeMask(), false);
        }
        return this.aggregateBuffer;
    }

    public boolean isRequestComplete() {
        return ByteBufferUtil.hasArray(this.aggregateBuffer);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from handler try to handler catch block - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
   public void invokeChannelReadComplete() {
      if (LOG.isDebugEnabled()) {
         LOG.debug("{} onFillable enter {} {}", this, this.channel.getState(), ByteBufferUtil.toAsciiString(this.aggregateBuffer));
      }

      var v1 = setCurrentConnection(this);

      try {
         while (this.getConnector().isOpen()) {
            int v2 = this.getDefaultBufferSize();
            if (v2 < 0 && this.getConnector().isFillInterested()) {
               this.close();
            }

            boolean v3 = this.isSecureSupported();
            if (this.getConnector().getEndPoint() != this) {
               break;
            }

            if (v3) {
               boolean v4 = !this.channel.handle();
               if (v4 || this.getConnector().getEndPoint() != this) {
                  break;
               }
            } else {
               if (v2 == 0) {
                  this.invokeChannelActive();
                  break;
               }

               if (v2 < 0) {
                  if (this.channel.getState().isInDispatch()) {
                     this.getConnector().shutdownOutput2();
                  }
                  break;
               }
            }
         }
      } catch (Throwable var8) {
         if (LOG.isDebugEnabled()) {
            LOG.debug("{} caught exception {}", this, this.channel.getState(), var8);
         }

         ByteBufferUtil.rewind(this.aggregateBuffer);
         this.releaseAggregateBuffer();
         this.close();
      } finally {
         setCurrentConnection(v1);
         if (LOG.isDebugEnabled()) {
            LOG.debug("{} onFillable exit {} {}", this, this.channel.getState(), ByteBufferUtil.toAsciiString(this.aggregateBuffer));
         }
      }
   }

    public boolean isSecure() {
        if (this.transport.isResponse()) {
            throw new IllegalStateException("Parser is terminated: " + this.transport);
        }
        boolean v1 = false;
        do {
            if (!this.transport.isComplete()) return v1;
            int v2 = this.getDefaultBufferSize();
            v1 = this.isSecureSupported();
            if (v1) return v1;
            if (v2 <= 0) return v1;
        } while (!this.parser.isAsync());
        return v1;
    }

    private final int getDefaultBufferSize() {
        block8: {
            if (this.requestCount.get() > 0) {
                throw new IllegalStateException("fill with unconsumed content on " + this);
            }
            if (!ByteBufferUtil.hasArray(this.aggregateBuffer)) return 0;
            this.aggregateBuffer = this.takeAggregateBuffer();
            try {
                int v1 = this.getConnector().fill(this.aggregateBuffer);
                if (v1 == 0) {
                    v1 = this.getConnector().fill(this.aggregateBuffer);
                }
                if (v1 > 0) {
                    this.bytesIn.add(v1);
                } else if (v1 < 0) {
                    this.transport.reset();
                }
                if (LOG.isDebugEnabled()) {
                    LOG.debug("{} filled {} {}", this, v1, ByteBufferUtil.toAsciiString(this.aggregateBuffer));
                }
                return v1;
            }
            catch (IOException v1) {
                if (!LOG.isDebugEnabled()) break block8;
                LOG.debugThrowable(v1);
            }
        }
        this.transport.reset();
        return -1;
    }

    private final boolean isSecureSupported() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("{} parse {} {}", this, ByteBufferUtil.toAsciiString(this.aggregateBuffer));
        }
        boolean v1 = this.transport.parseContent(this.aggregateBuffer == null ? ByteBufferUtil.EMPTY_BUFFER : this.aggregateBuffer);
        if (LOG.isDebugEnabled()) {
            LOG.debug("{} parsed {} {}", this, v1, this.transport);
        }
        if (this.requestCount.get() != 0) return v1;
        this.releaseAggregateBuffer();
        return v1;
    }

    @Override
    public void onIdleExpired() {
        block16: {
            block17: {
                block15: {
                    block14: {
                        boolean v12;
            ChunkedStream v12c = null;
                        block13: {
                            block12: {
                                block11: {
                                    block10: {
                                        if (!this.isRemoved()) break block10;
                                        LOG.debug2("Pending read in onCompleted {} {}", this, this.getConnector());
                                        this.channel.onCloseFailure(new IOException("Pending read in onCompleted"));
                                        break block11;
                                    }
                                    v12c = (ChunkedStream)this.channel.getConnection().getAttribute("org.eclipse.jetty.server.HttpConnection.UPGRADE");
            if (this.channel.getParser().getStatus() != 101 || v12c == null) break block11;
                                    if (LOG.isDebugEnabled()) {
                                        LOG.debug("Upgrade from {} to {}", this, v12c);
                                    }
                                    break block12;
                                }
                                v12 = this.parser.isClosed();
                                if (!this.channel.isSuspended()) break block13;
                                this.transport.onClose();
                                break block14;
                            }
                            this.channel.getState().finishAsync();
                            this.getConnector().upgradeEndPoint(v12c);
                            this.channel.onClose();
                            this.transport.onBadMessage();
                            this.generator.reset();
                            if (this.requestCount.get() == 0) {
                                this.releaseAggregateBuffer();
                                return;
                            }
                            break block15;
                        }
                        if (this.generator.isStart() && !v12) {
                            if (LOG.isDebugEnabled()) {
                                LOG.debug("unconsumed input {} {}", this, this.transport);
                            }
                            this.channel.onCloseFailure(new IOException("unconsumed input"));
                        }
                    }
                    this.channel.onClose();
                    if (this.transport.isHeaderComplete()) break block16;
                    if (!this.generator.isStart()) break block17;
                    this.transport.onBadMessage();
                    break block16;
                }
                LOG.debug2("{} lingering content references?!?!", this);
                this.aggregateBuffer = null;
                this.requestCount.set(0);
                return;
            }
            this.transport.onClose();
        }
        this.generator.reset();
        if (HttpConnection2.getCurrentConnection() == this) return;
        if (!this.transport.isIdle()) {
            if (!this.getConnector().isOpen()) return;
            this.invokeChannelActive();
            return;
        }
        if (ByteBufferUtil.hasArray(this.aggregateBuffer)) {
            this.invokeChannelActive();
            return;
        }
        if (!this.getEndPoint().isRunning()) {
            this.getConnector().close();
            return;
        }
        try {
            this.executor().execute(this);
            return;
        }
        catch (RejectedExecutionException v2) {
            if (this.getEndPoint().isRunning()) {
                LOG.debug(v2);
            }
            LOG.fatal(v2);
        }
        this.getConnector().close();
    }

    public boolean handleFillInterestedFailure(Throwable param1) {
        return this.channel.onFail(param1);
    }

    @Override
    public void fillInterested() {
        super.fillInterested();
        if (this.isRequestComplete()) {
            this.invokeChannelActive();
        } else {
            this.executor().execute(this);
        }
    }

    @Override
    public void invokeChannelInactive() {
        super.invokeChannelInactive();
    }

    public void run() {
        this.invokeChannelReadComplete();
    }

    @Override
    public void parsed(ResponseContent.FileContent param1, boolean param2, ByteBuffer param3, boolean param4, AsyncOperationListener param5) {
        if (param1 == null) {
            if (!param4 && ByteBufferUtil.hasArray(param3)) {
                param5.onComplete();
                return;
            }
        } else if (this.channel.isSuspended()) {
            this.generator.setComplete(false);
        }
        if (!this.parseCallback.parse(param1, param2, param3, param4, param5)) return;
    }

    public final HttpInput.Content parseNext(ByteBuffer param1) {
        return new ParserResultCallback(param1);
    }

    @Override
    public void onWriteError(Throwable param1) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("abort {} {}", this, param1);
        }
        this.getConnector().close();
    }

    public void onFlushed() {
        this.getConnector().onDataAvailable(this.writeCallback);
    }

    public void onCompleted() {
        this.getConnector().removeConnection(this.readCallback);
    }

    public void onError(Throwable param1) {
        this.readCallback.onFailure(param1);
    }

    @Override
    public String getDescription() {
        return String.format("%CONNECTION_FIELD@%writeCallback[parseCallback=%CONNECTION_FIELD,connector=%CONNECTION_FIELD]=>%CONNECTION_FIELD", this.getClass().getSimpleName(), this.hashCode(), this.transport, this.generator, this.channel);
    }

    public static /* synthetic */ Logger access$getLog() {
        return LOG;
    }

    public static /* synthetic */ HttpConfiguration access$getHttpConfiguration(HttpConnection2 param0) {
        return param0.connector;
    }

    public static /* synthetic */ LongAdder access$getBytesOut(HttpConnection2 param0) {
        return param0.bytesOut;
    }

    private class ParseCallback
    extends AbstractLifeCycle {
        private ResponseContent.FileContent requestType;
        private boolean headRequest;
        private ByteBuffer contentBuffer;
        private boolean endOfInput;
        private AsyncOperationListener callback;
        private ByteBuffer directBuffer;
        private ByteBuffer heapBuffer;
        private boolean consumed;

        private ParseCallback() {
            super(true);
        }

        @Override
        public BlockingAware.BlockingBehavior getExecutorMode() {
            return this.callback.getExecutorMode();
        }

        private final boolean parse(ResponseContent.FileContent param1, boolean param2, ByteBuffer param3, boolean param4, AsyncOperationListener param5) {
            if (HttpConnection2.this.getEndPoint() != null) {
                this.requestType = param1;
                this.headRequest = param2;
                this.contentBuffer = param3;
                this.endOfInput = param4;
                this.callback = param5;
                this.directBuffer = null;
                this.consumed = false;
                if (!HttpConnection2.this.getEndPoint().isRunning()) return true;
                HttpConnection2.this.generator.setComplete(false);
                return true;
            }
            if (!this.isStarted()) {
                param5.onFailure(new WritePendingException());
                return false;
            }
            param5.onFailure(new UnexpectedEndOfInputException());
            return false;
        }

        /*
         * Exception decompiling
         */
        @Override
        public AbstractLifeCycle.LifeCycleState process() throws Exception {
            ByteBuffer v1 = this.contentBuffer == null ? ByteBufferUtil.EMPTY_BUFFER : this.contentBuffer;
            this.contentBuffer = null;
            boolean v2 = HttpConnection2.this.transport.parseContent(v1);
            this.completed();
            if (v2) {
                HttpConnection2.this.channel.handle();
            }
            return AbstractLifeCycle.LifeCycleState.SUCCEEDED;
        }

        private final AsyncOperationListener getCallback() {
            AsyncOperationListener v1 = this.callback;
            this.callback = null;
            this.requestType = null;
            this.contentBuffer = null;
            this.succeed();
            this.fail();
            return v1;
        }

        private final void succeed() {
            if (this.directBuffer != null) {
                HttpConnection2.this.bufferPool.release(this.directBuffer);
            }
            this.directBuffer = null;
        }

        private final void fail() {
            if (this.heapBuffer != null) {
                HttpConnection2.this.bufferPool.release(this.heapBuffer);
            }
            this.heapBuffer = null;
        }

        @Override
        public void completed() {
            this.getCallback().onComplete();
            if (this.consumed) {
                HttpConnection2.this.getConnector().shutdownOutput2();
            }
        }

        @Override
        public void failed(Throwable param1) {
            HttpConnection2.this.notifyHandlerRemoved(this.getCallback(), param1);
            if (this.consumed) {
                HttpConnection2.this.getConnector().shutdownOutput2();
            }
        }

        @Override
        public String toString() {
            return String.format("%CONNECTION_FIELD[transport=%CONNECTION_FIELD,cb=%CONNECTION_FIELD]", super.toString(), this.requestType, this.callback);
        }

    }

    private class WriteCallback2
    implements AsyncOperationListener {
        private WriteCallback2() {
        }

        @Override
        public void onComplete() {
            if (HttpConnection2.this.channel.getState().isIdle()) {
                HttpConnection2.this.channel.handle();
            }
        }

        @Override
        public void onFailure(Throwable param1) {
            if (HttpConnection2.this.parser.failAndClose(param1)) {
                HttpConnection2.this.channel.handle();
            }
        }

    }

    private class ReadCallback
    implements AsyncOperationListener {
        private ReadCallback() {
        }

        @Override
        public void onComplete() {
            HttpConnection2.this.parser.cancel();
        }

        @Override
        public void onFailure(Throwable param1) {
            HttpConnection2.this.parser.failAndClose(param1);
        }

        @Override
        public BlockingAware.BlockingBehavior getExecutorMode() {
            return BlockingAware.BlockingBehavior.NON_BLOCKING;
        }

    }

    private class ParserResultCallback
    extends HttpInput.Content {
        public ParserResultCallback(ByteBuffer param2) {
            super(param2);
            HttpConnection2.this.requestCount.incrementAndGet();
        }

        @Override
        public void onComplete() {
            if (HttpConnection2.this.requestCount.decrementAndGet() == 0) {
                HttpConnection2.this.releaseAggregateBuffer();
            }
        }

        @Override
        public void onFailure(Throwable param1) {
            this.onComplete();
        }
    }

    public static AtomicInteger access$getRequestCount(HttpConnection2 inst) {
        return inst.requestCount;
    }

    public static HttpInput access$getParser(HttpConnection2 inst) {
        return inst.parser;
    }

    public static HttpConnection access$getChannel(HttpConnection2 inst) {
        return inst.channel;
    }

    public static HttpMessageGenerator access$getResponseGenerator(HttpConnection2 inst) {
        return inst.generator;
    }

    public static ByteBufferPool access$getBufferPool(HttpConnection2 inst) {
        return inst.bufferPool;
    }
}
