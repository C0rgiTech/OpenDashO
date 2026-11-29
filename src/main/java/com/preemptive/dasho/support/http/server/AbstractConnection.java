package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.concurrent.AsyncOperationListener;
import com.preemptive.dasho.support.io.ByteBufferUtil;
import com.preemptive.dasho.support.io.ChannelHandlerContext;
import com.preemptive.dasho.support.http.ChunkedStream;
import com.preemptive.dasho.support.concurrent.FillInterest;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.NetworkConnection;
import com.preemptive.dasho.support.concurrent.TimeoutMonitor;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

public abstract class AbstractConnection
extends TimeoutMonitor
implements NetworkConnection {
    private static final Logger LOG = ResourceLoader.getLogger(AbstractConnection.class);
    private final AtomicReference<ConnectionState> connectionState = new AtomicReference<ConnectionState>(ConnectionState.OPEN);
    private final long creationTime = System.currentTimeMillis();
    private volatile ChunkedStream endPoint;
    private final FillInterest connectionListener = new FillInterest(){

        @Override
        public void onEvent() throws IOException {
            AbstractConnection.this.onConnectionClosed();
        }
    };
    private final WriteFlusher writeFlusher = new WriteFlusher(this){

        @Override
        public void onEvent() {
            AbstractConnection.this.onConnectionOpened();
        }
    };

    public AbstractConnection(ScheduledTaskExecutor param1) {
        super(param1);
    }

    /*
     * Exception decompiling
     */
   public final void internalError() {
      if (LOG.isDebugEnabled()) {
         LOG.debug("shutdownInput {}", this);
      }

      while (true) {
         var v1 = this.connectionState.get();
         switch (v1) {
            case OPEN:
               if (this.connectionState.compareAndSet(v1, AbstractConnection.ConnectionState.ISHUTTING)) {
                  try {
                     this.onFillable();
                  } finally {
                     if (!this.connectionState.compareAndSet(AbstractConnection.ConnectionState.ISHUTTING, AbstractConnection.ConnectionState.ISHUT)) {
                        if (this.connectionState.get() != AbstractConnection.ConnectionState.CLOSED) {
                           throw new IllegalStateException();
                        }

                        this.handleFailure(null);
                     }
                  }

                  return;
               }
               break;
            case ISHUTTING:
            case ISHUT:
               return;
            case OSHUTTING:
               if (this.connectionState.compareAndSet(v1, AbstractConnection.ConnectionState.CLOSED)) {
                  return;
               }
               break;
            case OSHUT:
               if (this.connectionState.compareAndSet(v1, AbstractConnection.ConnectionState.CLOSED)) {
                  this.handleFailure(null);
                  return;
               }
               break;
            case CLOSED:
               return;
         }
      }
   }

    @Override
   public final void shutdownOutput2() {
      if (LOG.isDebugEnabled()) {
         LOG.debug("shutdownOutput {}", this);
      }

      while (true) {
         var v1 = this.connectionState.get();
         switch (v1) {
            case OPEN:
               if (this.connectionState.compareAndSet(v1, AbstractConnection.ConnectionState.OSHUTTING)) {
                  try {
                     this.shutdownOutput();
                  } finally {
                     if (!this.connectionState.compareAndSet(AbstractConnection.ConnectionState.OSHUTTING, AbstractConnection.ConnectionState.OSHUT)) {
                        if (this.connectionState.get() != AbstractConnection.ConnectionState.CLOSED) {
                           throw new IllegalStateException();
                        }

                        this.handleFailure(null);
                     }
                  }

                  return;
               }
               break;
            case ISHUTTING:
               if (this.connectionState.compareAndSet(v1, AbstractConnection.ConnectionState.CLOSED)) {
                  return;
               }
               break;
            case ISHUT:
               if (this.connectionState.compareAndSet(v1, AbstractConnection.ConnectionState.CLOSED)) {
                  this.handleFailure(null);
                  return;
               }
               break;
            case OSHUTTING:
            case OSHUT:
               return;
            case CLOSED:
               return;
         }
      }
   }

    @Override
    public final void close() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("close {}", this);
        }
        this.closeWithCause(null);
    }

   public final void closeWithCause(Throwable param1) {
      if (LOG.isDebugEnabled()) {
         LOG.debug("close({}) {}", param1, this);
      }

      while (true) {
         var v2 = this.connectionState.get();
         switch (v2) {
            case OPEN:
            case ISHUT:
            case OSHUT:
               if (this.connectionState.compareAndSet(v2, AbstractConnection.ConnectionState.CLOSED)) {
                  this.handleFailure(param1);
                  return;
               }
               break;
            case ISHUTTING:
            case OSHUTTING:
               if (this.connectionState.compareAndSet(v2, AbstractConnection.ConnectionState.CLOSED)) {
                  return;
               }
               break;
            case CLOSED:
               return;
         }
      }
   }

    public void onFillable() {
    }

    public void shutdownOutput() {
    }

    private final void handleFailure(Throwable param1) {
        try {
            this.onIdleExpired();
        }
        finally {
            if (param1 != null) {
                this.onConnectionFailed(param1);
                return;
            }
            this.onClosed();
            return;
        }
    }

    public void onIdleExpired() {
    }

    public void onConnectionFailed(Throwable param1) {
        super.onClosed();
        this.writeFlusher.onFail(param1);
        this.connectionListener.onFail(param1);
    }

    @Override
   public boolean isFillInterested() {
      switch ((AbstractConnection.ConnectionState)this.connectionState.get()) {
         case OSHUTTING:
         case OSHUT:
         case CLOSED:
            return true;
         default:
            return false;
      }
   }

    @Override
   public boolean isClosed() {
      switch ((AbstractConnection.ConnectionState)this.connectionState.get()) {
         case ISHUTTING:
         case ISHUT:
         case CLOSED:
            return true;
         case OSHUTTING:
         case OSHUT:
         default:
            return false;
      }
   }

    @Override
   public boolean isOpen() {
      switch ((AbstractConnection.ConnectionState)this.connectionState.get()) {
         case CLOSED:
            return false;
         default:
            return true;
      }
   }

    @Override
    public ChunkedStream getEndPoint() {
        return this.endPoint;
    }

    @Override
    public void setConnection(ChunkedStream param1) {
        this.endPoint = param1;
    }

    @Override
    public boolean isOptimizedForDirectBuffers() {
        return false;
    }

    @Override
    public void shutdownOutput22() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("onOpen {}", this);
        }
        if (this.connectionState.get() != ConnectionState.OPEN) {
            throw new IllegalStateException();
        }
    }

    @Override
    public void onClosed() {
        super.onClosed();
        this.writeFlusher.onClose();
        this.connectionListener.onClose();
    }

    @Override
    public void onDataAvailable(AsyncOperationListener param1) {
        this.start();
        this.connectionListener.register(param1);
    }

    @Override
    public boolean removeConnection(AsyncOperationListener param1) {
        this.start();
        return this.connectionListener.tryRegister(param1);
    }

    @Override
    public boolean isFillInterested2() {
        return this.connectionListener.isInterested();
    }

    @Override
    public void write(AsyncOperationListener param1, ByteBuffer ... param2) throws IllegalStateException {
        this.writeFlusher.write(param1, param2);
    }

    public abstract void onConnectionOpened();

    public abstract void onConnectionClosed() throws IOException;

    public FillInterest getConnectionListener() {
        return this.connectionListener;
    }

    public WriteFlusher getWriteFlusher() {
        return this.writeFlusher;
    }

    @Override
    public void onFillInterestedFailed(TimeoutException param1) {
        ChunkedStream v2 = this.endPoint;
        if (v2 != null && !v2.isFillInterested()) {
            return;
        }
        boolean v3 = this.isFillInterested();
        boolean v4 = this.isClosed();
        boolean v5 = this.connectionListener.onFail(param1);
        boolean v6 = this.writeFlusher.onFail(param1);
        if (this.isOpen() && (v3 || v4) && !v5 && !v6) {
            this.close();
            return;
        }
        LOG.debug("Ignored idle endpoint {}", this);
    }

    @Override
    public void upgradeEndPoint(ChunkedStream param1) {
        ChunkedStream v2 = this.getEndPoint();
        if (LOG.isDebugEnabled()) {
            LOG.debug("{} upgrading from {} to {}", this, v2, param1);
        }
        ByteBuffer v3 = v2 instanceof ChunkedStream.ByteBufferSupplier ? ((ChunkedStream.ByteBufferSupplier)((Object)v2)).getAggregateBuffer() : null;
        v2.invokeChannelInactive();
        v2.getConnector().setConnection(param1);
        if (ByteBufferUtil.isEmpty(v3)) {
            if (!(param1 instanceof ChunkedStream.ByteBufferConsumer)) {
                throw new IllegalStateException("Cannot upgrade: " + param1 + " does not implement " + ChunkedStream.ByteBufferConsumer.class.getName());
            }
            ((ChunkedStream.ByteBufferConsumer)((Object)param1)).setAggregateBuffer(v3);
        }
        param1.fillInterested();
    }

    public String toString() {
        return String.format("%s->%s", this.getTypeName(), this.getEndPointDescription());
    }

    public String getTypeName() {
        Class<?> v1 = this.getClass();
        String v2 = v1.getSimpleName();
        while (v2.length() == 0 && v1.getSuperclass() != null) {
            v1 = v1.getSuperclass();
            v2 = v1.getSimpleName();
        }
        return String.format("%s@%h{l=%s,r=%s,%s,fill=%s,flush=%s,to=%d/%d}", new Object[]{v2, this, this.getRemoteSocketAddress2(), this.getRemoteSocketAddress(), this.connectionState.get(), this.connectionListener.toStateString(), this.writeFlusher.toStateString(), this.getTimeout(), this.getCreatedTimestamp()});
    }

    public String getEndPointDescription() {
        ChunkedStream v1 = this.getEndPoint();
        if (v1 == null) {
            return "<null>";
        }
        if (!(v1 instanceof ChannelHandlerContext)) {
            return String.format("%s@%x", v1.getClass().getSimpleName(), v1.hashCode());
        }
        return ((ChannelHandlerContext)v1).getDescription();
    }

    private static enum ConnectionState {
        OPEN,
        ISHUTTING,
        ISHUT,
        OSHUTTING,
        OSHUT,
        CLOSED;

    }
}
