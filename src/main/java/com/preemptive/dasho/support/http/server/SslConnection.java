package com.preemptive.dasho.support.http.server;
import com.preemptive.dasho.support.text.StringCache;


import com.preemptive.dasho.support.concurrent.AsyncOperationListener;
import com.preemptive.dasho.support.concurrent.BlockingAware;
import com.preemptive.dasho.support.io.ByteBufferPool;
import com.preemptive.dasho.support.io.ByteBufferUtil;
import com.preemptive.dasho.support.io.ChannelHandlerContext;
import com.preemptive.dasho.support.http.ChunkedStream;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.NetworkConnection;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.ToIntFunction;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLEngineResult;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLSession;
import org.eclipse.jetty.io.ssl.Event;
import org.eclipse.jetty.io.ssl.SslHandshakeListener;

public class SslConnection
extends ChannelHandlerContext
implements ChunkedStream.ByteBufferConsumer {
    private static final Logger LOG = ResourceLoader.getLogger(SslConnection.class);
    private final AtomicReference<HandshakeState> handshakeState = new AtomicReference<HandshakeState>(HandshakeState.INITIAL);
    private final List<SslHandshakeListener> handshakeListeners = new ArrayList<SslHandshakeListener>();
    private final AtomicLong bytesIn = new AtomicLong();
    private final AtomicLong bytesOut = new AtomicLong();
    private final ByteBufferPool bufferPool;
    private final SSLEngine engine;
    private final SslEndPoint sslEndPoint;
    private ByteBuffer decryptedInBuffer;
    private ByteBuffer encryptedInBuffer;
    private ByteBuffer encryptedOutBuffer;
    private final boolean requireClose;
    private final boolean allowMissingCloseMessage;
    private boolean closeMessageAllowed;
    private int flushStatus = -1;
    private boolean handshakeFailed;
    private boolean peerClosed;
    private FlushState flushState = FlushState.IDLE;
    private FillState fillState = FillState.IDLE;
    private boolean pendingHandshake;
    private final Runnable runFillable = new NamedRunnable("runFillable"){

        public void run() {
            SslConnection.this.sslEndPoint.getConnectionListener().fillable();
        }

        @Override
        public BlockingAware.BlockingBehavior getExecutorMode() {
            return SslConnection.this.sslEndPoint.getConnectionListener().getState();
        }
    };
    private final AsyncOperationListener readCallback = new AsyncOperationListener(){

        @Override
        public void onComplete() {
            SslConnection.this.invokeChannelReadComplete();
        }

        @Override
        public void onFailure(Throwable param1) {
            SslConnection.this.onFillInterestedFailed(param1);
        }

        @Override
        public BlockingAware.BlockingBehavior getExecutorMode() {
            return SslConnection.this.getSslEndPoint().getConnectionListener().getState();
        }

        public String toString() {
            return String.format("SSLC.NBReadCB@%x{%s}", SslConnection.this.hashCode(), SslConnection.this);
        }
    };

    public SslConnection(ByteBufferPool param1, Executor param2, NetworkConnection param3, SSLEngine param4, boolean param5, boolean param6) {
        super(param3, param2);
        this.bufferPool = param1;
        this.engine = param4;
        this.sslEndPoint = this.newSslEndPoint();
        this.requireClose = param5;
        this.allowMissingCloseMessage = param6;
    }

    public void addHandshakeListener(SslHandshakeListener param1) {
        this.handshakeListeners.add(param1);
    }

    public SslEndPoint newSslEndPoint() {
        return new SslEndPoint();
    }

    public SslEndPoint getSslEndPoint() {
        return this.sslEndPoint;
    }

    public boolean isCloseMessageAllowed() {
        return this.closeMessageAllowed;
    }

    public void setCloseMessageAllowed(boolean param1) {
        this.closeMessageAllowed = param1;
    }

    public int getFlushStatus() {
        return this.flushStatus;
    }

    public void setFlushStatus(int param1) {
        this.flushStatus = param1;
    }

    public boolean isPeerClosed() {
        return this.peerClosed;
    }

    private final boolean isHandshakeInitial() {
        if (this.handshakeState.get() != HandshakeState.INITIAL) return false;
        return true;
    }

    private final boolean isHandshakeSucceeded() {
        return this.handshakeState.get() == HandshakeState.SUCCEEDED;
    }

    private final boolean isHandshakeComplete() {
        HandshakeState v1 = this.handshakeState.get();
        if (v1 == HandshakeState.SUCCEEDED) return true;
        if (v1 != HandshakeState.FAILED) return false;
        return true;
    }

    private final int getApplicationBufferSize() {
        return this.getSessionBufferSize(SSLSession::getApplicationBufferSize);
    }

    private final int getPacketBufferSize() {
        return this.getSessionBufferSize(SSLSession::getPacketBufferSize);
    }

    private final int getSessionBufferSize(ToIntFunction<SSLSession> param1) {
        SSLSession v2 = this.engine.getHandshakeSession();
        SSLSession v3 = this.engine.getSession();
        int v4 = param1.applyAsInt(v3);
        if (v2 == null || v2 == v3) {
            return v4;
        }
        int v5 = param1.applyAsInt(v2);
        return Math.max(v5, v4);
    }

    private final void ensureEncryptedInBuffer() {
        if (this.encryptedInBuffer == null) {
            this.encryptedInBuffer = this.bufferPool.acquire(this.getPacketBufferSize(), this.requireClose);
        }
    }

    private final void ensureEncryptedOutBuffer() {
        if (this.encryptedOutBuffer == null) {
            this.encryptedOutBuffer = this.bufferPool.acquire(this.getPacketBufferSize(), this.requireClose);
        }
    }

    @Override
    public void setAggregateBuffer(ByteBuffer param1) {
        this.ensureEncryptedInBuffer();
        ByteBufferUtil.contentEqualsRelative(this.encryptedInBuffer, param1);
    }

    @Override
    public void fillInterested() {
        super.fillInterested();
        this.getSslEndPoint().getEndPoint().fillInterested();
    }

    @Override
    public void invokeChannelInactive() {
        this.sslEndPoint.getEndPoint().invokeChannelInactive();
        super.invokeChannelInactive();
    }

    @Override
    public void close() {
        this.getSslEndPoint().getEndPoint().close();
    }

    @Override
    public boolean isFillInterested() {
        return this.getSslEndPoint().getEndPoint().isFillInterested();
    }

    @Override
    public void invokeChannelReadComplete() {
        if (LOG.isDebugEnabled()) {
            LOG.debug(">c.onFillable {}", this);
        }
        if (this.sslEndPoint.isClosed()) {
            this.sslEndPoint.close();
        }
        this.sslEndPoint.onFillable();
        if (!LOG.isDebugEnabled()) return;
        LOG.debug("<c.onFillable {}", this);
    }

    @Override
    public void onFillInterestedFailed(Throwable param1) {
        this.sslEndPoint.onFillInterestedFailed(param1 == null ? new IOException() : param1);
    }

    public SSLEngineResult wrap(SSLEngine param1, ByteBuffer[] param2, ByteBuffer param3) throws SSLException {
        return param1.wrap(param2, param3);
    }

    public SSLEngineResult unwrap(SSLEngine param1, ByteBuffer param2, ByteBuffer param3) throws SSLException {
        return param1.unwrap(param2, param3);
    }

    @Override
    public String getDescription() {
        ByteBuffer v1 = this.encryptedInBuffer;
        int v2 = v1 == null ? -1 : v1.remaining();
        v1 = this.encryptedOutBuffer;
        int v3 = v1 == null ? -1 : v1.remaining();
        v1 = this.decryptedInBuffer;
        int v4 = v1 == null ? -1 : v1.remaining();
        var v5 = this.sslEndPoint.getEndPoint();
        return String.format("%s@%x{%s,eio=%d/%d,di=%d,fill=%s,flush=%s}~>%s=>%s", new Object[]{this.getClass().getSimpleName(), this.hashCode(), this.engine.getHandshakeStatus(), v2, v3, v4, this.fillState, this.flushState, this.sslEndPoint.getTypeName(), v5 instanceof ChannelHandlerContext ? ((ChannelHandlerContext)v5).getDescription() : v5});
    }

    private final void releaseEncryptedInBuffer() {
        if (this.encryptedInBuffer != null && !this.encryptedInBuffer.hasRemaining()) {
            this.bufferPool.release(this.encryptedInBuffer);
            this.encryptedInBuffer = null;
        }
    }

    public void releaseDecryptedInBuffer() {
        if (this.decryptedInBuffer != null && !this.decryptedInBuffer.hasRemaining()) {
            this.bufferPool.release(this.decryptedInBuffer);
            this.decryptedInBuffer = null;
        }
    }

    private final void releaseEncryptedOutBuffer() {
        if (!Thread.holdsLock(this.sslEndPoint)) {
            throw new IllegalStateException();
        }
        if (this.encryptedOutBuffer == null) return;
        if (this.encryptedOutBuffer.hasRemaining()) return;
        this.bufferPool.release(this.encryptedOutBuffer);
        this.encryptedOutBuffer = null;
    }

    public int read(ByteBuffer param1) throws IOException {
        return this.getConnector().fill(param1);
    }

    public boolean flush(ByteBuffer param1) throws IOException {
        return this.getConnector().flush(param1);
    }

    public static /* synthetic */ FillState setFillState(SslConnection param0, FillState param1) {
        param0.fillState = param1;
        return param1;
    }

    public static /* synthetic */ FlushState setFlushState(SslConnection param0, FlushState param1) {
        param0.flushState = param1;
        return param1;
    }

    public static /* synthetic */ void accessUpdateHandshakeState(SslConnection param0) {
        param0.ensureEncryptedInBuffer();
    }

    public static /* synthetic */ ByteBuffer setDecryptedInBuffer(SslConnection param0, ByteBuffer param1) {
        param0.decryptedInBuffer = param1;
        return param1;
    }

    public static /* synthetic */ boolean accessAllowMissingCloseMessage(SslConnection param0) {
        return param0.allowMissingCloseMessage;
    }

    public static /* synthetic */ ByteBufferPool accessBufferPool(SslConnection param0) {
        return param0.bufferPool;
    }

    public static /* synthetic */ ByteBuffer accessEncryptedInBuffer(SslConnection param0) {
        return param0.encryptedInBuffer;
    }

    public static /* synthetic */ AtomicLong accessBytesIn(SslConnection param0) {
        return param0.bytesIn;
    }

    public static /* synthetic */ boolean accessIsHandshakeInitial(SslConnection param0) {
        return param0.isHandshakeInitial();
    }

    public static /* synthetic */ boolean setPendingHandshake(SslConnection param0, boolean param1) {
        param0.pendingHandshake = param1;
        return param1;
    }

    public static /* synthetic */ Executor accessExecutorFirst(SslConnection param0) {
        return param0.executor();
    }

    public static /* synthetic */ void accessReleaseEncryptedInBuffer(SslConnection param0) {
        param0.releaseEncryptedInBuffer();
    }

    public static /* synthetic */ Executor accessExecutorSecond(SslConnection param0) {
        return param0.executor();
    }

    public static /* synthetic */ boolean accessHandshakeFailed(SslConnection param0) {
        return param0.pendingHandshake;
    }

    public static /* synthetic */ Runnable accessRunFillable(SslConnection param0) {
        return param0.runFillable;
    }

    public static /* synthetic */ Executor accessExecutorThird(SslConnection param0) {
        return param0.executor();
    }

    public static /* synthetic */ AtomicLong accessBytesOut(SslConnection param0) {
        return param0.bytesOut;
    }

    public static /* synthetic */ int accessPacketBufferSize(SslConnection param0) {
        return param0.getPacketBufferSize();
    }

    public static /* synthetic */ void accessEnsureEncryptedOutBuffer(SslConnection param0) {
        param0.ensureEncryptedOutBuffer();
    }

    public static /* synthetic */ boolean setHandshakeFailed(SslConnection param0, boolean param1) {
        param0.handshakeFailed = param1;
        return param1;
    }

    public static /* synthetic */ List accessHandshakeListeners(SslConnection param0) {
        return param0.handshakeListeners;
    }

    public static /* synthetic */ Logger accessLog() {
        return LOG;
    }

    public static /* synthetic */ SslEndPoint accessNewSslEndPoint(SslConnection param0) {
        return param0.sslEndPoint;
    }

    public static /* synthetic */ FlushState accessFlushState(SslConnection param0) {
        return param0.flushState;
    }

    public static /* synthetic */ FillState accessFillState(SslConnection param0) {
        return param0.fillState;
    }

    public static /* synthetic */ ByteBuffer accessDecryptedInBuffer(SslConnection param0) {
        return param0.decryptedInBuffer;
    }

    public static /* synthetic */ ByteBuffer accessEncryptedOutBuffer(SslConnection param0) {
        return param0.encryptedOutBuffer;
    }

    public static /* synthetic */ SSLEngine accessEngine(SslConnection param0) {
        return param0.engine;
    }

    public class SslEndPoint
    extends AbstractConnection {
        private final AsyncOperationListener fillCallback;
        private Throwable failure;

        public SslEndPoint() {
            super(null);
            this.fillCallback = new IncompleteWriteCallback();
            SslConnection.this.releaseEncryptedInBuffer();
        }

        @Override
        public long getCreatedTimestamp() {
            return SslConnection.this.getConnector().getCreatedTimestamp();
        }

        @Override
        public void setCreatedTime(long param1) {
            SslConnection.this.getConnector().setCreatedTime(param1);
        }

        @Override
        public boolean isOpen() {
            return SslConnection.this.getConnector().isOpen();
        }

        @Override
        public InetSocketAddress getRemoteSocketAddress2() {
            return SslConnection.this.getConnector().getRemoteSocketAddress2();
        }

        @Override
        public InetSocketAddress getRemoteSocketAddress() {
            return SslConnection.this.getConnector().getRemoteSocketAddress();
        }

        @Override
        public WriteFlusher getWriteFlusher() {
            return super.getWriteFlusher();
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         * Converted monitor instructions to comments
         * Lifted jumps to return sites
         */
        @Override
        public void onFillable() {
            try {
                SslEndPoint v1 = SslConnection.this.sslEndPoint;
                // MONITORENTER : v1
                if (LOG.isDebugEnabled()) {
                    LOG.debug("onFillable {}", SslConnection.this);
                }
                SslConnection.setFillState(SslConnection.this, FillState.IDLE);
                boolean v2 = SslConnection.this.flushState == FlushState.WAIT_FOR_FILL;
                // MONITOREXIT : v1
                this.getConnectionListener().fillable();
                if (!v2) return;
                v1 = SslConnection.this.sslEndPoint;
                // MONITORENTER : v1
                v2 = SslConnection.this.flushState == FlushState.WAIT_FOR_FILL;
                // MONITOREXIT : v1
                if (!v2) return;
                this.fill(ByteBufferUtil.EMPTY_BUFFER);
                return;
            }
            catch (Throwable v2) {
                this.closeWithCause(v2);
                return;
            }
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        public void onFillInterestedFailed(Throwable param1) {
            boolean v2 = false;
            SslEndPoint v3 = SslConnection.this.sslEndPoint;
            synchronized (v3) {
                if (LOG.isDebugEnabled()) {
                    LOG.debug("onFillableFail {}", SslConnection.this, param1);
                }
                SslConnection.setFillState(SslConnection.this, FillState.IDLE);
                if (SslConnection.this.flushState == FlushState.WAIT_FOR_FILL) {
                    SslConnection.setFlushState(SslConnection.this, FlushState.IDLE);
                    v2 = true;
                }
            }
            this.getConnectionListener().onFail(param1);
            if (!v2) return;
            if (this.getWriteFlusher().onFail(param1)) return;
            this.closeWithCause(param1);
        }

        @Override
        public void setConnection(ChunkedStream param1) {
            if (param1 instanceof ChannelHandlerContext) {
                ChannelHandlerContext v2 = (ChannelHandlerContext)param1;
                int v3 = SslConnection.this.getApplicationBufferSize();
                if (v2.getInvokeMask() < v3) {
                    v2.setInvokeMask(v3);
                }
            }
            super.setConnection(param1);
        }

        /*
         * Exception decompiling
         */
        @Override
      public int fill(ByteBuffer param1) throws IOException {
         try {
            synchronized (SslConnection.this.sslEndPoint) {
               if (SslConnection.LOG.isDebugEnabled()) {
                  SslConnection.LOG.debug(">fill {}", SslConnection.this);
               }

               int v3 = -2;
               boolean var21 = false /* VF: Semaphore variable */;

               label1190: {
                  int var32;
                  label1191: {
                     label1192: {
                        label1193: {
                           label1194: {
                              int var38;
                              label1195: {
                                 label1196: {
                                    label1197: {
                                       label1198: {
                                          try {
                                             var21 = true;
                                             if (SslConnection.this.fillState != SslConnection.FillState.IDLE) {
                                                v3 = 0;
                                                boolean var33 = false;
                                                var21 = false;
                                                break label1190;
                                             }

                                             if (ByteBufferUtil.isEmpty(SslConnection.this.decryptedInBuffer)) {
                                                var32 = v3 = ByteBufferUtil.contentEqualsRelative(param1, SslConnection.this.decryptedInBuffer);
                                                var21 = false;
                                                break label1191;
                                             }

                                             label1161:
                                             while (true) {
                                                SSLEngineResult.HandshakeStatus v4 = SslConnection.this.engine.getHandshakeStatus();
                                                if (SslConnection.LOG.isDebugEnabled()) {
                                                   SslConnection.LOG.debug("fill {}", v4);
                                                }

                                                switch (v4) {
                                                   case NEED_UNWRAP:
                                                   case NOT_HANDSHAKING:
                                                      SslConnection.this.ensureEncryptedInBuffer();
                                                      int var37 = SslConnection.this.getApplicationBufferSize();
                                                      ByteBuffer var35;
                                                      if (SslConnection.this.decryptedInBuffer == null) {
                                                         if (ByteBufferUtil.hashCode(param1) > var37) {
                                                            var35 = param1;
                                                         } else {
                                                            var35 = SslConnection.this.decryptedInBuffer = SslConnection.this.bufferPool
                                                               .acquire(var37, SslConnection.this.allowMissingCloseMessage);
                                                         }
                                                      } else {
                                                         var35 = SslConnection.this.decryptedInBuffer;
                                                      }

                                                      int v7 = SslConnection.this.read(SslConnection.this.encryptedInBuffer);
                                                      if (v7 > 0) {
                                                         SslConnection.this.bytesIn.addAndGet(v7);
                                                      }

                                                      if (SslConnection.LOG.isDebugEnabled()) {
                                                         SslConnection.LOG.debugElapsed("net filled={}", v7);
                                                      }

                                                      if (v7 < 0
                                                         && SslConnection.this.isHandshakeInitial()
                                                         && ByteBufferUtil.hasArray(SslConnection.this.encryptedInBuffer)) {
                                                         this.getFailure();
                                                      }

                                                      if (v7 > 0 && !SslConnection.this.isHandshakeComplete() && this.isOutputClosed()) {
                                                         throw new SSLHandshakeException("Closed during handshake");
                                                      }

                                                      if (SslConnection.this.handshakeState
                                                            .compareAndSet(SslConnection.HandshakeState.INITIAL, SslConnection.HandshakeState.HANDSHAKE)
                                                         && SslConnection.LOG.isDebugEnabled()) {
                                                         SslConnection.LOG.debug("fill starting handshake {}", SslConnection.this);
                                                      }

                                                      int v8 = ByteBufferUtil.remaining(var35);

                                                      SSLEngineResult v9;
                                                      try {
                                                         SslConnection.this.pendingHandshake = false;
                                                         v9 = SslConnection.this.unwrap(SslConnection.this.engine, SslConnection.this.encryptedInBuffer, var35);
                                                      } finally {
                                                         ByteBufferUtil.position(var35, v8);
                                                      }

                                                      if (SslConnection.LOG.isDebugEnabled()) {
                                                         SslConnection.LOG
                                                            .debug(
                                                               "unwrap net_filled={} {} encryptedBuffer={} unwrapBuffer={} appBuffer={}",
                                                               v7,
                                                               StringCache.replaceChar(v9.toString(), '\n', ' '),
                                                               ByteBufferUtil.toHexString(SslConnection.this.encryptedInBuffer),
                                                               ByteBufferUtil.toAsciiString(var35),
                                                               ByteBufferUtil.toAsciiString(param1)
                                                            );
                                                      }

                                                      SSLEngineResult.Status v10 = v9.getStatus();
                                                      if (v10 == SSLEngineResult.Status.OK && v9.bytesConsumed() == 0 && v9.bytesProduced() == 0) {
                                                         v10 = SSLEngineResult.Status.BUFFER_UNDERFLOW;
                                                      }

                                                      switch (v10) {
                                                         case CLOSED:
                                                            Throwable v11 = this.failure;
                                                            if (v11 != null) {
                                                               this.throwAsIOException(v11);
                                                            }

                                                            v3 = -1;
                                                            int var42 = -1;
                                                            var21 = false;
                                                            break label1161;
                                                         case BUFFER_UNDERFLOW:
                                                            if (!ByteBufferUtil.equalsBuffer(SslConnection.this.encryptedInBuffer)) {
                                                               if (ByteBufferUtil.hashCode(SslConnection.this.encryptedInBuffer) == 0) {
                                                                  ByteBufferUtil.rewind(SslConnection.this.encryptedInBuffer);
                                                                  throw new SSLHandshakeException("Encrypted buffer max length exceeded");
                                                               }

                                                               if (v7 <= 0) {
                                                                  SslConnection.this.pendingHandshake = true;
                                                                  if (v7 < 0 && SslConnection.this.engine.getUseClientMode()) {
                                                                     Throwable var41 = this.getFailure();
                                                                     if (SslConnection.this.flushState == SslConnection.FlushState.WAIT_FOR_FILL) {
                                                                        SSLHandshakeException v13 = new SSLHandshakeException("Abruptly closed by peer");
                                                                        if (var41 != null) {
                                                                           v13.addSuppressed(var41);
                                                                        }

                                                                        throw v13;
                                                                     }

                                                                     v3 = -1;
                                                                     var21 = false;
                                                                     break label1197;
                                                                  }

                                                                  v3 = v7;
                                                                  var38 = v7;
                                                                  var21 = false;
                                                                  break label1198;
                                                               }
                                                            }
                                                            continue;
                                                         case BUFFER_OVERFLOW:
                                                            if (!ByteBufferUtil.hasArray(SslConnection.this.decryptedInBuffer)
                                                               || var37 >= SslConnection.this.getApplicationBufferSize()) {
                                                               throw new IllegalStateException("Unexpected unwrap result " + v10);
                                                            }

                                                            SslConnection.this.releaseDecryptedInBuffer();
                                                            continue;
                                                         case OK:
                                                            if (v9.getHandshakeStatus() == SSLEngineResult.HandshakeStatus.FINISHED) {
                                                               this.handshakeSucceeded();
                                                            }

                                                            if (this.isHandshaking() && !this.isRenegotiationAllowed()) {
                                                               v3 = -1;
                                                               int var39 = -1;
                                                               var21 = false;
                                                               break label1194;
                                                            }

                                                            if (v9.bytesProduced() > 0) {
                                                               if (var35 == param1) {
                                                                  var38 = v3 = v9.bytesProduced();
                                                                  var21 = false;
                                                                  break label1195;
                                                               }

                                                               var38 = v3 = ByteBufferUtil.contentEqualsRelative(param1, SslConnection.this.decryptedInBuffer);
                                                               var21 = false;
                                                               break label1196;
                                                            }
                                                            continue;
                                                         default:
                                                            throw new IllegalStateException("Unexpected unwrap result " + v10);
                                                      }
                                                   case NEED_TASK:
                                                      SslConnection.this.engine.getDelegatedTask().run();
                                                      break;
                                                   case NEED_WRAP:
                                                      if (SslConnection.this.flushState != SslConnection.FlushState.IDLE
                                                         || !this.flush(ByteBufferUtil.EMPTY_BUFFER)) {
                                                         v3 = 0;
                                                         var21 = false;
                                                         break label1193;
                                                      }

                                                      Throwable var34 = this.failure;
                                                      if (var34 != null) {
                                                         this.throwAsIOException(var34);
                                                      }

                                                      if (SslConnection.this.engine.isInboundDone()) {
                                                         v3 = -1;
                                                         int var36 = -1;
                                                         var21 = false;
                                                         break label1192;
                                                      }
                                                      break;
                                                   default:
                                                      throw new IllegalStateException("Unexpected HandshakeStatus " + v4);
                                                }
                                             }
                                          } catch (Throwable var28) {
                                             Throwable v5 = this.storeFailure(var28, "fill");
                                             Throwable v6 = this.unwrap(v5);
                                             if (SslConnection.this.flushState == SslConnection.FlushState.WAIT_FOR_FILL) {
                                                SslConnection.this.flushState = SslConnection.FlushState.IDLE;
                                                SslConnection.this.executor().execute(() -> SslConnection.this.sslEndPoint.getWriteFlusher().onFail(v6));
                                             }

                                             throw v6;
                                          } finally {
                                             if (var21) {
                                                SslConnection.this.releaseEncryptedInBuffer();
                                                SslConnection.this.releaseDecryptedInBuffer();
                                                if (SslConnection.this.flushState == SslConnection.FlushState.WAIT_FOR_FILL) {
                                                   SslConnection.this.flushState = SslConnection.FlushState.IDLE;
                                                   SslConnection.this.executor().execute(() -> SslConnection.this.sslEndPoint.getWriteFlusher().completeWrite());
                                                }

                                                if (SslConnection.LOG.isDebugEnabled()) {
                                                   SslConnection.LOG.debug("<fill f={} uf={} {}", v3, SslConnection.this.pendingHandshake, SslConnection.this);
                                                }
                                             }
                                          }

                                          SslConnection.this.releaseEncryptedInBuffer();
                                          SslConnection.this.releaseDecryptedInBuffer();
                                          if (SslConnection.this.flushState == SslConnection.FlushState.WAIT_FOR_FILL) {
                                             SslConnection.this.flushState = SslConnection.FlushState.IDLE;
                                             SslConnection.this.executor().execute(() -> SslConnection.this.sslEndPoint.getWriteFlusher().completeWrite());
                                          }

                                          if (SslConnection.LOG.isDebugEnabled()) {
                                             SslConnection.LOG.debug("<fill f={} uf={} {}", -1, SslConnection.this.pendingHandshake, SslConnection.this);
                                          }

                                          return -1;
                                       }

                                       SslConnection.this.releaseEncryptedInBuffer();
                                       SslConnection.this.releaseDecryptedInBuffer();
                                       if (SslConnection.this.flushState == SslConnection.FlushState.WAIT_FOR_FILL) {
                                          SslConnection.this.flushState = SslConnection.FlushState.IDLE;
                                          SslConnection.this.executor().execute(() -> SslConnection.this.sslEndPoint.getWriteFlusher().completeWrite());
                                       }

                                       if (SslConnection.LOG.isDebugEnabled()) {
                                          SslConnection.LOG.debug("<fill f={} uf={} {}", v3, SslConnection.this.pendingHandshake, SslConnection.this);
                                       }

                                       return var38;
                                    }

                                    SslConnection.this.releaseEncryptedInBuffer();
                                    SslConnection.this.releaseDecryptedInBuffer();
                                    if (SslConnection.this.flushState == SslConnection.FlushState.WAIT_FOR_FILL) {
                                       SslConnection.this.flushState = SslConnection.FlushState.IDLE;
                                       SslConnection.this.executor().execute(() -> SslConnection.this.sslEndPoint.getWriteFlusher().completeWrite());
                                    }

                                    if (SslConnection.LOG.isDebugEnabled()) {
                                       SslConnection.LOG.debug("<fill f={} uf={} {}", -1, SslConnection.this.pendingHandshake, SslConnection.this);
                                    }

                                    return -1;
                                 }

                                 SslConnection.this.releaseEncryptedInBuffer();
                                 SslConnection.this.releaseDecryptedInBuffer();
                                 if (SslConnection.this.flushState == SslConnection.FlushState.WAIT_FOR_FILL) {
                                    SslConnection.this.flushState = SslConnection.FlushState.IDLE;
                                    SslConnection.this.executor().execute(() -> SslConnection.this.sslEndPoint.getWriteFlusher().completeWrite());
                                 }

                                 if (SslConnection.LOG.isDebugEnabled()) {
                                    SslConnection.LOG.debug("<fill f={} uf={} {}", v3, SslConnection.this.pendingHandshake, SslConnection.this);
                                 }

                                 return var38;
                              }

                              SslConnection.this.releaseEncryptedInBuffer();
                              SslConnection.this.releaseDecryptedInBuffer();
                              if (SslConnection.this.flushState == SslConnection.FlushState.WAIT_FOR_FILL) {
                                 SslConnection.this.flushState = SslConnection.FlushState.IDLE;
                                 SslConnection.this.executor().execute(() -> SslConnection.this.sslEndPoint.getWriteFlusher().completeWrite());
                              }

                              if (SslConnection.LOG.isDebugEnabled()) {
                                 SslConnection.LOG.debug("<fill f={} uf={} {}", v3, SslConnection.this.pendingHandshake, SslConnection.this);
                              }

                              return var38;
                           }

                           SslConnection.this.releaseEncryptedInBuffer();
                           SslConnection.this.releaseDecryptedInBuffer();
                           if (SslConnection.this.flushState == SslConnection.FlushState.WAIT_FOR_FILL) {
                              SslConnection.this.flushState = SslConnection.FlushState.IDLE;
                              SslConnection.this.executor().execute(() -> SslConnection.this.sslEndPoint.getWriteFlusher().completeWrite());
                           }

                           if (SslConnection.LOG.isDebugEnabled()) {
                              SslConnection.LOG.debug("<fill f={} uf={} {}", -1, SslConnection.this.pendingHandshake, SslConnection.this);
                           }

                           return -1;
                        }

                        SslConnection.this.releaseEncryptedInBuffer();
                        SslConnection.this.releaseDecryptedInBuffer();
                        if (SslConnection.this.flushState == SslConnection.FlushState.WAIT_FOR_FILL) {
                           SslConnection.this.flushState = SslConnection.FlushState.IDLE;
                           SslConnection.this.executor().execute(() -> SslConnection.this.sslEndPoint.getWriteFlusher().completeWrite());
                        }

                        if (SslConnection.LOG.isDebugEnabled()) {
                           SslConnection.LOG.debug("<fill f={} uf={} {}", 0, SslConnection.this.pendingHandshake, SslConnection.this);
                        }

                        return 0;
                     }

                     SslConnection.this.releaseEncryptedInBuffer();
                     SslConnection.this.releaseDecryptedInBuffer();
                     if (SslConnection.this.flushState == SslConnection.FlushState.WAIT_FOR_FILL) {
                        SslConnection.this.flushState = SslConnection.FlushState.IDLE;
                        SslConnection.this.executor().execute(() -> SslConnection.this.sslEndPoint.getWriteFlusher().completeWrite());
                     }

                     if (SslConnection.LOG.isDebugEnabled()) {
                        SslConnection.LOG.debug("<fill f={} uf={} {}", -1, SslConnection.this.pendingHandshake, SslConnection.this);
                     }

                     return -1;
                  }

                  SslConnection.this.releaseEncryptedInBuffer();
                  SslConnection.this.releaseDecryptedInBuffer();
                  if (SslConnection.this.flushState == SslConnection.FlushState.WAIT_FOR_FILL) {
                     SslConnection.this.flushState = SslConnection.FlushState.IDLE;
                     SslConnection.this.executor().execute(() -> SslConnection.this.sslEndPoint.getWriteFlusher().completeWrite());
                  }

                  if (SslConnection.LOG.isDebugEnabled()) {
                     SslConnection.LOG.debug("<fill f={} uf={} {}", v3, SslConnection.this.pendingHandshake, SslConnection.this);
                  }

                  return var32;
               }

               SslConnection.this.releaseEncryptedInBuffer();
               SslConnection.this.releaseDecryptedInBuffer();
               if (SslConnection.this.flushState == SslConnection.FlushState.WAIT_FOR_FILL) {
                  SslConnection.this.flushState = SslConnection.FlushState.IDLE;
                  SslConnection.this.executor().execute(() -> SslConnection.this.sslEndPoint.getWriteFlusher().completeWrite());
               }

               if (SslConnection.LOG.isDebugEnabled()) {
                  SslConnection.LOG.debug("<fill f={} uf={} {}", 0, SslConnection.this.pendingHandshake, SslConnection.this);
               }

               return 0;
            }
         } catch (Throwable var31) {
            this.closeWithCause(var31);
            this.throwAsIOException(var31);
            throw new AssertionError();
         }
      }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Recovered potentially malformed switches.  Disable with '--allowmalformedswitch false'
         * Unable to fully structure code
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        @Override
        public void onConnectionClosed() {
            ByteBuffer v1 = null;
            boolean v2 = false;
            try {
                synchronized (SslConnection.accessNewSslEndPoint(SslConnection.this)) {
                    if (SslConnection.accessLog().isDebugEnabled()) {
                        SslConnection.accessLog().debug(">needFillInterest s={}/{} uf={} ei={} di={} {}", new Object[]{SslConnection.accessFlushState(SslConnection.this), SslConnection.accessFillState(SslConnection.this), SslConnection.accessHandshakeFailed(SslConnection.this), ByteBufferUtil.toAsciiString(SslConnection.accessEncryptedInBuffer(SslConnection.this)), ByteBufferUtil.toAsciiString(SslConnection.accessDecryptedInBuffer(SslConnection.this)), SslConnection.this});
                    }
                    if (SslConnection.accessFillState(SslConnection.this) != FillState.IDLE) {
                        return;
                    }
                    boolean v4 = ByteBufferUtil.isEmpty(SslConnection.accessDecryptedInBuffer(SslConnection.this)) || ByteBufferUtil.isEmpty(SslConnection.accessEncryptedInBuffer(SslConnection.this)) && SslConnection.accessHandshakeFailed(SslConnection.this) == false;
                    SSLEngineResult.HandshakeStatus v5 = SslConnection.accessEngine(SslConnection.this).getHandshakeStatus();
                    switch (v5) {
                        case NEED_WRAP: {
                            if (!v4) {
                                SslConnection.setFillState(SslConnection.this, FillState.WAIT_FOR_FLUSH);
                                if (SslConnection.accessFlushState(SslConnection.this) == FlushState.IDLE) {
                                    SslConnection.setFlushState(SslConnection.this, FlushState.WRITING);
                                    v1 = ByteBufferUtil.isEmpty(SslConnection.accessEncryptedOutBuffer(SslConnection.this)) ? ByteBufferUtil.EMPTY_BUFFER : SslConnection.accessEncryptedOutBuffer(SslConnection.this);
                                }
                            }
                            break;
                        }
                        case NEED_UNWRAP:
                        case NOT_HANDSHAKING: {
                            if (!v4) {
                                v2 = true;
                                SslConnection.setFillState(SslConnection.this, FillState.INTERESTED);
                                if (SslConnection.accessFlushState(SslConnection.this) == FlushState.IDLE && ByteBufferUtil.isEmpty(SslConnection.accessEncryptedOutBuffer(SslConnection.this))) {
                                    SslConnection.setFlushState(SslConnection.this, FlushState.WRITING);
                                    v1 = SslConnection.accessEncryptedOutBuffer(SslConnection.this);
                                }
                            }
                            break;
                        }
                        case NEED_TASK: {
                            v4 = true;
                            break;
                        }
                        default: {
                            throw new IllegalStateException("Unexpected HandshakeStatus " + v5);
                        }
                    }
                    if (SslConnection.accessLog().isDebugEnabled()) {
                        SslConnection.accessLog().debug("<needFillInterest s={}/{} f={} i={} w={}", new Object[]{SslConnection.accessFlushState(SslConnection.this), SslConnection.accessFillState(SslConnection.this), v4, v2, ByteBufferUtil.toAsciiString(v1)});
                    }
                    if (v1 != null) {
                        SslConnection.this.getConnector().write(this.fillCallback, new ByteBuffer[]{v1});
                        return;
                    }
                    if (v4) {
                        SslConnection.accessExecutorThird(SslConnection.this).execute(SslConnection.accessRunFillable(SslConnection.this));
                        return;
                    }
                    if (v2 == false) {
                        return;
                    }
                    this.onHandshakeComplete();
                }
            }
            catch (Throwable v6) {
                if (SslConnection.accessLog().isDebugEnabled()) {
                    SslConnection.accessLog().debugThrowableMessage(SslConnection.this.toString(), v6);
                }
                this.closeWithCause(v6);
                if (v6 instanceof RuntimeException) {
                    throw (RuntimeException)v6;
                }
                if (v6 instanceof Error) {
                    throw (Error)v6;
                }
                throw new RuntimeException(v6);
            }
        }

        private final void handshakeSucceeded() throws SSLException {
            if (!SslConnection.this.handshakeState.compareAndSet(HandshakeState.HANDSHAKE, HandshakeState.SUCCEEDED)) {
                if (!SslConnection.this.isHandshakeSucceeded()) return;
                if (SslConnection.this.flushStatus <= 0) return;
                SslConnection.this.flushStatus--;
                return;
            }
            if (LOG.isDebugEnabled()) {
                LOG.debug("handshake succeeded {} {} {}/{}", SslConnection.this, SslConnection.this.engine.getUseClientMode() ? "client" : "resumed server", SslConnection.this.engine.getSession().getProtocol(), SslConnection.this.engine.getSession().getCipherSuite());
            }
            this.notifyHandshakeSucceeded(SslConnection.this.engine);
        }

        private final Throwable unwrap(Throwable param1) {
            if (SslConnection.this.handshakeState.compareAndSet(HandshakeState.HANDSHAKE, HandshakeState.FAILED)) {
                if (LOG.isDebugEnabled()) {
                    LOG.debug("handshake failed {} {}", SslConnection.this, param1);
                }
                if (!(param1 instanceof SSLHandshakeException)) {
                    param1 = new SSLHandshakeException(param1.getMessage()).initCause(param1);
                }
                this.notifyHandshakeFailed(SslConnection.this.engine, param1);
            }
            return param1;
        }

        private final void shutdownOutput23() {
            try {
                SslConnection.this.engine.closeInbound();
                return;
            }
            catch (Throwable v1) {
                LOG.fatal(v1);
                return;
            }
        }

        private final Throwable getFailure() throws SSLException {
            SSLEngineResult.HandshakeStatus v1 = SslConnection.this.engine.getHandshakeStatus();
            try {
                SslConnection.this.engine.closeInbound();
                return null;
            }
            catch (SSLException v2) {
                if (v1 == SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING && SslConnection.this.isPeerClosed()) {
                    throw v2;
                }
                LOG.fatal(v2);
                return v2;
            }
            catch (Throwable v2) {
                LOG.fatal(v2);
                return v2;
            }
        }

        /*
         * Exception decompiling
         */
        @Override
        public boolean flush(ByteBuffer ... param1) throws IOException {
            try {
                synchronized (SslConnection.this.sslEndPoint) {
                    if (SslConnection.LOG.isDebugEnabled()) {
                        SslConnection.LOG.debug(">flush {}", SslConnection.this);
                        int v1 = 0;
                        for (ByteBuffer v2 : param1) {
                            SslConnection.LOG.debug("flush b[{}]={}", v1++, ByteBufferUtil.toAsciiString(v2));
                        }
                    }

                    if (SslConnection.this.encryptedOutBuffer != null) {
                        int v3 = SslConnection.this.encryptedOutBuffer.remaining();
                        if (v3 > 0) {
                            boolean v4 = SslConnection.this.flush(SslConnection.this.encryptedOutBuffer);
                            int v5 = v3 - SslConnection.this.encryptedOutBuffer.remaining();
                            if (v5 > 0) {
                                SslConnection.this.bytesOut.addAndGet(v5);
                            }
                            if (!v4) {
                                return false;
                            }
                        }
                    }

                    boolean v6 = true;
                    for (ByteBuffer v7 : param1) {
                        if (v7.hasRemaining()) {
                            v6 = false;
                            break;
                        }
                    }

                    Boolean v8 = null;
                    try {
                        if (SslConnection.this.flushState != FlushState.IDLE) {
                            return false;
                        }
                        while (true) {
                            SSLEngineResult.HandshakeStatus v9 = SslConnection.this.engine.getHandshakeStatus();
                            if (SslConnection.LOG.isDebugEnabled()) {
                                SslConnection.LOG.debug("flush {}", v9);
                            }
                            switch (v9) {
                                case NEED_WRAP:
                                case NOT_HANDSHAKING: {
                                    break;
                                }
                                case NEED_TASK: {
                                    SslConnection.this.engine.getDelegatedTask().run();
                                    continue;
                                }
                                case NEED_UNWRAP: {
                                    if (SslConnection.this.isHandshakeInitial() && this.isOutputClosed()) {
                                        break;
                                    }
                                    if (SslConnection.this.fillState == FillState.IDLE) {
                                        int v10 = this.fill(ByteBufferUtil.EMPTY_BUFFER);
                                        if (SslConnection.this.engine.getHandshakeStatus() != v9) {
                                            continue;
                                        }
                                        if (v10 < 0) {
                                            throw new IOException("Broken pipe");
                                        }
                                    }
                                    v8 = v6;
                                    return v6;
                                }
                                default: {
                                    throw new IllegalStateException("Unexpected HandshakeStatus " + v9);
                                }
                            }

                            int v11 = SslConnection.this.getPacketBufferSize();
                            SslConnection.this.ensureEncryptedOutBuffer();

                            if (SslConnection.this.handshakeState.compareAndSet(SslConnection.HandshakeState.INITIAL, SslConnection.HandshakeState.HANDSHAKE)
                                    && SslConnection.LOG.isDebugEnabled()) {
                                SslConnection.LOG.debug("flush starting handshake {}", SslConnection.this);
                            }

                            ByteBuffer v12 = SslConnection.this.encryptedOutBuffer;
                            if (v12.position() > 0) {
                                if (v12.hasRemaining()) {
                                    v12.compact();
                                } else {
                                    v12.clear();
                                }
                            }
                            int v13 = v12.position();
                            v12.position(v12.limit());
                            SSLEngineResult v14;
                            try {
                                v14 = SslConnection.this.wrap(SslConnection.this.engine, param1, v12);
                            } finally {
                                v12.limit(v12.position());
                                v12.position(v13);
                            }

                            if (SslConnection.LOG.isDebugEnabled()) {
                                SslConnection.LOG.debug(
                                        "wrap {} {} ioDone={}/{}",
                                        StringCache.replaceChar(v14.toString(), '\n', ' '),
                                        ByteBufferUtil.toAsciiString(v12),
                                        SslConnection.this.engine.isInboundDone(),
                                        SslConnection.this.engine.isOutboundDone());
                            }

                            v6 = true;
                            for (ByteBuffer v15 : param1) {
                                if (v15.hasRemaining()) {
                                    v6 = false;
                                    break;
                                }
                            }

                            boolean v16 = true;
                            int v17 = v12.remaining();
                            if (v17 > 0) {
                                v16 = SslConnection.this.flush(v12);
                                int v18 = v17 - v12.remaining();
                                if (v18 > 0) {
                                    SslConnection.this.bytesOut.addAndGet(v18);
                                }
                            }

                            if (SslConnection.LOG.isDebugEnabled()) {
                                SslConnection.LOG.debug("net flushed={}, ac={}", v16, v6);
                            }

                            SSLEngineResult.Status v19 = v14.getStatus();
                            switch (v19) {
                                case CLOSED: {
                                    if (!v16) {
                                        v8 = false;
                                        return false;
                                    }
                                    SslConnection.this.getConnector().shutdownOutput2();
                                    if (v6) {
                                        v8 = true;
                                        return true;
                                    }
                                    throw new IOException("Broken pipe");
                                }
                                case BUFFER_OVERFLOW: {
                                    if (!v16) {
                                        v8 = false;
                                        return false;
                                    }
                                    if (v11 < SslConnection.this.getPacketBufferSize()) {
                                        SslConnection.this.releaseEncryptedOutBuffer();
                                        continue;
                                    }
                                    throw new IllegalStateException("Unexpected wrap result " + v19);
                                }
                                case OK: {
                                    if (v14.getHandshakeStatus() == SSLEngineResult.HandshakeStatus.FINISHED) {
                                        this.handshakeSucceeded();
                                    }

                                    if (this.isHandshaking() && !this.isRenegotiationAllowed()) {
                                        SslConnection.this.getConnector().shutdownOutput2();
                                        if (v6 && !v12.hasRemaining()) {
                                            v8 = true;
                                            return true;
                                        }
                                        throw new IOException("Broken pipe");
                                    }

                                    if (!v16) {
                                        v8 = false;
                                        return false;
                                    }

                                    if (v6
                                            && (v14.getHandshakeStatus() != SSLEngineResult.HandshakeStatus.NEED_WRAP
                                                    || v14.bytesProduced() == 0)) {
                                        v8 = true;
                                        return true;
                                    }
                                    break;
                                }
                                default: {
                                    throw new IllegalStateException("Unexpected wrap result " + v19);
                                }
                            }

                            if (this.isOutputClosed()) {
                                return false;
                            }
                        }
                    } catch (Throwable v20) {
                        Throwable v21 = this.storeFailure(v20, "flush");
                        this.throwAsIOException(this.unwrap(v21));
                        throw new AssertionError();
                    } finally {
                        SslConnection.this.releaseEncryptedOutBuffer();
                        if (SslConnection.LOG.isDebugEnabled()) {
                            SslConnection.LOG.debug("<flush {} {}", v8, SslConnection.this);
                        }
                    }
                }
            } catch (Throwable v22) {
                this.shutdownOutput23();
                this.throwAsIOException(v22);
                throw new AssertionError();
            }
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Unable to fully structure code
         * Enabled force condition propagation
         * Lifted jumps to return sites
         */
        @Override
        public void onConnectionOpened() {
            boolean v1 = false;
            ByteBuffer v2 = null;
            try {
                synchronized (SslConnection.accessNewSslEndPoint(SslConnection.this)) {
                    if (SslConnection.accessLog().isDebugEnabled()) {
                        SslConnection.accessLog().debug(">onIncompleteFlush {} {}", new Object[]{SslConnection.this, ByteBufferUtil.toAsciiString(SslConnection.accessEncryptedOutBuffer(SslConnection.this))});
                    }
                    if (SslConnection.accessFlushState(SslConnection.this) != FlushState.IDLE) {
                        return;
                    }
                    while (true) {
                        SSLEngineResult.HandshakeStatus v4 = SslConnection.accessEngine(SslConnection.this).getHandshakeStatus();
                        switch (v4) {
                            case NEED_TASK:
                            case NEED_WRAP:
                            case NOT_HANDSHAKING: {
                                v2 = ByteBufferUtil.isEmpty(SslConnection.accessEncryptedOutBuffer(SslConnection.this)) ? ByteBufferUtil.EMPTY_BUFFER : SslConnection.accessEncryptedOutBuffer(SslConnection.this);
                                SslConnection.setFlushState(SslConnection.this, FlushState.WRITING);
                                break;
                            }
                            case NEED_UNWRAP: {
                                if (!ByteBufferUtil.isEmpty(SslConnection.accessEncryptedOutBuffer(SslConnection.this))) {
                                    v2 = SslConnection.accessEncryptedOutBuffer(SslConnection.this);
                                    SslConnection.setFlushState(SslConnection.this, FlushState.WRITING);
                                    break;
                                }
                                if (SslConnection.accessFillState(SslConnection.this) != FillState.IDLE) {
                                    SslConnection.setFlushState(SslConnection.this, FlushState.WAIT_FOR_FILL);
                                    break;
                                }
                                try {
                                    int v5 = this.fill(ByteBufferUtil.EMPTY_BUFFER);
                                    if (SslConnection.accessEngine(SslConnection.this).getHandshakeStatus() != v4) {
                                        continue;
                                    }
                                    if (v5 < 0) {
                                        throw new IOException("Broken pipe");
                                    }
                                    v1 = true;
                                    SslConnection.setFillState(SslConnection.this, FillState.INTERESTED);
                                    SslConnection.setFlushState(SslConnection.this, FlushState.WAIT_FOR_FILL);
                                    break;
                                }
                                catch (IOException v6) {
                                    SslConnection.accessLog().debug("Incomplete flush?", v6);
                                    this.closeWithCause(v6);
                                    v2 = ByteBufferUtil.EMPTY_BUFFER;
                                    SslConnection.setFlushState(SslConnection.this, FlushState.WRITING);
                                    break;
                                }
                            }
                            default: {
                                throw new IllegalStateException("Unexpected HandshakeStatus " + v4);
                            }
                        }
                        break;
                    }
                    if (SslConnection.accessLog().isDebugEnabled()) {
                        SslConnection.accessLog().debug("<onIncompleteFlush s={}/{} fi={} w={}", new Object[]{SslConnection.accessFlushState(SslConnection.this), SslConnection.accessFillState(SslConnection.this), v1, ByteBufferUtil.toAsciiString(v2)});
                    }
                }
                if (v2 != null) {
                    SslConnection.this.getConnector().write(this.fillCallback, new ByteBuffer[]{v2});
                    return;
                }
                if (!v1) {
                    return;
                }
                this.onHandshakeComplete();
            }
            catch (Throwable v6) {
                if (SslConnection.accessLog().isDebugEnabled()) {
                    SslConnection.accessLog().debugThrowableMessage(SslConnection.this.toString(), v6);
                }
                this.closeWithCause(v6);
                if (v6 instanceof RuntimeException) {
                    throw (RuntimeException)v6;
                }
                if (v6 instanceof Error) {
                    throw (Error)v6;
                }
                throw new RuntimeException(v6);
            }
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        @Override
        public void shutdownOutput() {
            NetworkConnection v1 = SslConnection.this.getConnector();
            try {
                boolean v6;
                boolean v2 = false;
                SslEndPoint v3 = SslConnection.this.sslEndPoint;
                synchronized (v3) {
                    boolean v4 = v1.isClosed();
                    boolean v5 = v1.isFillInterested();
                    if (LOG.isDebugEnabled()) {
                        LOG.debug("shutdownOutput: {} oshut={}, ishut={}", SslConnection.this, v5, v4);
                    }
                    this.updateReadState();
                    if (!SslConnection.this.handshakeFailed) {
                        SslConnection.setHandshakeFailed(SslConnection.this, true);
                        v2 = !v5;
                    }
                    v6 = v4;
                }
                if (v2 && !this.flush(ByteBufferUtil.EMPTY_BUFFER) && !v6) {
                    ByteBuffer v7 = null;
                    SslEndPoint v4 = SslConnection.this.sslEndPoint;
                    synchronized (v4) {
                        if (ByteBufferUtil.isEmpty(SslConnection.this.encryptedOutBuffer)) {
                            v7 = SslConnection.this.encryptedOutBuffer;
                            SslConnection.setFlushState(SslConnection.this, FlushState.WRITING);
                        }
                    }
                    if (v7 != null) {
                        v1.write(AsyncOperationListener.create(() -> {
                            synchronized (v1) {
                                SslConnection.setFlushState(SslConnection.this, FlushState.IDLE);
                                SslConnection.this.releaseEncryptedOutBuffer();
                                return;
                            }
                        }, param1 -> v1.close()), new ByteBuffer[]{v7});
                    }
                }
                if (v6) {
                    v1.close();
                    return;
                }
                this.onHandshakeComplete();
                return;
            }
            catch (Throwable v6) {
                LOG.fatal(v6);
                v1.close();
                return;
            }
        }

        private final void updateReadState() {
            try {
                SslConnection.this.engine.closeOutbound();
                return;
            }
            catch (Throwable v1) {
                if (!LOG.isDebugEnabled()) return;
                LOG.debugThrowable(v1);
                return;
            }
        }

        private final void onHandshakeComplete() {
            if (LOG.isDebugEnabled()) {
                LOG.debug("ensureFillInterested {}", SslConnection.this);
            }
            SslConnection sslConnection = SslConnection.this;
            SslConnection.this.executor().execute(() -> SslConnection.this.sslEndPoint.getWriteFlusher().completeWrite());
        }

        @Override
        public boolean isFillInterested() {
            if (this.isOutputClosed()) return true;
            if (!SslConnection.this.getConnector().isFillInterested()) return false;
            return true;
        }

        private final boolean isOutputClosed() {
            boolean bl;
            try {
                bl = SslConnection.this.engine.isOutboundDone();
            }
            catch (Throwable v1) {
                LOG.fatal(v1);
                return true;
            }
            return bl;
        }

        @Override
        public void onIdleExpired() {
            this.shutdownOutput();
            SslConnection.this.getConnector().close();
            super.onIdleExpired();
        }

        @Override
        public boolean isClosed() {
            if (!ByteBufferUtil.hasArray(SslConnection.this.decryptedInBuffer)) return false;
            if (SslConnection.this.getConnector().isClosed()) return true;
            if (!this.isInputClosed()) return false;
            return true;
        }

        private final boolean isInputClosed() {
            boolean bl;
            try {
                bl = SslConnection.this.engine.isInboundDone();
            }
            catch (Throwable v1) {
                LOG.fatal(v1);
                return true;
            }
            return bl;
        }

        private final void notifyHandshakeSucceeded(SSLEngine param1) throws SSLException {
            Event v2 = null;
            for (SslHandshakeListener v4 : SslConnection.this.handshakeListeners) {
                if (v2 == null) {
                    v2 = new Event(param1);
                }
                try {
                    v4.handshakeSucceeded(v2);
                }
                catch (SSLException v5) {
                    throw v5;
                }
                catch (Throwable v5) {
                    SslConnection.accessLog().debugWithError("Exception while notifying listener " + v4, v5);
                }
            }
        }

        /*
         * Exception decompiling
         */
      private final void notifyHandshakeFailed(SSLEngine param1, Throwable param2) {
         Event v3 = null;

         for (SslHandshakeListener v5 : SslConnection.this.handshakeListeners) {
            if (v3 == null) {
               v3 = new Event(param1);
            }

            try {
               v5.handshakeFailed(v3, param2);
            } catch (Throwable var7) {
               SslConnection.LOG.debugWithError("Exception while notifying listener " + v5, var7);
            }
         }
      }

        private final boolean isHandshaking() {
            if (!SslConnection.this.isHandshakeComplete()) {
                return false;
            }
            if (this.isTls13()) {
                return false;
            }
            if (SslConnection.this.engine.getHandshakeStatus() == SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING) return false;
            return true;
        }

        private final boolean isRenegotiationAllowed() {
            if (!SslConnection.this.isCloseMessageAllowed()) {
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Renegotiation denied {}", SslConnection.this);
                }
            } else {
                if (SslConnection.this.getFlushStatus() == 0) {
                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Renegotiation limit exceeded {}", SslConnection.this);
                    }
                    this.shutdownOutput23();
                    return false;
                }
                return true;
            }
            this.shutdownOutput23();
            return false;
        }

        private final boolean isTls13() {
            String v1 = SslConnection.this.engine.getSession().getProtocol();
            return "TLSv1.3".equals(v1);
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        private final Throwable storeFailure(Throwable param1, String param2) {
            SslEndPoint v3 = SslConnection.this.sslEndPoint;
            synchronized (v3) {
                if (this.failure == null) {
                    this.failure = param1;
                    if (!LOG.isDebugEnabled()) return this.failure;
                    LOG.debugThrowableMessage(this + " stored " + param2 + " exception", param1);
                } else {
                    if (param1 == this.failure) return this.failure;
                    this.failure.addSuppressed(param1);
                    if (!LOG.isDebugEnabled()) return this.failure;
                    LOG.debugThrowableMessage(this + " suppressed " + param2 + " exception", param1);
                }
                return this.failure;
            }
        }

        private final void throwAsIOException(Throwable param1) throws IOException {
            if (param1 instanceof RuntimeException) {
                throw (RuntimeException)param1;
            }
            if (param1 instanceof Error) {
                throw (Error)param1;
            }
            if (!(param1 instanceof IOException)) {
                throw new IOException(param1);
            }
            throw (IOException)param1;
        }

        @Override
        public String toString() {
            return super.getTypeName();
        }

        private final /* synthetic */ void notifyOpened() {
            SslConnection.this.sslEndPoint.getWriteFlusher().completeWrite();
        }

        private final /* synthetic */ void failRead(Throwable param1) {
            SslConnection.this.sslEndPoint.getWriteFlusher().onFail(param1);
        }

        private final class IncompleteWriteCallback
        implements AsyncOperationListener,
        BlockingAware {
            private IncompleteWriteCallback() {
            }

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             * Enabled aggressive block sorting
             * Enabled unnecessary exception pruning
             * Enabled aggressive exception aggregation
             */
            @Override
            public void onComplete() {
                boolean v3;
                boolean v2;
                SslEndPoint v1 = SslConnection.this.sslEndPoint;
                synchronized (v1) {
                    if (LOG.isDebugEnabled()) {
                        LOG.debug("IncompleteWriteCB succeeded {}", SslConnection.this);
                    }
                    SslConnection.this.releaseEncryptedOutBuffer();
                    SslConnection.setFlushState(SslConnection.this, FlushState.IDLE);
                    v2 = SslConnection.this.fillState == FillState.INTERESTED;
                    v3 = SslConnection.this.fillState == FillState.WAIT_FOR_FLUSH;
                    if (v3) {
                        SslConnection.setFillState(SslConnection.this, FillState.IDLE);
                    }
                }
                if (v2) {
                    SslEndPoint.this.onHandshakeComplete();
                } else if (v3) {
                    SslConnection.this.sslEndPoint.getConnectionListener().fillable();
                }
                SslConnection.this.sslEndPoint.getWriteFlusher().completeWrite();
            }

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             * Enabled aggressive block sorting
             * Enabled unnecessary exception pruning
             * Enabled aggressive exception aggregation
             */
            @Override
            public void onFailure(Throwable param1) {
                boolean v3;
                SslEndPoint v2 = SslConnection.this.sslEndPoint;
                synchronized (v2) {
                    if (LOG.isDebugEnabled()) {
                        LOG.debug("IncompleteWriteCB failed {}", SslConnection.this, param1);
                    }
                    ByteBufferUtil.rewind(SslConnection.this.encryptedOutBuffer);
                    SslConnection.this.releaseEncryptedOutBuffer();
                    SslConnection.setFlushState(SslConnection.this, FlushState.IDLE);
                    v3 = SslConnection.this.fillState == FillState.WAIT_FOR_FLUSH || SslConnection.this.fillState == FillState.INTERESTED;
                    if (v3) {
                        SslConnection.setFillState(SslConnection.this, FillState.IDLE);
                    }
                }
                SslConnection.this.executor().execute(() -> {
                    if (v3) {
                        SslConnection.this.sslEndPoint.getConnectionListener().onFail(param1);
                    }
                    SslConnection.this.sslEndPoint.getWriteFlusher().onFail(param1);
                });
            }

            @Override
            public BlockingAware.BlockingBehavior getExecutorMode() {
                return SslConnection.this.sslEndPoint.getWriteFlusher().getFlushState();
            }

            public String toString() {
                return String.format("SSL@%h.DEP.writeCallback", SslConnection.this);
            }

        }
    }

    private abstract class NamedRunnable
    implements Runnable,
    BlockingAware {
        private final String name;

        public NamedRunnable(String param2) {
            this.name = param2;
        }

        public String toString() {
            return String.format("SSL:%s:%s:%s", new Object[]{SslConnection.this, this.name, SslConnection.this.newSslEndPoint()});
        }
    }

    private static enum FlushState {
        IDLE,
        WRITING,
        WAIT_FOR_FILL;

    }

    private static enum FillState {
        IDLE,
        INTERESTED,
        WAIT_FOR_FLUSH;

    }

    private static enum HandshakeState {
        INITIAL,
        HANDSHAKE,
        SUCCEEDED,
        FAILED;

    }

    public static AtomicReference accessHandshakeState(SslConnection inst) {
        return inst.handshakeState;
    }

    public static int accessIntState(SslConnection inst) {
        return inst.flushStatus;
    }

    public static boolean accessPeerClosed(SslConnection inst) {
        return inst.handshakeFailed;
    }

    public static AsyncOperationListener accessReadCallback(SslConnection inst) {
        return inst.readCallback;
    }
}
