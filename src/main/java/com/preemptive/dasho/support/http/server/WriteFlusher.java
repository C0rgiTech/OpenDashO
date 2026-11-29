package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.concurrent.AsyncOperationListener;
import com.preemptive.dasho.support.concurrent.BlockingAware;
import com.preemptive.dasho.support.io.ByteBufferUtil;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.NetworkConnection;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.WritePendingException;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

public abstract class WriteFlusher {
    private static final Logger LOG = ResourceLoader.getLogger(WriteFlusher.class);
    private static final boolean DEBUG = LOG.isDebugEnabled();
    private static final ByteBuffer[] EMPTY_BUFFERS = new ByteBuffer[]{ByteBufferUtil.EMPTY_BUFFER};
    private static final EnumMap<State, Set<State>> TRANSITIONS = new EnumMap(State.class);
    private static final WriteState IDLE_STATE = new IdleState();
    private static final WriteState WRITING_STATE = new WritingState();
    private static final WriteState COMPLETING_STATE = new CompletingState();
    private final NetworkConnection endPoint;
    private final AtomicReference<WriteState> state = new AtomicReference();

    public WriteFlusher(NetworkConnection param1) {
        this.state.set(IDLE_STATE);
        this.endPoint = param1;
    }

    private final boolean updateState(WriteState param1, WriteState param2) {
        if (!this.isTransitionAllowed(param1, param2)) {
            throw new IllegalStateException();
        }
        boolean v3 = this.state.compareAndSet(param1, param2);
        if (DEBUG) {
            LOG.debug("update {}:{}{}{}", this, param1, v3 ? "-->" : "!->", param2);
        }
        return v3;
    }

    private final boolean isTransitionAllowed(WriteState param1, WriteState param2) {
        Set<State> v3 = TRANSITIONS.get((Object)param1.getState());
        if (!v3.contains((Object)param2.getState())) {
            LOG.debug2("{}: {} -> {} not allowed", this, param1, param2);
            return false;
        }
        return true;
    }

    public BlockingAware.BlockingBehavior getFlushState() {
        BlockingAware.BlockingBehavior blockingBehavior;
        WriteState v1 = this.state.get();
        if (v1 instanceof PendingState) {
            blockingBehavior = ((PendingState)v1).getFlushState();
            return blockingBehavior;
        }
        blockingBehavior = BlockingAware.BlockingBehavior.BLOCKING;
        return blockingBehavior;
    }

    public abstract void onEvent();

    public void write(AsyncOperationListener param1, ByteBuffer ... param2) throws WritePendingException {
        WriteState v32 = null; Throwable v33 = null;
        block11: {
                block12: {
                block10: {
                    Objects.requireNonNull(param1);
                    if (this.isFailed()) {
                        this.failCallback(param1, new Throwable[0]);
                        return;
                    }
                    if (DEBUG) {
                        LOG.debug("write: {} {}", this, ByteBufferUtil.toHexStringAll(param2));
                    }
                    if (!this.updateState(IDLE_STATE, WRITING_STATE)) {
                        throw new WritePendingException();
                    }
                    try {
                        if ((param2 = this.flushBuffers(param2)) == null) break block10;
                    }
                    catch (java.io.IOException v35) {
                        throw new java.io.UncheckedIOException(v35);
                    }
                    if (DEBUG) {
                        LOG.debug("flushed incomplete", new Object[0]);
                    }
                    if (!this.updateState(WRITING_STATE, v32 = new PendingState(param2, param1))) {
                        this.failCallback(param1, new Throwable[0]);
                        return;
                    }
                    this.onEvent();
                    return;
                }
                try {
                    if (this.updateState(WRITING_STATE, IDLE_STATE)) {
                        param1.onComplete();
                        return;
                    }
                    break block11;
                }
                catch (Throwable v34) {
                    v33 = v34;
                    if (!DEBUG) break block12;
                    LOG.debugThrowableMessage("write exception", v34);
                }
            }
            if (this.updateState(WRITING_STATE, new FailedState(v33))) {
                param1.onFailure(v33);
                return;
            }
            this.failCallback(param1, v33);
            return;
        }
        this.failCallback(param1, new Throwable[0]);
    }

