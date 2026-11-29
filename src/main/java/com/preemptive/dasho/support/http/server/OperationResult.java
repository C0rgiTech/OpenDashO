package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.concurrent.AsyncOperationListener;
import com.preemptive.dasho.support.concurrent.BlockingAware;
import com.preemptive.dasho.support.logging.Logger;
import java.io.Closeable;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import org.eclipse.jetty.util.ConstantThrowable;

public class OperationResult {
    private static final Logger LOG = ResourceLoader.getLogger(OperationResult.class);
    private static final Throwable IDLE_MARKER = new ConstantThrowable("IDLE");
    private static final Throwable SUCCEEDED_MARKER = new ConstantThrowable("SUCCEEDED");
    private static final Throwable FAILED_MARKER = new ConstantThrowable("FAILED");
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition completedSignal = this.lock.newCondition();
    private final Condition stateSignal = this.lock.newCondition();
    private PendingOperation state = new PendingOperation();

    @Deprecated
    public long getElapsedMillis() {
        return -1L;
    }

   public OperationResult.PendingOperation getState() throws IOException {
      long v1 = this.getElapsedMillis();
      this.lock.lock();

      OperationResult.PendingOperation v3;
      try {
         while (this.state.failure != IDLE_MARKER) {
            if (v1 > 0L && v1 < 4611686018427387903L) {
               if (!this.completedSignal.await(v1 * 2L, TimeUnit.MILLISECONDS)) {
                  throw new IOException(new TimeoutException());
               }
            } else {
               this.completedSignal.await();
            }
         }

         this.state.failure = null;
         v3 = this.state;
      } catch (InterruptedException var7) {
         throw new InterruptedIOException();
      } finally {
         this.lock.unlock();
      }

      return v3;
   }
   public boolean completeExceptionally(Throwable param1) {
      Objects.requireNonNull(param1);
      this.lock.lock();

      try {
         if (this.state.failure == null) {
            this.state.failure = new OperationResult.OperationInterruptedException(param1);
            this.stateSignal.signalAll();
            return true;
         }
      } finally {
         this.lock.unlock();
      }

      return false;
   }

    public void setState(PendingOperation param1) {
        LOG.debug2("Blocker not complete {}", param1);
        if (LOG.isDebugEnabled()) {
            LOG.debugThrowable(new Throwable());
        }
    }

    public static /* synthetic */ PendingOperation access$setState(OperationResult param0, PendingOperation param1) {
        param0.state = param1;
        return param1;
    }

    private static class OperationInterruptedException
    extends Exception {
        public OperationInterruptedException(Throwable param1) {
            super(param1);
        }
    }

    private static class OperationTimeoutException
    extends TimeoutException {
        private OperationTimeoutException() {
        }

    }

