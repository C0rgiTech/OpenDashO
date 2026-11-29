package com.preemptive.dasho.app.analytics;

import com.preemptive.dasho.bytecode.model.ClassFileStamp;
import com.preemptive.dasho.support.collections.DownloadCacheAdapter;
import com.preemptive.dasho.project.rules.ExecutionTimingEntry;
import com.preemptive.dasho.app.licensing.HardwareIdentity;
import com.preemptive.dasho.support.collections.LabeledValue;
import com.preemptive.dasho.app.licensing.LicenseRecord2;
import com.preemptive.dasho.support.logging.LogAdapter;
import com.preemptive.dasho.support.collections.NamedDimensions;
import com.preemptive.dasho.support.http.NetworkHostInfo;
import com.preemptive.dasho.support.logging.ProgressReporterAdapter;
import com.preemptive.dasho.project.rules.RemoteArtifactFetcher;
import com.preemptive.dasho.support.time.TimeZoneState;
import java.io.IOException;
import java.util.Calendar;

public interface RuntimeContext {
    public String getLanguageName();

    public String getApplicationName();

    public Calendar getStartTime();

    public void setLoggingEnabled(boolean var1);

    public void setDebugEnabled(boolean var1);

    public boolean isInitialized();

    public void setContextObject(Object var1);

    public LogAdapter getService();

    public ProgressReporterAdapter createReport(CompanyInfoElement var1, ApplicationElement var2, MetricsCollector var3, RemoteArtifactFetcher var4);

    public RemoteArtifactFetcher createMessage(boolean var1, String var2) throws IOException;

    public DownloadCacheAdapter createCacheStore(String var1, MetricsCollector var2);

    public NamedDimensions getProxySettings();

    public GraphicsDeviceInfo getHttpClient();

    public MemoryUsage getMetrics();

    public DiskVolumeInfo[] getPropertyGroups();

    public String getPlatformVersion();

    public ClassFileStamp getErrorHandler();

    public byte[] readResourceBytes(String var1);

    public NetworkHostInfo[] getSubscribers();

    public ExecutionTimingEntry[] getProcessors();

    public int getProcessorCount();

    public String getHostName();

    public MemoryInfo getThreadPool();

    public HardwareIdentity getCredentials();

    public LicenseRecord2 getRepository();

    public TimeZoneState getServerUrl();

    public byte[] getFingerprint();

    public void handleFailure(Throwable var1, FaultEventElement var2);

    public boolean reportError(Object var1, Throwable var2, LabeledValue var3);

    public String getErrorMessage();

    public boolean isReportingEnabled();
}