    private final void failCallback(AsyncOperationListener param1, Throwable ... param2) {
        while (true) {
            WriteState v3 = this.state.get();
            State v6 = v3.getState();
            Throwable v5;
            if (v6 == State.FAILED) {
                v5 = ((FailedState)v3).getFailure();
            } else if (v6 == State.IDLE) {
                for (int v7 = 0; v7 < param2.length; ++v7) {
                    WriteFlusher.LOG.debug(param2[v7]);
                }
                return;
            } else {
                IllegalStateException v4 = new IllegalStateException();
                if (!this.state.compareAndSet(v3, new FailedState(v4))) {
                    continue;
                }
                v5 = v4;
            }
            for (int v8 = 0; v8 < param2.length; ++v8) {
                Throwable v9 = param2[v8];
                if (v9 == v5) continue;
                v5.addSuppressed(v9);
            }
            param1.onFailure(v5);
            return;
        }
    }

    public void completeWrite() {
        java.nio.ByteBuffer[] v42 = null; Throwable v43 = null;
        AsyncOperationListener v3;
        block13: {
            WriteState v1;
            if (DEBUG) {
                LOG.debug("completeWrite: {}", this);
            }
            if ((v1 = this.state.get()).getState() != State.PENDING) {
                return;
            }
            PendingState v2 = (PendingState)v1;
            if (!this.updateState(v2, COMPLETING_STATE)) {
                return;
            }
            v3 = v2.callback;
            try {
                if ((v42 = this.flushBuffers(v42)) != null) {
                    if (DEBUG) {
                        LOG.debug("flushed incomplete {}", ByteBufferUtil.toHexStringAll(v42));
                    }
                } else {
                    if (this.updateState(COMPLETING_STATE, IDLE_STATE)) {
                        v3.onComplete();
                        return;
                    }
                    this.failCallback(v3, new Throwable[0]);
                    return;
                }
                if (v42 != v2.getByteBuffers()) {
                    v2 = new PendingState(v42, v3);
                }
                if (!this.updateState(COMPLETING_STATE, v2)) {
                    this.failCallback(v3, new Throwable[0]);
                    return;
                }
                this.onEvent();
                return;
            }
            catch (Throwable v44) {
                v43 = v44;
                if (DEBUG) {
                    LOG.debugThrowableMessage("completeWrite exception", v44);
                }
                if (!this.updateState(COMPLETING_STATE, new FailedState(v43))) break block13;
            }
            v3.onFailure(v43);
            return;
        }
        this.failCallback(v3, v43);
    }

   public ByteBuffer[] flushBuffers(ByteBuffer[] param1) throws IOException {
      boolean v2 = true;

      while (v2 && param1 != null) {
         long v3 = ByteBufferUtil.remainingTotal(param1);
         boolean v5 = this.endPoint.flush(param1);
         long v6 = ByteBufferUtil.remainingTotal(param1);
         long v8 = v3 - v6;
         if (LOG.isDebugEnabled()) {
            LOG.debug("Flushed={} written={} remaining={} {}", v5, v8, v6, this);
         }

         if (v8 > 0L) {
            var v10 = this.endPoint.getEndPoint();
            if (v10 instanceof WriteFlusher.FlushedListener) {
               ((WriteFlusher.FlushedListener)v10).addBytesIn(v8);
            }
         }

         if (v5) {
            return null;
         }

         v2 = v8 > 0L;
         var var12 = 0;

         while (true) {
            if (var12 == param1.length) {
               param1 = null;
               var12 = 0;
            } else {
               int v11 = param1[var12].remaining();
               if (v11 <= 0) {
                  var12++;
                  v2 = true;
                  continue;
               }
            }

            if (var12 > 0) {
               param1 = Arrays.copyOfRange(param1, var12, param1.length);
            }
            break;
         }
      }

      if (LOG.isDebugEnabled()) {
         LOG.debug("!fully flushed {}", this);
      }

      return param1 == null ? EMPTY_BUFFERS : param1;
   }

