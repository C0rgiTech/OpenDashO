package com.preemptive.dasho;

import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.ReentrantLockGuard;
import java.io.IOException;

public abstract class AbstractLifeCycle
implements AsyncOperationListener {
    private ReentrantLockGuard logger = new ReentrantLockGuard();
    private LifeCycleTransition started;
    private boolean state;

    public AbstractLifeCycle() {
        this.started = LifeCycleTransition.IDLE;
    }

    public AbstractLifeCycle(boolean param1) {
        this.started = param1 ? LifeCycleTransition.SUCCEEDED : LifeCycleTransition.IDLE;
    }

    public abstract LifeCycleState process() throws Throwable;

    public void completed() {
    }

    public void failed(Throwable param1) {
    }

    /*
     * Exception decompiling
     */
    public void stop() {
        boolean v1 = false;
        ReentrantLockGuard.LockHandle v2 = this.logger.acquire();
        try {
            switch (this.started) {
                case PENDING:
                case CALLED:
                    break;
                case IDLE:
                    this.started = AbstractLifeCycle.LifeCycleTransition.PROCESSING;
                    v1 = true;
                    break;
                case PROCESSING:
                    this.state = true;
                    break;
                case FAILED:
                case SUCCEEDED:
                    break;
                case CLOSED:
                default:
                    throw new IllegalStateException(this.toString());
            }
            if (v1) {
                this.doStart();
            }
        } finally {
            if (v2 != null) {
                v2.close();
            }
        }
    }

    /*
     * Exception decompiling
     */
    private final void doStart() {
        boolean v1 = false;
        while (true) {
            AbstractLifeCycle.LifeCycleState v2;
            try {
                v2 = this.process();
            } catch (Throwable var7) {
                this.onFailure(var7);
                break;
            }

            ReentrantLockGuard.LockHandle v3 = this.logger.acquire();
            boolean v4 = true;
            try {
                switch (this.started) {
                    case PENDING:
                    case IDLE:
                    default:
                        throw new IllegalStateException(String.format("%s[action=%s]", this, v2));
                    case CALLED:
                        switch (v2) {
                            case SCHEDULED:
                                this.started = AbstractLifeCycle.LifeCycleTransition.PROCESSING;
                                break;
                            default:
                                throw new IllegalStateException(String.format("%s[action=%s]", this, v2));
                        }
                        break;
                    case PROCESSING:
                        switch (v2) {
                            case IDLE:
                                if (this.state) {
                                    this.state = false;
                                    this.started = AbstractLifeCycle.LifeCycleTransition.PROCESSING;
                                    break;
                                }
                                this.started = AbstractLifeCycle.LifeCycleTransition.IDLE;
                                v4 = false;
                                break;
                            case SCHEDULED:
                                this.started = AbstractLifeCycle.LifeCycleTransition.PENDING;
                                v4 = false;
                                break;
                            case SUCCEEDED:
                                this.state = false;
                                this.started = AbstractLifeCycle.LifeCycleTransition.SUCCEEDED;
                                v1 = true;
                                v4 = false;
                                break;
                            default:
                                throw new IllegalStateException(String.format("%s[action=%s]", this, v2));
                        }
                        break;
                    case FAILED:
                    case SUCCEEDED:
                    case CLOSED:
                        v4 = false;
                        break;
                }
            } finally {
                if (v3 != null) {
                    v3.close();
                }
            }

            if (!v4) {
                break;
            }
        }

        if (v1) {
            this.completed();
        }
    }

    @Override
    public void onComplete() {
        boolean v1 = false;
        ReentrantLockGuard.LockHandle v2 = this.logger.acquire();
        try {
            switch (this.started) {
                case PENDING:
                    this.started = AbstractLifeCycle.LifeCycleTransition.PROCESSING;
                    v1 = true;
                    break;
                case CALLED:
                case IDLE:
                case SUCCEEDED:
                default:
                    throw new IllegalStateException(this.toString());
                case PROCESSING:
                    this.started = AbstractLifeCycle.LifeCycleTransition.CALLED;
                case FAILED:
                case CLOSED:
                    break;
            }
        } finally {
            if (v2 != null) {
                v2.close();
            }
        }

        if (v1) {
            this.doStart();
        }
    }

    @Override
    public void onFailure(Throwable param1) {
        boolean v2 = false;
        ReentrantLockGuard.LockHandle v3 = this.logger.acquire();
        try {
            switch (this.started) {
                case PENDING:
                case PROCESSING:
                    this.started = AbstractLifeCycle.LifeCycleTransition.FAILED;
                    v2 = true;
                case CALLED:
                case IDLE:
                case FAILED:
                case SUCCEEDED:
                case CLOSED:
                    break;
                default:
                    throw new IllegalStateException(this.toString());
            }
        } finally {
            if (v3 != null) {
                v3.close();
            }
        }

        if (v2) {
            this.failed(param1);
        }
    }

   public void stopComplete() {
       String v1 = null;
      var v2 = this.logger.acquire();

      try {
         switch (this.started) {
            case IDLE:
            case FAILED:
            case SUCCEEDED:
               this.started = AbstractLifeCycle.LifeCycleTransition.CLOSED;
               break;
            case PROCESSING:
            default:
               v1 = String.format("Close %s in state %s", this, this.started);
               this.started = AbstractLifeCycle.LifeCycleTransition.CLOSED;
            case CLOSED:
         }
      } catch (Throwable var6) {
         if (v2 != null) {
            try {
               v2.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }
         }

         throw var6;
      }

      if (v2 != null) {
         v2.close();
      }

      if (v1 != null) {
         this.failed(new IOException(v1));
      }
   }

    public boolean isStarted() {
        boolean bl;
        ReentrantLockGuard.LockHandle v1 = this.logger.acquire();
        try {
            bl = this.started == LifeCycleTransition.CLOSED;
        } finally {
            if (v1 != null) {
                v1.close();
            }
        }
        return bl;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean isStopped() {
        ReentrantLockGuard.LockHandle v1 = this.logger.acquire();
        try {
            switch (this.started) {
                case IDLE:
                    return true;
                case PROCESSING:
                default:
                    return false;
                case FAILED:
                case SUCCEEDED:
                    this.state = false;
                    this.started = AbstractLifeCycle.LifeCycleTransition.IDLE;
                    return true;
            }
        } finally {
            if (v1 != null) {
                v1.close();
            }
        }
    }

    public String toString() {
        return String.format("%s@%x[%s]", new Object[]{this.getClass().getSimpleName(), this.hashCode(), this.started});
    }

    protected static enum LifeCycleState {
        IDLE,
        SCHEDULED,
        SUCCEEDED;

    }

    private static enum LifeCycleTransition {
        IDLE,
        PROCESSING,
        PENDING,
        CALLED,
        SUCCEEDED,
        FAILED,
        CLOSED;

    }
}

