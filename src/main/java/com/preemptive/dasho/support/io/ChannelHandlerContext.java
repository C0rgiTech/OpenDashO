package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.concurrent.AsyncOperationListener;
import com.preemptive.dasho.support.concurrent.BlockingAware;
import com.preemptive.dasho.support.http.ChunkedStream;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.NetworkConnection;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import java.lang.invoke.LambdaMetafactory;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeoutException;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public abstract class ChannelHandlerContext
implements ChunkedStream {
    private static final Logger pipeline = ResourceLoader.getLogger(ChannelHandlerContext.class);
    private final List<ChunkedStream.StreamListener> childContexts = new CopyOnWriteArrayList<ChunkedStream.StreamListener>();
    private final long nextChildId = System.currentTimeMillis();
    private final NetworkConnection handler;
    private final Executor executor;
    private final AsyncOperationListener handlerState;
    private int invokeMask = 2048;

    public ChannelHandlerContext(NetworkConnection param1, Executor param2) {
        if (param2 == null) {
            throw new IllegalArgumentException("Executor must not be null!");
        }
        this.handler = param1;
        this.executor = param2;
        this.handlerState = new HandlerFutureListener();
    }

    public void notifyHandlerAdded(ChunkedStream.StreamListener param1) {
        this.childContexts.add(param1);
    }

    public int getInvokeMask() {
        return this.invokeMask;
    }

    public void setInvokeMask(int param1) {
        this.invokeMask = param1;
    }

    public Executor executor() {
        return this.executor;
    }

   public void notifyHandlerRemoved(AsyncOperationListener param1, Throwable param2) {
      Runnable v3 = () -> {
         try {
            param1.onFailure(param2);
         } catch (Exception var3x) {
            pipeline.debug(var3x);
         }
      };
      switch (BlockingAware.behaviorOf(param1)) {
         case BLOCKING:
            try {
               this.executor().execute(v3);
            } catch (RejectedExecutionException var5) {
               pipeline.debugThrowable(var5);
               param1.onFailure(param2);
            }
            break;
         case NON_BLOCKING:
            v3.run();
            break;
         case EITHER:
            BlockingAware.runNonBlocking(v3);
      }
   }

    public void invokeChannelActive() {
        if (pipeline.isDebugEnabled()) {
            pipeline.debug("fillInterested {}", this);
        }
        this.getConnector().onDataAvailable(this.handlerState);
    }

    public void invokeHandlerAdded(AsyncOperationListener param1) {
        this.getConnector().removeConnection(param1);
    }

    public boolean isRemoved() {
        return this.getConnector().isFillInterested2();
    }

    public abstract void invokeChannelReadComplete();

    public void onFillInterestedFailed(Throwable param1) {
        if (pipeline.isDebugEnabled()) {
            pipeline.debug("{} onFillInterestedFailed {}", this, param1);
        }
        if (!this.handler.isOpen()) return;
        boolean v2 = true;
        if (!v2) return;
        if (this.handler.isFillInterested()) {
            this.handler.close();
            return;
        }
        this.handler.shutdownOutput2();
        this.invokeChannelActive();
    }

    @Override
    public void fillInterested() {
        if (pipeline.isDebugEnabled()) {
            pipeline.debug("onOpen {}", this);
        }
        Iterator<ChunkedStream.StreamListener> v1 = this.childContexts.iterator();
        while (v1.hasNext()) {
            ChunkedStream.StreamListener v2 = v1.next();
            this.notifyHandlerRemovedEvent(v2);
        }
        return;
    }

    private final void notifyHandlerRemovedEvent(ChunkedStream.StreamListener param1) {
        try {
            param1.onOpened(this);
        }
        catch (Throwable v2) {
            pipeline.debugWithError("Failure while notifying listener " + param1, v2);
        }
    }

    @Override
    public void invokeChannelInactive() {
        if (pipeline.isDebugEnabled()) {
            pipeline.debug("onClose {}", this);
        }
        Iterator<ChunkedStream.StreamListener> v1 = this.childContexts.iterator();
        while (v1.hasNext()) {
            ChunkedStream.StreamListener v2 = v1.next();
            this.notifyExceptionCaughtEvent(v2);
        }
        return;
    }

    private final void notifyExceptionCaughtEvent(ChunkedStream.StreamListener param1) {
        try {
            param1.onClosed(this);
        }
        catch (Throwable v2) {
            pipeline.debugWithError("Failure while notifying listener " + param1, v2);
        }
    }

    @Override
    public NetworkConnection getConnector() {
        return this.handler;
    }

    @Override
    public void close() {
        this.getConnector().close();
    }

    @Override
    public boolean isFillInterested() {
        return true;
    }

    public final String toString() {
        return String.format("%s@%h::%s", this.getClass().getSimpleName(), this, this.getConnector());
    }

    public String getDescription() {
        return String.format("%s@%h", this.getClass().getSimpleName(), this);
    }

    private static /* synthetic */ void invokeHandlerRemovedWithCause(AsyncOperationListener param0, Throwable param1) {
        try {
            param0.onFailure(param1);
            return;
        }
        catch (Exception v2) {
            pipeline.debug(v2);
            return;
        }
    }

    private class HandlerFutureListener
    implements AsyncOperationListener {
        private HandlerFutureListener() {
        }

        @Override
        public void onComplete() {
            ChannelHandlerContext.this.invokeChannelReadComplete();
        }

        @Override
        public void onFailure(Throwable param1) {
            ChannelHandlerContext.this.onFillInterestedFailed(param1);
        }

        public String toString() {
            return String.format("AC.ReadCB@%h{%s}", ChannelHandlerContext.this, ChannelHandlerContext.this);
        }

    }
}