   public boolean onFail(Throwable param1) {
      while (true) {
         var v2 = this.state.get();
         switch (v2.getState()) {
            case FAILED:
            case IDLE:
               if (DEBUG) {
                  LOG.debugThrowableMessage("ignored: " + this, param1);
               }

               return false;
            case PENDING:
               if (DEBUG) {
                  LOG.debugThrowableMessage("failed: " + this, param1);
               }

               var v3 = (WriteFlusher.PendingState)v2;
               if (!this.updateState(v3, new WriteFlusher.FailedState(param1))) {
                  break;
               }

               v3.callback.onFailure(param1);
               return true;
            case WRITING:
            case COMPLETING:
               if (DEBUG) {
                  LOG.debugThrowableMessage("failed: " + this, param1);
               }

               if (!this.updateState(v2, new WriteFlusher.FailedState(param1))) {
                  break;
               }

               return true;
            default:
               throw new IllegalStateException();
         }
      }
   }

    public void onClose() {
        switch (this.state.get().getState()) {
            default: {
                this.onFail(new ClosedChannelException());
                return;
            }
            case FAILED:
            case IDLE:
        }
    }

    public final boolean isFailed() {
        return this.isState(State.FAILED);
    }

    private final boolean isState(State param1) {
        if (this.state.get().getState() != param1) return false;
        return true;
    }

   public String toStateString() {
      switch (this.state.get().getState()) {
         case FAILED:
            return "F";
         case IDLE:
            return "-";
         case PENDING:
            return "P";
         case WRITING:
            return "W";
         case COMPLETING:
            return "C";
         default:
            return "?";
      }
   }

    public String toString() {
        WriteState v1 = this.state.get();
        return String.format("WriteFlusher@%x{%s}->%s", this.hashCode(), v1, v1 instanceof PendingState ? ((PendingState)v1).callback : null);
    }

    static {
        TRANSITIONS.put(State.IDLE, EnumSet.of(State.WRITING));
        TRANSITIONS.put(State.WRITING, EnumSet.of(State.IDLE, State.PENDING, State.FAILED));
        TRANSITIONS.put(State.PENDING, EnumSet.of(State.COMPLETING, State.IDLE, State.FAILED));
        TRANSITIONS.put(State.COMPLETING, EnumSet.of(State.IDLE, State.PENDING, State.FAILED));
        TRANSITIONS.put(State.FAILED, EnumSet.noneOf(State.class));
    }

    public static interface FlushedListener {
        public void addBytesIn(long var1) throws IOException;
    }

    private class PendingState
    extends WriteState {
        private final AsyncOperationListener callback;
        private final ByteBuffer[] buffers;

        private PendingState(ByteBuffer[] param2, AsyncOperationListener param3) {
            super(State.PENDING);
            this.buffers = param2;
            this.callback = param3;
        }

        public ByteBuffer[] getByteBuffers() {
            return this.buffers;
        }

        public final BlockingAware.BlockingBehavior getFlushState() {
            return BlockingAware.behaviorOf(this.callback);
        }

    }

    private static class CompletingState
    extends WriteState {
        private CompletingState() {
            super(State.COMPLETING);
        }

    }

    private static class FailedState
    extends WriteState {
        private final Throwable failure;

        private FailedState(Throwable param1) {
            super(State.FAILED);
            this.failure = param1;
        }

        public Throwable getFailure() {
            return this.failure;
        }

    }

    private static class WritingState
    extends WriteState {
        private WritingState() {
            super(State.WRITING);
        }

    }

    private static class IdleState
    extends WriteState {
        private IdleState() {
            super(State.IDLE);
        }

    }

    private static class WriteState {
        private final State state;

        private WriteState(State param1) {
            this.state = param1;
        }

        public State getState() {
            return this.state;
        }

        public String toString() {
            return String.format("%s", new Object[]{this.state});
        }

    }

    private static enum State {
        IDLE,
        WRITING,
        PENDING,
        COMPLETING,
        FAILED;

    }
}
