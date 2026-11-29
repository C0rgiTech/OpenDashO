package com.preemptive.dasho;

import com.preemptive.dasho.AbstractReportElement;
import com.preemptive.dasho.AppStartEvent;
import com.preemptive.dasho.ApplicationElement;
import com.preemptive.dasho.CompanyInfoElement;
import com.preemptive.dasho.ContextSnapshot;
import com.preemptive.dasho.HttpResponseInfo;
import com.preemptive.dasho.LogAdapter;
import com.preemptive.dasho.MessagesXmlWriter;
import com.preemptive.dasho.MetricsCollector;
import com.preemptive.dasho.ProgressReporterAdapter;
import com.preemptive.dasho.RemoteArtifactFetcher;
import com.preemptive.dasho.RuntimeContext;
import com.preemptive.dasho.SupportKitLoader;
import com.preemptive.dasho.UniqueIdGenerator;
import java.io.IOException;
import java.util.Vector;

public class AnalyticsSenderTask
implements ProgressReporterAdapter,
Runnable {
    public static final String progressBar = "PA-Sender";
    public static final String sender = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n";
    public final RuntimeContext pendingPackets = SupportKitLoader.getSupportKit();
    public final LogAdapter responseCode = this.pendingPackets.getService();
    public final Vector logBuffer = new Vector();
    public final Thread statusMessage = new Thread(this);
    private final String hostName;
    private final String port;
    public final String userId;
    public final String sessionId;
    public final String errorList;
    public final MetricsCollector attemptCount;
    private final RemoteArtifactFetcher timeout;
    public final UniqueIdGenerator cancelled = new UniqueIdGenerator();
    private final boolean running;
    public boolean transmitResult = false;
    public boolean workerThread;
    public boolean listener;
    public ContextSnapshot messageQueue;
    public boolean packetBuffer;

    public AnalyticsSenderTask(CompanyInfoElement param1, ApplicationElement param2, MetricsCollector param3, RemoteArtifactFetcher param4, boolean param5) {
        if (param1 == null || param2 == null || param3 == null || param4 == null) {
            throw new IllegalArgumentException();
        }
        this.hostName = this.pendingPackets.getLanguageName() + "/" + this.pendingPackets.getApplicationName();
        this.port = param1.getId();
        this.userId = param1.toString();
        this.sessionId = param2.getId();
        this.errorList = param2.toString();
        this.attemptCount = param3;
        this.timeout = param4;
        this.running = param5;
        this.setIndeterminate(true);
        if (param5) {
            this.setCancelable(true);
        }
        this.flush();
    }

    public UniqueIdGenerator getProgressBar() {
        return this.cancelled;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public void setIndeterminate(boolean param1) {
        Vector v2 = this.logBuffer;
        synchronized (v2) {
            if (param1 == this.workerThread) return;
            this.workerThread = param1;
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void setCancelable(boolean param1) {
        if (!this.running) return;
        Vector v2 = this.logBuffer;
        synchronized (v2) {
            if (param1 == this.listener) return;
            this.listener = param1;
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void updateProgress(ContextSnapshot param1) {
        this.messageQueue = param1;
        Vector v2 = this.logBuffer;
        synchronized (v2) {
            if (this.packetBuffer) return;
            this.packetBuffer = true;
            this.statusMessage.start();
            return;
        }
    }

    public void start() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void stop() {
        boolean v1 = false;
        Vector v2 = this.logBuffer;
        synchronized (v2) {
            if (this.packetBuffer) {
                this.packetBuffer = false;
                v1 = true;
            }
            // MONITOREXIT @DISABLED, blocks:[0, 1] lbl8 : MonitorExitStatement: MONITOREXIT : v2
            if (!v1) return;
            this.flushLog();
            this.cancel();
            return;
        }
    }

    public void cancel() {
        Runnable v1 = new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            public void run() {
                Vector v1 = AnalyticsSenderTask.this.logBuffer;
                synchronized (v1) {
                    AnalyticsSenderTask analyticsSenderTask = AnalyticsSenderTask.this;
                    analyticsSenderTask.appendLog(analyticsSenderTask.logBuffer);
                    AnalyticsSenderTask.this.logBuffer.removeAllElements();
                }
            }
        };
        if (this.pendingPackets.isReportingEnabled()) {
            new Thread(v1).start();
            return;
        }
        v1.run();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void sendPacket(AbstractReportElement param1) {
        Vector v2 = this.logBuffer;
        synchronized (v2) {
            if (!this.packetBuffer) return;
            this.logBuffer.addElement(param1);
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
   public void run() {
      if (this.messageQueue != null) {
         synchronized (this.logBuffer) {
            this.logBuffer.insertElementAt(new AppStartEvent(this.messageQueue), 0);
            this.messageQueue = null;
         }
      }

      var var8 = Math.max(50, this.attemptCount.getMaxAttempts(0, 1L));

      while (true) {
         try {
            synchronized (this.statusMessage) {
               this.statusMessage.wait(var8);
            }
         } catch (InterruptedException var6) {
         }

         if (!this.packetBuffer) {
            return;
         }

         var var9 = System.currentTimeMillis();
         int v4 = this.getResponseCode();
         var8 = this.attemptCount.getMaxAttempts(v4, System.currentTimeMillis() - var9);
      }
   }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public int getResponseCode() {
        Vector v1 = new Vector();
        if (!this.packetBuffer) {
            return 0;
        }
        Vector v52 = this.logBuffer;
        synchronized (v52) {
            for (int v3 = 0; v3 < this.logBuffer.size(); ++v3) {
                v1.addElement(this.logBuffer.elementAt(v3));
            }
            this.logBuffer.removeAllElements();
        }
        int v53 = v1.size();
        if (v53 > 0) {
            this.appendLog(v1);
        }
        return v53;
    }

    public void appendLog(Vector param1) {
        int v2 = param1.size();
        int v3 = Math.max(0, this.attemptCount.getResetAttemptCount(v2));
        if (v3 > 0) {
            if (v3 >= v2) {
                return;
            }
            while (true) {
                int n = v3;
                v3 += -1;
                if (n <= 0) break;
                param1.removeElementAt(0);
            }
        }
        if (param1.size() <= 0) return;
        StringBuffer v4 = new StringBuffer("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        new MessagesXmlWriter(this.cancelled, this.userId, this.errorList, MessagesXmlWriter.nextMessage(param1)).writeSectionHeader(v4);
        if (this.transmitResult) {
            this.logMessage(v4.toString());
        }
        if (!this.workerThread || !this.attemptCount.isAllowed()) {
            this.appendLogLines(param1);
            return;
        }
        if (this.transmit(v4.toString(), !this.listener)) return;
        this.appendLogLines(param1);
    }

    public void logMessage(String param1) {
    }

    public boolean transmit(String param1, boolean param2) {
        return this.transmitWithRetry(param1, param2, this.sessionId, this.cancelled);
    }

    public boolean transmitWithRetry(String param1, boolean param2, String param3, UniqueIdGenerator param4) {
        boolean v5 = true;
        try {
            HttpResponseInfo v6 = this.timeout.fetchArtifact(param1, this.hostName, this.port, param3, param4.toString());
            if (v6.statusCode / 100 == 2) {
                this.attemptCount.recordResult(true);
                return v5;
            }
            if (param2) {
                this.responseCode.severe("Transmit failed - " + v6.statusCode);
            } else {
                this.responseCode.fine("Transmit failed - " + v6.statusCode);
            }
            this.attemptCount.recordResult(false);
            return false;
        }
        catch (IOException v6) {
            if (param2) {
                this.responseCode.severe(v6.toString());
            } else {
                this.responseCode.fine(v6.toString());
            }
            this.attemptCount.recordResult(false);
            return false;
        }
    }

    public void appendLogLines(Vector param1) {
    }

    public void flush() {
        this.statusMessage.setPriority(Math.max(1, Thread.currentThread().getPriority() - 1));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void flushLog() {
        Thread v32 = this.statusMessage;
        synchronized (v32) {
            this.statusMessage.notify();
        }
        try {
            if (!this.statusMessage.isAlive()) return;
            this.statusMessage.interrupt();
            return;
        }
        catch (SecurityException v33) {
            this.responseCode.fine(v33.toString());
            this.responseCode.warning(v33.toString());
        }
    }
}

