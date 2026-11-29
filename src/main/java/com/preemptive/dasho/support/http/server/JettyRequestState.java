package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.http.HttpException;
import com.preemptive.dasho.support.http.HttpStatus;
import com.preemptive.dasho.support.logging.Logger;
import java.lang.invoke.LambdaMetafactory;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;
import java.util.List;
import java.io.IOException;
import javax.servlet.AsyncListener;
import javax.servlet.ServletContext;
import javax.servlet.UnavailableException;

public class JettyRequestState {
    private static final Logger dispatchType = ResourceLoader.getLogger(JettyRequestState.class);
    private static final long requestState = Long.getLong("org.eclipse.jetty.server.HttpChannelState.DEFAULT_TIMEOUT", 30000L);
    private final HttpChannel asyncContext;
    private List<AsyncListener> asyncSupported;
    private RequestState asyncStarter = RequestState.IDLE;
    private HandlerType asyncTimeout = HandlerType.BLOCKING;
    private ListenerType asyncListeners = ListenerType.OPEN;
    private DispatchType servletContext = DispatchType.IDLE;
    private boolean method = true;
    private boolean stateMachine;
    private boolean pendingListener;
    private long failure = 30000L;
    private AsyncDispatchEvent httpChannel;
    private Thread LOG;

    public JettyRequestState(HttpChannel param1) {
        this.asyncContext = param1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    public RequestState getRequestState() {
        JettyRequestState v1 = this;
        // MONITORENTER : v1
        // MONITOREXIT : v1
        return this.asyncStarter;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void addAsyncListener(AsyncListener param1) {
        JettyRequestState v2 = this;
        synchronized (v2) {
            if (this.asyncSupported == null) {
                this.asyncSupported = new ArrayList<AsyncListener>();
            }
            this.asyncSupported.add(param1);
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean isAsyncStarted() {
        JettyRequestState v1 = this;
        synchronized (v1) {
            return this.stateMachine;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void setAsyncTimeout(long param1) {
        JettyRequestState v3 = this;
        synchronized (v3) {
            this.failure = param1;
            return;
        }
    }

    public long getAsyncTimeout() {
        JettyRequestState v1 = this;
        synchronized (v1) {
            return this.failure;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public AsyncDispatchEvent getAsyncContextInternal() {
        JettyRequestState v1 = this;
        synchronized (v1) {
            return this.httpChannel;
        }
    }

    public String toString() {
        String string;
        JettyRequestState v1 = this;
        synchronized (v1) {
            string = this.getRequestURI();
        }
        return string;
    }

    private final String getRequestURI() {
        return String.format("%s@%x{%s}", this.getClass().getSimpleName(), this.hashCode(), this.getQueryString());
    }

    private final String getQueryString() {
        return String.format("s=%s rs=%s os=%s is=%s awp=%b se=%b i=%b al=%d", new Object[]{this.asyncStarter, this.asyncTimeout, this.asyncListeners, this.servletContext, this.pendingListener, this.stateMachine, this.method, this.asyncSupported == null ? 0 : this.asyncSupported.size()});
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    public String getMethod() {
        JettyRequestState v1 = this;
        // MONITORENTER : v1
        // MONITOREXIT : v1
        return this.getQueryString();
    }

    public boolean isAsyncSupported() {
        JettyRequestState v1 = this;
        synchronized (v1) {
            switch (this.asyncListeners) {
                default: {
                    return false;
                }
                case OPEN:
            }
            this.asyncListeners = ListenerType.COMMITTED;
            return true;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean isAsyncComplete() {
        JettyRequestState v1 = this;
        synchronized (v1) {
            switch (this.asyncListeners) {
                default: {
                    return false;
                }
                case COMMITTED:
            }
            this.asyncListeners = ListenerType.OPEN;
            return true;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean isHandled() {
        JettyRequestState v1 = this;
        synchronized (v1) {
            switch (this.asyncListeners) {
                case OPEN:
                case COMMITTED: {
                    this.asyncListeners = ListenerType.COMPLETED;
                    return true;
                }
            }
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean isCommitted() {
        JettyRequestState v1 = this;
        synchronized (v1) {
            switch (this.asyncListeners) {
                case OPEN: {
                    return false;
                }
            }
            return true;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean isAsync() {
        JettyRequestState v1 = this;
        synchronized (v1) {
            if (this.asyncListeners != ListenerType.COMPLETED) return false;
            return true;
        }
    }

    /*
     * Exception decompiling
     */
   public boolean isExpired() {
      synchronized (this) {
         switch (this.asyncListeners) {
            case OPEN:
               this.asyncContext.getParser().setStatus(500);
               this.asyncListeners = JettyRequestState.ListenerType.ABORTED;
               return true;
            case ABORTED:
               return false;
            default:
               this.asyncListeners = JettyRequestState.ListenerType.ABORTED;
               return true;
         }
      }
   }

        public AsyncState getAsyncState() {
        AsyncState v2 = this.transitionAsyncState(true);
        if (dispatchType.isDebugEnabled()) {
            dispatchType.debug("nextAction(true) {} {}", v2, this.getRequestURI());
        }
        return v2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public AsyncState getCurrentAsyncState() {
        JettyRequestState v1 = this;
        synchronized (v1) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("unhandle {}", this.getRequestURI());
            }
            if (this.asyncStarter == RequestState.HANDLING) {
                this.method = false;
                AsyncState v2 = this.transitionAsyncState(false);
                if (!dispatchType.isDebugEnabled()) return v2;
                dispatchType.debug("nextAction(false) {} {}", new Object[]{v2, this.getRequestURI()});
                return v2;
            }
            throw new IllegalStateException(this.getQueryString());
        }
    }

        private final AsyncState transitionAsyncState(boolean param1) {
        try {
            this.asyncStarter = RequestState.HANDLING;
            if (this.stateMachine) {
                switch (this.asyncTimeout) {
                    case BLOCKING:
                    case ASYNC:
                    case COMPLETE:
                    case DISPATCH:
                    case COMPLETING:
                        this.asyncTimeout = HandlerType.BLOCKING;
                        this.stateMachine = false;
                        return AsyncState.SEND_ERROR;
                    default:
                        break;
                }
            }
            switch (this.asyncTimeout) {
                case BLOCKING:
                    if (param1) {
                        throw new IllegalStateException(this.getQueryString());
                    }
                    this.asyncTimeout = HandlerType.COMPLETING;
                    return AsyncState.COMPLETE;
                case ASYNC:
                    switch (this.servletContext) {
                        case POSSIBLE:
                            this.servletContext = DispatchType.PRODUCING;
                            return AsyncState.READ_PRODUCE;
                        case READY:
                            this.servletContext = DispatchType.IDLE;
                            return AsyncState.READ_CALLBACK;
                        case REGISTER:
                        case PRODUCING:
                            this.servletContext = DispatchType.REGISTERED;
                            return AsyncState.READ_REGISTER;
                        case IDLE:
                        case REGISTERED:
                            if (this.pendingListener) {
                                this.pendingListener = false;
                                return AsyncState.WRITE_CALLBACK;
                            }
                            ScheduledTaskExecutor v2 = this.asyncContext.getSession();
                            if (v2 != null && this.failure > 0L && !this.httpChannel.isDispatchPending()) {
                                this.httpChannel.setRegistration(v2.schedule(this.httpChannel, this.failure, TimeUnit.MILLISECONDS));
                            }
                            this.asyncStarter = RequestState.WAITING;
                            return AsyncState.WAIT;
                        default:
                            throw new IllegalStateException(this.getQueryString());
                    }
                case COMPLETE:
                    this.asyncTimeout = HandlerType.COMPLETING;
                    return AsyncState.COMPLETE;
                case DISPATCH:
                    this.asyncTimeout = HandlerType.BLOCKING;
                    return AsyncState.ASYNC_DISPATCH;
                case COMPLETING:
                    this.asyncStarter = RequestState.WAITING;
                    return AsyncState.WAIT;
                case EXPIRE:
                    this.asyncTimeout = HandlerType.EXPIRING;
                    return AsyncState.ASYNC_TIMEOUT;
                case EXPIRING:
                    if (param1) {
                        throw new IllegalStateException(this.getQueryString());
                    }
                    this.sendError(500, "AsyncContext timeout");
                    this.asyncTimeout = HandlerType.BLOCKING;
                    this.stateMachine = false;
                    return AsyncState.SEND_ERROR;
                case COMPLETED:
                    this.asyncStarter = RequestState.IDLE;
                    return AsyncState.TERMINATED;
                default:
                    throw new IllegalStateException(this.getQueryString());
            }
        }
        catch (RuntimeException v5) {
            return null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void setAsyncContext(final AsyncDispatchEvent param1) {
        List<AsyncListener> v3;
        JettyRequestState v2 = this;
        synchronized (v2) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("startAsync {}", this.getRequestURI());
            }
            if (this.asyncStarter != RequestState.HANDLING) throw new IllegalStateException(this.getQueryString());
            if (this.asyncTimeout != HandlerType.BLOCKING) {
                throw new IllegalStateException(this.getQueryString());
            }
            this.asyncTimeout = HandlerType.ASYNC;
            this.httpChannel = param1;
            v3 = this.asyncSupported;
            this.asyncSupported = null;
            // MONITOREXIT @DISABLED, blocks:[0, 1] lbl13 : MonitorExitStatement: MONITOREXIT : v2
            if (v3 == null) return;
        }
        Runnable v8 = new Runnable(){

            /*
             * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
             * Enabled aggressive block sorting
             * Enabled unnecessary exception pruning
             * Enabled aggressive exception aggregation
             */
            public void run() {
                Iterator v1 = v3.iterator();
                while (v1.hasNext()) {
                    AsyncListener v2 = (AsyncListener)v1.next();
                    try {
                        v2.onStartAsync(param1);
                    }
                    catch (IOException v7) {
                        dispatchType.debugThrowable(v7);
                    }
                }
                return;
            }

            public String toString() {
                return "startAsync";
            }
        };
        this.runInContext(param1, v8);
    }

    public void initAsyncSupport(ServletContext param1, String param2) {
        AsyncDispatchEvent v4;
        boolean v3 = false;
        synchronized (this) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("dispatch {} -> {}", this.getRequestURI(), param2);
            }
            switch (this.asyncTimeout) {
                default: {
                    throw new IllegalStateException(this.getQueryString());
                }
                case EXPIRING: {
                    if (Thread.currentThread() == this.LOG) break;
                    throw new IllegalStateException(this.getQueryString());
                }
                case ASYNC:
            }
            if (param1 != null) {
                this.httpChannel.setServletContext(param1);
            }
            if (param2 != null) {
                this.httpChannel.setDispatchPath(param2);
            }
            if (this.asyncTimeout == HandlerType.ASYNC && this.asyncStarter == RequestState.WAITING) {
                this.asyncStarter = RequestState.WOKEN;
                v3 = true;
            }
            this.asyncTimeout = HandlerType.DISPATCH;
            v4 = this.httpChannel;
        }
        this.setContext(v4);
        if (!v3) return;
        this.doStart();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void startAsync() {
        boolean v1 = false;
        synchronized (this) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("Timeout {}", this.getRequestURI());
            }
            if (this.asyncTimeout != HandlerType.ASYNC) {
                return;
            }
            this.asyncTimeout = HandlerType.EXPIRE;
            if (this.asyncStarter == RequestState.WAITING) {
                this.asyncStarter = RequestState.WOKEN;
                v1 = true;
            }
        }
        if (!v1) return;
        if (dispatchType.isDebugEnabled()) {
            dispatchType.debug("Dispatch after async timeout {}", this);
        }
        this.doStart();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void completeAsync() {
        JettyRequestState v1 = this;
        synchronized (v1) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("onTimeout {}", this.getRequestURI());
            }
            if (this.asyncTimeout != HandlerType.EXPIRING) throw new IllegalStateException(this.getRequestURI());
            if (this.asyncStarter == RequestState.HANDLING) {
                final AsyncDispatchEvent v2 = this.httpChannel;
                final List<AsyncListener> v3 = this.asyncSupported;
                this.LOG = Thread.currentThread();
                // MONITOREXIT @DISABLED, blocks:[3, 4, 12] lbl11 : MonitorExitStatement: MONITOREXIT : v1
                try {
                    if (v3 != null) {
                        Runnable v8x = new Runnable(){

                            public void run() {
                                Iterator v1 = v3.iterator();
                                while (v1.hasNext()) {
                                    AsyncListener v22 = (AsyncListener)v1.next();
                                    try {
                                        v22.onTimeout(v2);
                                        continue;
                                    }
                                    catch (Throwable v32) {
                                        dispatchType.debug2("{} while invoking onTimeout listener {}", v32, v22, v32);
                                    }
                                }
                                return;
                            }

                            public String toString() {
                                return "onTimeout";
                            }
                        };
                        this.runInContext(v2, v8x);
                    }
                    v1 = this;
                }
                catch (Throwable v6) {
                    JettyRequestState v7 = this;
                    synchronized (v7) {
                        this.LOG = null;
                    }
                    throw v6;
                }
                synchronized (v1) {
                    this.LOG = null;
                    return;
                }
            }
            throw new IllegalStateException(this.getRequestURI());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public void dispatchAsync() {
      boolean v1 = false;
      synchronized (this){} // $VF: monitorenter

      Throwable var10000;
      label257: {
         AsyncDispatchEvent v2;
         label252: {
            try {
               if (dispatchType.isDebugEnabled()) {
                  dispatchType.debug("complete {}", this.getRequestURI());
               }

               v2 = this.httpChannel;
               switch (this.asyncTimeout) {
                  case ASYNC:
                     this.asyncTimeout = this.stateMachine ? JettyRequestState.HandlerType.BLOCKING : JettyRequestState.HandlerType.COMPLETE;
                     break label252;
                  case COMPLETE:
                     // $VF: monitorexit
                     return;
                  case EXPIRING:
                     if (Thread.currentThread() != this.LOG) {
                        throw new IllegalStateException(this.getQueryString());
                     }

                     this.asyncTimeout = this.stateMachine ? JettyRequestState.HandlerType.BLOCKING : JettyRequestState.HandlerType.COMPLETE;
                     break label252;
               }
            } catch (Throwable var23) {
               var10000 = var23;
               break label257;
            }

            try {
               throw new IllegalStateException(this.getQueryString());
            } catch (Throwable var22) {
               var10000 = var22;
               break label257;
            }
         }

         try {
            if (this.asyncStarter == JettyRequestState.RequestState.WAITING) {
               v1 = true;
               this.asyncStarter = JettyRequestState.RequestState.WOKEN;
            }

            // $VF: monitorexit
         } catch (Throwable var21) {
            var10000 = var21;
            break label257;
         }

         this.setContext(v2);
         if (v1) {
            this.runInContext(v2, this.asyncContext);
         }

         return;
      }

      while (true) {
         try {
            var v3 = var10000;
            // $VF: monitorexit
            throw v3;
         } catch (Throwable var20) {
            var10000 = var20;
            continue;
         }
      }
   }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public void onAsyncError(Throwable param1) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.NullPointerException: Cannot read field "id" because the return value of "org.jetbrains.java.decompiler.modules.decompiler.flow.FlattenStatementsHelper.getDirectNode(org.jetbrains.java.decompiler.modules.decompiler.stats.Statement)" is null
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:179)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processStatement(ExprProcessor.java:112)
      //   at org.jetbrains.java.decompiler.modules.decompiler.FinallyProcessor.getFinallyInformation(FinallyProcessor.java:135)
      //   at org.jetbrains.java.decompiler.modules.decompiler.FinallyProcessor.iterateGraph(FinallyProcessor.java:84)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:178)
      //
      // Bytecode:
      // 000: aload 0
      // 001: dup
      // 002: astore 2
      // 003: goto 07c
      // 006: aload 0
      // 007: goto 00a
      // 00a: getfield com/preemptive/dasho/support/http/server/JettyRequestState.asyncTimeout Lcom/preemptive/dasho/support/http/server/JettyRequestState$HandlerType;
      // 00d: getstatic com/preemptive/dasho/support/http/server/JettyRequestState$HandlerType.ASYNC Lcom/preemptive/dasho/support/http/server/JettyRequestState$HandlerType;
      // 010: if_acmpne 052
      // 013: goto 062
      // 016: getstatic com/preemptive/dasho/support/http/server/JettyRequestState.dispatchType Lcom/preemptive/dasho/support/logging/Logger;
      // 019: goto 01c
      // 01c: new java/lang/StringBuilder
      // 01f: dup
      // 020: invokespecial java/lang/StringBuilder.<init> ()V
      // 023: goto 06c
      // 026: new java/lang/IllegalStateException
      // 029: goto 02c
      // 02c: dup
      // 02d: aload 1
      // 02e: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/Throwable;)V
      // 031: invokeinterface com/preemptive/dasho/support/logging/Logger.warnWithError (Ljava/lang/String;Ljava/lang/Throwable;)V 3
      // 036: goto 03e
      // 039: aload 0
      // 03a: aload 1
      // 03b: invokespecial com/preemptive/dasho/support/http/server/JettyRequestState.onAsyncTimeout (Ljava/lang/Throwable;)V
      // 03e: aload 0
      // 03f: monitorexit
      // 040: goto 16c
      // 043: getfield com/preemptive/dasho/support/http/server/JettyRequestState.asyncTimeout Lcom/preemptive/dasho/support/http/server/JettyRequestState$HandlerType;
      // 046: goto 049
      // 049: invokevirtual java/lang/StringBuilder.append (Ljava/lang/Object;)Ljava/lang/StringBuilder;
      // 04c: invokevirtual java/lang/StringBuilder.toString ()Ljava/lang/String;
      // 04f: goto 026
      // 052: aload 0
      // 053: goto 056
      // 056: getfield com/preemptive/dasho/support/http/server/JettyRequestState.asyncTimeout Lcom/preemptive/dasho/support/http/server/JettyRequestState$HandlerType;
      // 059: getstatic com/preemptive/dasho/support/http/server/JettyRequestState$HandlerType.COMPLETE Lcom/preemptive/dasho/support/http/server/JettyRequestState$HandlerType;
      // 05c: if_acmpeq 03e
      // 05f: goto 016
      // 062: aload 0
      // 063: getfield com/preemptive/dasho/support/http/server/JettyRequestState.stateMachine Z
      // 066: ifne 052
      // 069: goto 039
      // 06c: goto 06f
      // 06f: ldc_w "unhandled in state "
      // 072: goto 075
      // 075: invokevirtual java/lang/StringBuilder.append (Ljava/lang/String;)Ljava/lang/StringBuilder;
      // 078: aload 0
      // 079: goto 043
      // 07c: monitorenter
      // 07d: goto 0ea
      // 080: goto 0d8
      // 083: astore 5
      // 085: goto 088
      // 088: aload 2
      // 089: monitorexit
      // 08a: goto 199
      // 08d: return
      // 08e: getstatic com/preemptive/dasho/support/http/server/JettyRequestState$3.listener [I
      // 091: goto 094
      // 094: aload 0
      // 095: getfield com/preemptive/dasho/support/http/server/JettyRequestState.asyncTimeout Lcom/preemptive/dasho/support/http/server/JettyRequestState$HandlerType;
      // 098: invokevirtual com/preemptive/dasho/support/http/server/JettyRequestState$HandlerType.ordinal ()I
      // 09b: iaload
      // 09c: tableswitch 306 1 4 32 211 211 211
      // 0bc: aload 0
      // 0bd: goto 0c0
      // 0c0: aload 1
      // 0c1: invokespecial com/preemptive/dasho/support/http/server/JettyRequestState.onAsyncTimeout (Ljava/lang/Throwable;)V
      // 0c4: aload 2
      // 0c5: monitorexit
      // 0c6: goto 16b
      // 0c9: astore 6
      // 0cb: goto 0ce
      // 0ce: aload 0
      // 0cf: monitorexit
      // 0d0: goto 19d
      // 0d3: aload 2
      // 0d4: monitorexit
      // 0d5: goto 080
      // 0d8: aload 0
      // 0d9: aload 3
      // 0da: aload 4
      // 0dc: aload 3
      // 0dd: invokedynamic run (Ljava/util/List;Lcom/preemptive/dasho/support/http/server/AsyncDispatchEvent;)Ljava/lang/Runnable; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ ()V, com/preemptive/dasho/support/http/server/JettyRequestState.unregisterListeners (Ljava/util/List;Lcom/preemptive/dasho/support/http/server/AsyncDispatchEvent;)V, ()V ]
      // 0e2: invokevirtual com/preemptive/dasho/support/http/server/JettyRequestState.runInContext (Lcom/preemptive/dasho/support/http/server/AsyncDispatchEvent;Ljava/lang/Runnable;)V
      // 0e5: aload 0
      // 0e6: monitorenter
      // 0e7: goto 006
      // 0ea: getstatic com/preemptive/dasho/support/http/server/JettyRequestState.dispatchType Lcom/preemptive/dasho/support/logging/Logger;
      // 0ed: invokeinterface com/preemptive/dasho/support/logging/Logger.isDebugEnabled ()Z 1
      // 0f2: ifeq 122
      // 0f5: goto 105
      // 0f8: ldc_w "thrownException "
      // 0fb: goto 0fe
      // 0fe: invokevirtual java/lang/StringBuilder.append (Ljava/lang/String;)Ljava/lang/StringBuilder;
      // 101: aload 0
      // 102: goto 132
      // 105: getstatic com/preemptive/dasho/support/http/server/JettyRequestState.dispatchType Lcom/preemptive/dasho/support/logging/Logger;
      // 108: goto 10b
      // 10b: new java/lang/StringBuilder
      // 10e: dup
      // 10f: invokespecial java/lang/StringBuilder.<init> ()V
      // 112: goto 11f
      // 115: aload 0
      // 116: getfield com/preemptive/dasho/support/http/server/JettyRequestState.stateMachine Z
      // 119: ifeq 08e
      // 11c: goto 147
      // 11f: goto 0f8
      // 122: aload 0
      // 123: goto 126
      // 126: getfield com/preemptive/dasho/support/http/server/JettyRequestState.asyncStarter Lcom/preemptive/dasho/support/http/server/JettyRequestState$RequestState;
      // 129: getstatic com/preemptive/dasho/support/http/server/JettyRequestState$RequestState.HANDLING Lcom/preemptive/dasho/support/http/server/JettyRequestState$RequestState;
      // 12c: if_acmpeq 115
      // 12f: goto 15b
      // 132: invokespecial com/preemptive/dasho/support/http/server/JettyRequestState.getQueryString ()Ljava/lang/String;
      // 135: goto 138
      // 138: invokevirtual java/lang/StringBuilder.append (Ljava/lang/String;)Ljava/lang/StringBuilder;
      // 13b: invokevirtual java/lang/StringBuilder.toString ()Ljava/lang/String;
      // 13e: aload 1
      // 13f: invokeinterface com/preemptive/dasho/support/logging/Logger.debugThrowableMessage (Ljava/lang/String;Ljava/lang/Throwable;)V 3
      // 144: goto 122
      // 147: getstatic com/preemptive/dasho/support/http/server/JettyRequestState.dispatchType Lcom/preemptive/dasho/support/logging/Logger;
      // 14a: goto 14d
      // 14d: ldc_w "unhandled due to prior sendError"
      // 150: aload 1
      // 151: invokeinterface com/preemptive/dasho/support/logging/Logger.warnWithError (Ljava/lang/String;Ljava/lang/Throwable;)V 3
      // 156: aload 2
      // 157: monitorexit
      // 158: goto 16a
      // 15b: new java/lang/IllegalStateException
      // 15e: goto 161
      // 161: dup
      // 162: aload 0
      // 163: invokespecial com/preemptive/dasho/support/http/server/JettyRequestState.getQueryString ()Ljava/lang/String;
      // 166: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
      // 169: athrow
      // 16a: return
      // 16b: return
      // 16c: goto 198
      // 16f: aload 0
      // 170: getfield com/preemptive/dasho/support/http/server/JettyRequestState.asyncSupported Ljava/util/List;
      // 173: ifnull 179
      // 176: goto 186
      // 179: aload 0
      // 17a: goto 17d
      // 17d: aload 1
      // 17e: invokespecial com/preemptive/dasho/support/http/server/JettyRequestState.onAsyncTimeout (Ljava/lang/Throwable;)V
      // 181: aload 2
      // 182: monitorexit
      // 183: goto 08d
      // 186: aload 0
      // 187: goto 18a
      // 18a: getfield com/preemptive/dasho/support/http/server/JettyRequestState.asyncSupported Ljava/util/List;
      // 18d: invokeinterface java/util/List.isEmpty ()Z 1
      // 192: ifeq 1a0
      // 195: goto 179
      // 198: return
      // 199: aload 5
      // 19b: athrow
      // 19c: return
      // 19d: aload 6
      // 19f: athrow
      // 1a0: aload 0
      // 1a1: getfield com/preemptive/dasho/support/http/server/JettyRequestState.httpChannel Lcom/preemptive/dasho/support/http/server/AsyncDispatchEvent;
      // 1a4: goto 1de
      // 1a7: goto 1aa
      // 1aa: goto 1e4
      // 1ad: new java/lang/IllegalStateException
      // 1b0: goto 1b3
      // 1b3: dup
      // 1b4: aload 1
      // 1b5: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/Throwable;)V
      // 1b8: invokeinterface com/preemptive/dasho/support/logging/Logger.warnWithError (Ljava/lang/String;Ljava/lang/Throwable;)V 3
      // 1bd: aload 2
      // 1be: monitorexit
      // 1bf: goto 19c
      // 1c2: aload 0
      // 1c3: goto 1c6
      // 1c6: getfield com/preemptive/dasho/support/http/server/JettyRequestState.asyncSupported Ljava/util/List;
      // 1c9: astore 4
      // 1cb: goto 0d3
      // 1ce: getstatic com/preemptive/dasho/support/http/server/JettyRequestState.dispatchType Lcom/preemptive/dasho/support/logging/Logger;
      // 1d1: goto 1d4
      // 1d4: new java/lang/StringBuilder
      // 1d7: dup
      // 1d8: invokespecial java/lang/StringBuilder.<init> ()V
      // 1db: goto 1a7
      // 1de: goto 1e1
      // 1e1: goto 1f1
      // 1e4: ldc_w "unhandled in state "
      // 1e7: goto 1ea
      // 1ea: invokevirtual java/lang/StringBuilder.append (Ljava/lang/String;)Ljava/lang/StringBuilder;
      // 1ed: aload 0
      // 1ee: goto 1fd
      // 1f1: astore 3
      // 1f2: goto 1f5
      // 1f5: aload 3
      // 1f6: aload 1
      // 1f7: invokevirtual com/preemptive/dasho/support/http/server/AsyncDispatchEvent.addThrowable (Ljava/lang/Throwable;)V
      // 1fa: goto 1c2
      // 1fd: getfield com/preemptive/dasho/support/http/server/JettyRequestState.asyncTimeout Lcom/preemptive/dasho/support/http/server/JettyRequestState$HandlerType;
      // 200: goto 203
      // 203: invokevirtual java/lang/StringBuilder.append (Ljava/lang/Object;)Ljava/lang/StringBuilder;
      // 206: invokevirtual java/lang/StringBuilder.toString ()Ljava/lang/String;
      // 209: goto 1ad
   }

    private final void onAsyncTimeout(Throwable param1) {
        String v5;
        int v4;
        Request v2 = this.asyncContext.getConnection();
        Throwable v3 = this.asyncContext.findCause(param1, HttpException.class, UnavailableException.class);
        if (v3 == null) {
            v4 = 500;
            v5 = param1.toString();
        } else if (v3 instanceof HttpException) {
            HttpException v6 = (HttpException)v3;
            v4 = v6.getStatusCode();
            v5 = v6.getReasonPhrase();
        } else {
            if (v3 instanceof UnavailableException) {
                v5 = v3.toString();
                v4 = ((UnavailableException)v3).isPermanent() ? 404 : 503;
            }
            v4 = 500;
            v5 = null;
        }
        this.sendError(v4, v5);
        v2.setAttribute("javax.servlet.error.exception", param1);
        v2.setAttribute("javax.servlet.error.exception_type", param1.getClass());
        this.asyncTimeout = HandlerType.BLOCKING;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Recovered potentially malformed switches.  Disable with '--allowmalformedswitch false'
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void sendError(int param1, String param2) {
        Request v3 = this.asyncContext.getConnection();
        HttpResponse2 v4 = this.asyncContext.getParser();
        if (param2 == null) {
            param2 = HttpStatus.getMessage(param1);
        }
        JettyRequestState v5 = this;
        synchronized (v5) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("sendError {}", this.getRequestURI());
            }
            if (this.asyncListeners != ListenerType.OPEN) {
                throw new IllegalStateException(this.asyncListeners.toString());
            }
            switch (this.asyncStarter) {
                case WOKEN:
                case HANDLING:
                case WAITING: {
                    v4.setStatus(param1);
                    v4.completeOutput();
                    v3.setAttribute("org.eclipse.jetty.server.error_context", v3.getLocalAddress());
                    v3.setAttribute("javax.servlet.error.request_uri", v3.getRequestURI());
                    v3.setAttribute("javax.servlet.error.servlet_name", v3.getServletPath2());
                    v3.setAttribute("javax.servlet.error.status_code", param1);
                    v3.setAttribute("javax.servlet.error.message", param2);
                    this.stateMachine = true;
                    if (this.httpChannel == null) return;
                    Throwable v6 = (Throwable)v3.getAttribute("javax.servlet.error.exception");
                    if (v6 == null) return;
                    this.httpChannel.addThrowable(v6);
                    return;
                }
            }
            throw new IllegalStateException(this.getQueryString());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void closeResponse() {
        synchronized (this) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("completing {}", this.getRequestURI());
            }
            switch (this.asyncTimeout) {
                default: {
                    this.asyncTimeout = HandlerType.COMPLETING;
                    return;
                }
                case COMPLETED:
            }
            throw new IllegalStateException(this.getQueryString());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void handleException(Throwable param1) {
        AsyncDispatchEvent v4;
        List<AsyncListener> v3;
        boolean v2 = false;
        synchronized (this) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("completed {}", this.getRequestURI());
            }
            if (this.asyncTimeout != HandlerType.COMPLETING) {
                throw new IllegalStateException(this.getQueryString());
            }
            if (this.httpChannel == null) {
                this.asyncTimeout = HandlerType.COMPLETED;
                v3 = null;
                v4 = null;
                if (this.asyncStarter == RequestState.WAITING) {
                    this.asyncStarter = RequestState.WOKEN;
                    v2 = true;
                }
            } else {
                v3 = this.asyncSupported;
                v4 = this.httpChannel;
            }
        }
        this.asyncContext.getParser().getHttpOutput().onError(param1);
        if (v4 != null) {
            this.setContext(v4);
            if (v3 != null) {
                this.runInContext(v4, () -> {
                    Iterator v5 = v3.iterator();
                    while (v5.hasNext()) {
                        AsyncListener v6 = (AsyncListener)v5.next();
                        try {
                            v6.onError(v4);
                            continue;
                        }
                        catch (Throwable v7) {
                            dispatchType.debug2(v7 + " while invoking onError listener " + v6, new Object[0]);
                            dispatchType.debugThrowable(v7);
                        }
                    }
                });
            }
            v4.cancel();
            synchronized (this) {
                this.asyncTimeout = HandlerType.COMPLETED;
                if (this.asyncStarter == RequestState.WAITING) {
                    this.asyncStarter = RequestState.WOKEN;
                    v2 = true;
                }
            }
        }
        if (!v2) return;
        this.asyncContext.handle();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Recovered potentially malformed switches.  Disable with '--allowmalformedswitch false'
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void onAsyncComplete() {
        this.doStop();
        synchronized (this) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("recycle {}", this.getRequestURI());
            }
            switch (this.asyncStarter) {
                default: {
                    this.asyncSupported = null;
                    this.asyncStarter = RequestState.IDLE;
                    this.asyncTimeout = HandlerType.BLOCKING;
                    this.asyncListeners = ListenerType.OPEN;
                    this.method = true;
                    this.servletContext = DispatchType.IDLE;
                    this.pendingListener = false;
                    this.failure = 30000L;
                    this.httpChannel = null;
                    return;
                }
                case HANDLING: {
                    throw new IllegalStateException(this.getQueryString());
                }
                case UPGRADED:
            }
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void finishAsync() {
        this.doStop();
        synchronized (this) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("upgrade {}", this.getRequestURI());
            }
            switch (this.asyncStarter) {
                default: {
                    throw new IllegalStateException(this.getQueryString());
                }
                case IDLE:
            }
            this.asyncSupported = null;
            this.asyncStarter = RequestState.UPGRADED;
            this.asyncTimeout = HandlerType.BLOCKING;
            this.method = true;
            this.servletContext = DispatchType.IDLE;
            this.pendingListener = false;
            this.failure = 30000L;
            this.httpChannel = null;
            return;
        }
    }

    public void doStart() {
        HttpChannel httpChannel = this.asyncContext;
        httpChannel.execute(httpChannel);
    }

    public void doStop() {
        AsyncDispatchEvent v2;
        JettyRequestState v1 = this;
        synchronized (v1) {
            v2 = this.httpChannel;
        }
        this.setContext(v2);
    }

    public void setContext(AsyncDispatchEvent param1) {
        if (param1 != null) {
            param1.complete();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean isInDispatch() {
        JettyRequestState v1 = this;
        synchronized (v1) {
            if (this.asyncStarter != RequestState.IDLE) return false;
            return true;
        }
    }

    public final boolean isSuspended() {
        JettyRequestState v1 = this;
        synchronized (v1) {
            if (this.asyncTimeout != HandlerType.COMPLETED) return false;
            return true;
        }
    }

    public boolean isInitial() {
        synchronized (this) {
            if (this.asyncStarter != RequestState.HANDLING) {
                if (this.asyncTimeout == HandlerType.ASYNC) return true;
                if (this.asyncTimeout == HandlerType.EXPIRING) return true;
                return false;
            }
            if (this.asyncTimeout != HandlerType.BLOCKING) return true;
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean isReady() {
        JettyRequestState v1 = this;
        synchronized (v1) {
            if (!this.method) return true;
            if (this.asyncTimeout == HandlerType.BLOCKING) return false;
            return true;
        }
    }

    public HttpChannel getHttpChannel() {
        return this.asyncContext;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public ContextHandler getAsyncContext() {
        synchronized (this) {
            AsyncDispatchEvent v1 = this.httpChannel;
            return this.createAsyncContext(v1);
        }
    }

    public final ContextHandler createAsyncContext(AsyncDispatchEvent param1) {
        ContextHandler.Context v2;
        if (param1 != null && (v2 = (ContextHandler.Context)param1.getServletContext()) != null) {
            return v2.getContextHandler();
        }
        return null;
    }

    public final void runInContext(AsyncDispatchEvent param1, Runnable param2) {
        ContextHandler v3 = this.createAsyncContext(param1);
        if (v3 == null) {
            param2.run();
        } else {
            v3.runInContext(this.asyncContext.getConnection(), param2);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void wakeup() {
        boolean v1 = false;
        synchronized (this) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("onReadUnready {}", this.getRequestURI());
            }
            switch (this.servletContext) {
                default: {
                    break;
                }
                case READY:
                case IDLE: {
                    if (this.asyncStarter == RequestState.WAITING) {
                        v1 = true;
                        this.servletContext = DispatchType.REGISTERED;
                        break;
                    }
                    this.servletContext = DispatchType.REGISTER;
                }
            }
        }
        if (!v1) return;
        this.asyncContext.onIdleTimeout();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
  public boolean isDispatchable() {
      boolean v1 = false;
      synchronized (this) {
         if (dispatchType.isDebugEnabled()) {
            dispatchType.debug("onContentAdded {}", new Object[]{this.getRequestURI()});
         }
         switch (this.servletContext) {
            default: {
               break;
            }
            case POSSIBLE: {
               throw new IllegalStateException(this.getRequestURI());
            }
            case REGISTER:
            case REGISTERED: {
               this.servletContext = DispatchType.READY;
               if (this.asyncStarter != RequestState.WAITING) break;
               v1 = true;
               this.asyncStarter = RequestState.WOKEN;
               break;
            }
            case PRODUCING: {
               this.servletContext = DispatchType.READY;
               break;
            }
         }
      }
      return v1;
   }
    public boolean isDone() {
        boolean v1 = false;
        synchronized (this) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("onReadReady {}", this.getRequestURI());
            }
            switch (this.servletContext) {
                case IDLE: {
                    this.servletContext = DispatchType.READY;
                    if (this.asyncStarter != RequestState.WAITING) return v1;
                    v1 = true;
                    this.asyncStarter = RequestState.WOKEN;
                    return v1;
                }
            }
            throw new IllegalStateException(this.getRequestURI());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean isIdle() {
        boolean v1 = false;
        synchronized (this) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("onReadPossible {}", this.getRequestURI());
            }
            switch (this.servletContext) {
                default: {
                    throw new IllegalStateException(this.getRequestURI());
                }
                case REGISTERED:
            }
            this.servletContext = DispatchType.POSSIBLE;
            if (this.asyncStarter != RequestState.WAITING) return v1;
            v1 = true;
            this.asyncStarter = RequestState.WOKEN;
            return v1;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean isWaiting() {
        boolean v1 = false;
        synchronized (this) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("onEof {}", this.getRequestURI());
            }
            this.servletContext = DispatchType.READY;
            if (this.asyncStarter != RequestState.WAITING) return v1;
            v1 = true;
            this.asyncStarter = RequestState.WOKEN;
            return v1;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean isCompleted() {
        boolean v1 = false;
        synchronized (this) {
            if (dispatchType.isDebugEnabled()) {
                dispatchType.debug("onWritePossible {}", this.getRequestURI());
            }
            this.pendingListener = true;
            if (this.asyncStarter != RequestState.WAITING) return v1;
            this.asyncStarter = RequestState.WOKEN;
            return true;
        }
    }

    private static /* synthetic */ void unregisterListeners(List param0, AsyncDispatchEvent param1) {
        Iterator v2 = param0.iterator();
        while (v2.hasNext()) {
            AsyncListener v3 = (AsyncListener)v2.next();
            try {
                v3.onError(param1);
                continue;
            }
            catch (Throwable v4) {
                dispatchType.debug2(v4 + " while invoking onError listener " + v3, new Object[0]);
                dispatchType.debugThrowable(v4);
            }
        }
        return;
    }

    public static enum AsyncState {
        DISPATCH,
        ASYNC_DISPATCH,
        SEND_ERROR,
        ASYNC_ERROR,
        ASYNC_TIMEOUT,
        WRITE_CALLBACK,
        READ_REGISTER,
        READ_PRODUCE,
        READ_CALLBACK,
        COMPLETE,
        TERMINATED,
        WAIT;

    }

    private static enum ListenerType {
        OPEN,
        COMMITTED,
        COMPLETED,
        ABORTED;

    }

    private static enum DispatchType {
        IDLE,
        REGISTER,
        REGISTERED,
        POSSIBLE,
        PRODUCING,
        READY;

    }

    private static enum HandlerType {
        BLOCKING,
        ASYNC,
        DISPATCH,
        EXPIRE,
        EXPIRING,
        COMPLETE,
        COMPLETING,
        COMPLETED;

    }

    public static enum RequestState {
        IDLE,
        HANDLING,
        WAITING,
        WOKEN,
        UPGRADED;

    }
}