    public class PendingOperation
    implements AsyncOperationListener,
    Closeable {
        private Throwable failure = IDLE_MARKER;

        @Override
        public BlockingAware.BlockingBehavior getExecutorMode() {
            return BlockingAware.BlockingBehavior.NON_BLOCKING;
        }

        @Override
        public void onComplete() {
            OperationResult.this.lock.lock();
            try {
                if (this.failure == null) {
                    this.failure = SUCCEEDED_MARKER;
                    OperationResult.this.stateSignal.signalAll();
                    return;
                }
                LOG.debug2("Succeeded after {}", this.failure.toString());
                if (!LOG.isDebugEnabled()) return;
                LOG.debugThrowable(this.failure);
                return;
            }
            finally {
                OperationResult.this.lock.unlock();
                return;
            }
        }

        @Override
        public void onFailure(Throwable param1) {
            block9: {
                block7: {
                    block6: {
                        block8: {
                            block5: {
                                block4: {
                                    OperationResult.this.lock.lock();
                                    try {
                                        if (this.failure != null) break block4;
                                        if (param1 != null) break block5;
                                    }
                                    catch (Throwable v2) {
                                        OperationResult.this.lock.unlock();
                                        throw v2;
                                    }
                                    this.failure = FAILED_MARKER;
                                    break block6;
                                }
                                if (!(this.failure instanceof OperationTimeoutException) && !(this.failure instanceof OperationInterruptedException)) break block7;
                                break block8;
                            }
                            this.failure = param1 instanceof OperationTimeoutException ? new IOException(param1) : param1;
                        }
                        if (LOG.isDebugEnabled()) {
                            LOG.debugThrowableMessage("Failed after {}", this.failure);
                        }
                        break block9;
                    }
                    OperationResult.this.stateSignal.signalAll();
                    break block9;
                }
                LOG.debug2("Failed after {}: {}", this.failure, param1);
                if (LOG.isDebugEnabled()) {
                    LOG.debugThrowable(this.failure);
                    LOG.debugThrowable(param1);
                }
            }
            OperationResult.this.lock.unlock();
        }

      public void cancel() throws IOException {
         long v1 = OperationResult.this.getElapsedMillis();
         OperationResult.this.lock.lock();

         try {
            while (this.failure == null) {
               if (v1 > 0L) {
                  long v3 = Math.min(v1 / 2L, 1000L);
                  if (!OperationResult.this.stateSignal.await(v1 + v3, TimeUnit.MILLISECONDS)) {
                     this.failure = new OperationResult.OperationTimeoutException();
                  }
               } else {
                  OperationResult.this.stateSignal.await();
               }
            }

            if (this.failure != OperationResult.SUCCEEDED_MARKER) {
               if (this.failure == OperationResult.IDLE_MARKER) {
                  throw new IllegalStateException("IDLE");
               }

               if (this.failure instanceof IOException) {
                  throw (IOException)this.failure;
               }

               if (this.failure instanceof CancellationException) {
                  throw (CancellationException)this.failure;
               }

               if (this.failure instanceof RuntimeException) {
                  throw (RuntimeException)this.failure;
               }

               if (this.failure instanceof Error) {
                  throw (Error)this.failure;
               }

               throw new IOException(this.failure);
            }
         } catch (InterruptedException var9) {
            this.failure = var9;
            throw new InterruptedIOException();
         } finally {
            OperationResult.this.lock.unlock();
         }
      }

        @Override
        public void close() {
            OperationResult.this.lock.lock();
            try {
                if (this.failure == IDLE_MARKER) {
                    throw new IllegalStateException("IDLE");
                }
                if (this.failure == null) {
                    OperationResult.this.setState(this);
                }
                if (this.failure != null && this.failure != SUCCEEDED_MARKER) {
                    OperationResult.access$setState(OperationResult.this, new PendingOperation());
                } else {
                    this.failure = IDLE_MARKER;
                }
                OperationResult.this.completedSignal.signalAll();
                OperationResult.this.stateSignal.signalAll();
            } finally {
                OperationResult.this.lock.unlock();
            }
        }

        public String toString() {
            OperationResult.this.lock.lock();
            try {
                String v1 = String.format("%s@%x{%s}", PendingOperation.class.getSimpleName(), this.hashCode(), this.failure);
                return v1;
            }
            finally {
                OperationResult.this.lock.unlock();
            }
        }

        public static /* synthetic */ Throwable access$setFailure(PendingOperation param0, Throwable param1) {
            param0.failure = param1;
            return param1;
        }
    }

    public static Throwable access$getIdleMarker() {
        return IDLE_MARKER;
    }

    public static ReentrantLock access$getLock(OperationResult inst) {
        return inst.lock;
    }

    public static Throwable access$getSucceededMarker() {
        return SUCCEEDED_MARKER;
    }

    public static Condition access$getCompletedSignal(OperationResult inst) {
        return inst.stateSignal;
    }

    public static Logger access$getLog() {
        return LOG;
    }

    public static Throwable access$getFailedMarker() {
        return FAILED_MARKER;
    }

    public static Condition access$getStateSignal(OperationResult inst) {
        return inst.completedSignal;
    }
}
