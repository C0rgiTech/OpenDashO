package com.preemptive.dasho.app.analytics;

import com.preemptive.dasho.app.analytics.AnalyticsSenderTask;
import com.preemptive.dasho.app.analytics.ApplicationElement;
import com.preemptive.dasho.support.io.ArchiveEntryInfo;
import com.preemptive.dasho.app.analytics.CompanyInfoElement;
import com.preemptive.dasho.support.concurrent.ContextSnapshot;
import com.preemptive.dasho.support.collections.DownloadCacheAdapter;
import com.preemptive.dasho.app.analytics.MessagesXmlWriter;
import com.preemptive.dasho.app.analytics.MetricsCollector;
import com.preemptive.dasho.app.analytics.OfflineDeliveryThread;
import com.preemptive.dasho.project.rules.RemoteArtifactFetcher;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.Vector;

public class AnalyticsBufferingSender
extends AnalyticsSenderTask
implements DownloadCacheAdapter.HashCodeHolder {
    private boolean thread;
    public DownloadCacheAdapter output;
    public OfflineDeliveryThread verbose;
    public ArchiveEntryInfo quiet;

    public AnalyticsBufferingSender(CompanyInfoElement param1, ApplicationElement param2, MetricsCollector param3, RemoteArtifactFetcher param4, boolean param5) {
        super(param1, param2, param3, param4, true);
        this.transmitResult = param5;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void setIndeterminate(boolean param1) {
        Vector v2 = this.logBuffer;
        synchronized (v2) {
            if (param1 == this.workerThread) return;
            this.workerThread = param1;
            if (!this.packetBuffer) return;
            if (this.workerThread) {
                this.finish();
            } else {
                this.waitForFinish();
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
    public void setCancelable(boolean param1) {
        Vector v2 = this.logBuffer;
        synchronized (v2) {
            block4: {
                block3: {
                    if (param1 == this.listener) return;
                    this.listener = param1;
                    if (!this.packetBuffer) return;
                    if (!this.listener) break block3;
                    this.cancel();
                    break block4;
                }
                this.reset();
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
    public void updateProgress(ContextSnapshot param1) {
        this.messageQueue = param1;
        Vector v2 = this.logBuffer;
        synchronized (v2) {
            if (this.packetBuffer) return;
            try {
                Thread v3 = new Thread(new Runnable(){

                    /*
                     * WARNING - Removed try catching itself - possible behaviour change.
                     * Enabled force condition propagation
                     * Lifted jumps to return sites
                     */
                    public void run() {
                        AnalyticsBufferingSender v1 = AnalyticsBufferingSender.this;
                        synchronized (v1) {
                            if (AnalyticsBufferingSender.this.thread) return;
                            AnalyticsBufferingSender.this.start();
                            Thread.yield();
                            AnalyticsBufferingSender.this.stop();
                            return;
                        }
                    }
                });
                try {
                    v3.setPriority(1);
                }
                catch (SecurityException securityException) {}
                v3.setName(progressBar + "-ShutdownHook@" + v3.hashCode());
                Runtime.getRuntime().addShutdownHook(v3);
            }
            catch (Throwable v3) {
                this.responseCode.severe(v3.toString());
            }
            if (this.listener) {
                this.cancel();
            } else {
                this.reset();
            }
            this.packetBuffer = true;
            this.statusMessage.start();
            if (this.workerThread) {
                this.finish();
            } else {
                this.waitForFinish();
            }
            return;
        }
    }

    public synchronized void start() {
        this.thread = true;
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
        }
        if (!v1) return;
        this.waitForFinish();
        this.flushLog();
        this.cancel();
    }

    public void appendLogLines(Vector param1) {
        if (!this.listener) return;
        if (this.output == null) return;
        try {
            long v2 = System.currentTimeMillis();
            this.quiet.collectEntries(param1);
            this.quiet.setEntrySize(v2);
            if (this.output.storeEntry(this.cancelled.toString(), v2, this.quiet.openStream())) return;
            if (!this.output.deleteExpired(this.quiet.getTimestamp())) return;
            this.output.storeEntry(this.cancelled.toString(), v2, this.quiet.openStream());
            return;
        }
        catch (IOException v2) {
            this.responseCode.severe(v2.toString());
            return;
        }
    }

    public void flush() {
        this.statusMessage.setName(progressBar + "@" + this.statusMessage.hashCode());
        this.statusMessage.setPriority(Math.max(1, Thread.currentThread().getPriority() - 1));
        this.statusMessage.setDaemon(true);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void flushLog() {
        Thread v1 = this.statusMessage;
        synchronized (v1) {
            this.statusMessage.notify();
        }
        {
            try {
               this.statusMessage.join(3000L);
            } catch (InterruptedException v43) {
               Thread.currentThread().interrupt();
            }
            if (!this.statusMessage.isAlive()) return;
            this.statusMessage.interrupt();
            try {
               this.statusMessage.join(1000L);
            } catch (InterruptedException v43) {
               Thread.currentThread().interrupt();
            }
            return;
        }
    }

    public void finish() {
        if (this.verbose != null) {
            return;
        }
        this.verbose = new OfflineDeliveryThread(this.sessionId, this, this.attemptCount);
        this.verbose.start();
    }

    /*
     * Exception decompiling
     */
    public void waitForFinish() {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         *
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 2[TRYBLOCK] [3 : 120->150)] java.lang.Throwable
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op02WithProcessedDataAndRefs.insertExceptionBlocks(Op02WithProcessedDataAndRefs.java:2283)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:415)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        if (this.verbose == null) {
            return;
        }
        try {
            this.verbose.stopDelivery();
            this.verbose.join(3000L);
            if (this.verbose.isAlive()) {
                this.verbose.interrupt();
                this.verbose.join(1000L);
            }
        }
        catch (InterruptedException v1) {
            this.responseCode.fine(v1.toString());
            this.responseCode.warning(v1.toString());
        }
        finally {
            this.verbose = null;
        }
    }

    public void cancel() {
        if (this.output == null) {
            this.output = this.pendingPackets.createCacheStore(this.sessionId, this.attemptCount);
        }
        if (this.quiet == null) {
            this.quiet = new ArchiveEntryInfo();
            this.quiet.setEntryName(this.sessionId);
            this.quiet.setEntryHash(this.cancelled);
            this.quiet.setClassName(this.userId);
            this.quiet.setSuperName(this.errorList);
        }
    }

    public void reset() {
        this.output = null;
        this.quiet = null;
    }

    public boolean isFailed(Object param1) {
        if (param1 instanceof ArchiveEntryInfo) {
            ArchiveEntryInfo v2 = (ArchiveEntryInfo)param1;
            StringBuffer v3 = new StringBuffer(sender);
            new MessagesXmlWriter(v2.getEntryHash(), v2.getClassName(), v2.getSuperName(), v2.getSourceFile()).writeSectionHeader(v3);
            this.appendLogLines(new java.util.Vector(java.util.Collections.singletonList((Object)v3.toString())));
            return false;
        }
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public void logMessage(String param1) {
      java.io.OutputStreamWriter v2 = null;

      try {
         v2 = new OutputStreamWriter(new FileOutputStream(File.createTempFile("RIS-", ".xml")));
         v2.write(param1);
      } catch (IOException var10) {
      } finally {
         if (v2 != null) {
            try {
               v2.close();
            } catch (IOException var9) {
            }
         }
      }
   }
}
