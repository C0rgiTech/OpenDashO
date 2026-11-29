package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.io.StreamRedirector;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.LineNumberReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;
import org.eclipse.jetty.util.component.Destroyable;
import org.eclipse.jetty.util.component.LifeCycle;

public class ShutdownMonitor {
    private final Set<LifeCycle> lifeCycles = new LinkedHashSet<LifeCycle>();
    private boolean debug = System.getProperty("DEBUG") != null;
    private final String host = System.getProperty("STOP.HOST", "127.0.0.1");
    private int port = Integer.getInteger("STOP.PORT", -1);
    private String key = System.getProperty("STOP.KEY", null);
    private boolean exitVm = Boolean.valueOf(System.getProperty("STOP.EXIT", "true"));
    private boolean started;

    public static ShutdownMonitor getInstance() {
        return SingletonHolder.instance;
    }

    public static void addLifeCyclesToInstance(LifeCycle ... param0) {
        ShutdownMonitor.getInstance().addLifeCycles(param0);
    }

    public static void addLifeCycleToInstance(LifeCycle param0) {
        ShutdownMonitor.getInstance().removeLifeCycle(param0);
    }

    private ShutdownMonitor() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final void addLifeCycles(LifeCycle ... param1) {
        ShutdownMonitor v2 = this;
        synchronized (v2) {
            this.lifeCycles.addAll(Arrays.asList(param1));
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final void removeLifeCycle(LifeCycle param1) {
        ShutdownMonitor v2 = this;
        synchronized (v2) {
            this.lifeCycles.remove(param1);
            return;
        }
    }

    private final void debug(String param1, Object ... param2) {
        if (this.debug) {
            System.err.printf("[ShutdownMonitor] " + param1 + "%n", param2);
        }
    }

    private final void debugThrowable(Throwable param1) {
        if (this.debug) {
            param1.printStackTrace(System.err);
        }
    }

    public String getKey() {
        synchronized (this) {
            return this.key;
        }
    }

    public int getPort() {
        ShutdownMonitor v1 = this;
        synchronized (v1) {
            return this.port;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean isExitVm() {
        ShutdownMonitor v1 = this;
        synchronized (v1) {
            return this.exitVm;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public void setKey(String param1) {
        ShutdownMonitor v2 = this;
        synchronized (v2) {
            if (this.started) throw new IllegalStateException("ShutdownMonitor already started");
            this.key = param1;
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void setPort(int param1) {
        ShutdownMonitor v2 = this;
        synchronized (v2) {
            if (this.started) {
                throw new IllegalStateException("ShutdownMonitor already started");
            }
            this.port = param1;
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    public void start() throws Exception {
        ShutdownMonitor v1 = this;
        // MONITORENTER : v1
        {
            if (this.started) {
                this.debug("Already started", new Object[0]);
                // MONITOREXIT : v1
                return;
            }
            ServerSocket v2 = this.openServerSocket();
            if (v2 != null) {
                this.started = true;
                Thread v3 = new Thread(new ShutdownListener(v2));
                v3.setDaemon(true);
                v3.setName("ShutdownMonitor");
                v3.start();
                return;
            }
            // MONITOREXIT : v1
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private final void stop() {
        synchronized (this) {
            this.started = false;
            this.notifyAll();
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean isStarted() {
        ShutdownMonitor v1 = this;
        synchronized (v1) {
            return this.started;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   private final ServerSocket openServerSocket() {
      int v1 = this.getPort();
      if (v1 < 0) {
         this.debug("Not enabled (port < 0): %d", v1);
         return null;
      } else {
         var v2 = this.getKey();

         Object v4;
         try {
            var v3 = new ServerSocket();

            try {
               v3.setReuseAddress(true);
               v3.bind(new InetSocketAddress(InetAddress.getByName(this.host), v1));
            } catch (Throwable var9) {
               StreamRedirector.closeQuietly(v3);
               throw var9;
            }

            if (v1 == 0) {
               v1 = v3.getLocalPort();
               System.out.printf("STOP.PORT=%d%n", v1);
               this.setPort(v1);
            }

            if (v2 == null) {
               v2 = Long.toString((long)(9.223372E18F * Math.random() + this.hashCode() + System.currentTimeMillis()), 36);
               System.out.printf("STOP.KEY=%s%n", v2);
               this.setKey(v2);
            }

            return v3;
         } catch (Throwable var10) {
            this.debugThrowable(var10);
            System.err.println("Error binding ShutdownMonitor to port " + v1 + ": " + var10.toString());
            v4 = null;
         } finally {
            this.debug("STOP.PORT=%d", v1);
            this.debug("STOP.KEY=%s", v2);
            this.debug("STOP.EXIT=%b", this.exitVm);
         }

         return (ServerSocket)v4;
      }
   }

    public String toString() {
        return String.format("%s[port=%d,alive=%b]", this.getClass().getName(), this.getPort(), this.isStarted());
    }

    public static /* synthetic */ void debugStatic(ShutdownMonitor param0, String param1, Object[] param2) {
        param0.debug(param1, param2);
    }

    public static /* synthetic */ void debugThrowableStatic(ShutdownMonitor param0, Throwable param1) {
        param0.debugThrowable(param1);
    }

    public static /* synthetic */ void setStarted(ShutdownMonitor param0) {
        param0.stop();
    }

    public static /* synthetic */ Set getLifeCycles(ShutdownMonitor param0) {
        return param0.lifeCycles;
    }

    private class ShutdownListener
    implements Runnable {
        private final ServerSocket serverSocket;

        private ShutdownListener(ServerSocket param2) {
            this.serverSocket = param2;
        }

        /*
         * Exception decompiling
         */
        @Override
      public void run() {
         ShutdownMonitor.this.debug("Started");

         try {
            var v1 = ShutdownMonitor.this.getKey();

            while (true) {
               try {
                  var v2 = this.serverSocket.accept();

                  label260: {
                     label275: {
                        label276: {
                           try {
                              var v3 = new LineNumberReader(new InputStreamReader(v2.getInputStream()));
                              var v4 = v3.readLine();
                              if (!v1.equals(v4)) {
                                 ShutdownMonitor.this.debug("Ignoring command with incorrect key: %s", v4);
                                 break label276;
                              }

                              var v5 = v3.readLine();
                              ShutdownMonitor.this.debug("command=%s", v5);
                              var v6 = v2.getOutputStream();
                              boolean v7 = ShutdownMonitor.this.isExitVm();
                              if ("stop".equalsIgnoreCase(v5)) {
                                 ShutdownMonitor.this.debug("Performing stop command");
                                 this.awaitStopped(ShutdownThread::isRegistered, v7);
                                 ShutdownMonitor.this.debug("Informing client that we are stopped");
                                 this.writeLine(v6, "Stopped\r\n");
                                 if (!v7) {
                                    break label275;
                                 }

                                 ShutdownMonitor.this.debug("Killing JVM");
                                 System.exit(0);
                              } else if ("forcestop".equalsIgnoreCase(v5)) {
                                 ShutdownMonitor.this.debug("Performing forced stop command");
                                 this.awaitStopped(param0 -> true, v7);
                                 ShutdownMonitor.this.debug("Informing client that we are stopped");
                                 this.writeLine(v6, "Stopped\r\n");
                                 if (!v7) {
                                    break label260;
                                 }

                                 ShutdownMonitor.this.debug("Killing JVM");
                                 System.exit(0);
                              } else if ("stopexit".equalsIgnoreCase(v5)) {
                                 ShutdownMonitor.this.debug("Performing stop and exit commands");
                                 this.awaitStopped(ShutdownThread::isRegistered, true);
                                 ShutdownMonitor.this.debug("Informing client that we are stopped");
                                 this.writeLine(v6, "Stopped\r\n");
                                 ShutdownMonitor.this.debug("Killing JVM");
                                 System.exit(0);
                              } else if ("exit".equalsIgnoreCase(v5)) {
                                 ShutdownMonitor.this.debug("Killing JVM");
                                 System.exit(0);
                              } else if ("status".equalsIgnoreCase(v5)) {
                                 this.writeLine(v6, "OK\r\n");
                              }
                           } catch (Throwable var15) {
                              if (v2 != null) {
                                 try {
                                    v2.close();
                                 } catch (Throwable var14) {
                                    var15.addSuppressed(var14);
                                 }
                              }

                              throw var15;
                           }

                           if (v2 != null) {
                              v2.close();
                           }
                           continue;
                        }

                        if (v2 != null) {
                           v2.close();
                        }
                        continue;
                     }

                     if (v2 != null) {
                        v2.close();
                     }
                     break;
                  }

                  if (v2 != null) {
                     v2.close();
                  }
                  break;
               } catch (Throwable var16) {
                  ShutdownMonitor.this.debugThrowable(var16);
               }
            }
         } catch (Throwable var17) {
            ShutdownMonitor.this.debugThrowable(var17);
         } finally {
            StreamRedirector.closeQuietly(this.serverSocket);
            ShutdownMonitor.this.stop();
            ShutdownMonitor.this.debug("Stopped");
         }
      }

        private final void writeLine(OutputStream param1, String param2) throws IOException {
            param1.write(param2.getBytes(StandardCharsets.UTF_8));
            param1.flush();
        }

        private final void awaitStopped(Predicate<LifeCycle> param1, boolean param2) {
            ArrayList v3 = new ArrayList();
            synchronized (this) {
                v3.addAll(ShutdownMonitor.getLifeCycles(ShutdownMonitor.this));
            }
            for (Object v7 : v3) {
                LifeCycle v5 = (LifeCycle)v7;
                try {
                    if (v5.isStarted() && param1.test(v5)) {
                        v5.stop();
                    }
                    if (!(v5 instanceof Destroyable) || !param2) continue;
                    ((Destroyable)v5).destroy();
                } catch (Throwable v6) {
                    ShutdownMonitor.debugThrowableStatic(ShutdownMonitor.this, v6);
                }
            }
        }

        private static /* synthetic */ boolean isStopped(LifeCycle param0) {
            return true;
        }

    }

    private static class SingletonHolder {
        public static ShutdownMonitor instance = new ShutdownMonitor();
    }
}
