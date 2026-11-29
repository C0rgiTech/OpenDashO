package com.preemptive.dasho;

import com.preemptive.dasho.ApplicationElement;
import com.preemptive.dasho.ClassFileStamp;
import com.preemptive.dasho.CompanyInfoElement;
import com.preemptive.dasho.DiskVolumeInfo;
import com.preemptive.dasho.DownloadCacheAdapter;
import com.preemptive.dasho.ExecutionTimingEntry;
import com.preemptive.dasho.FaultEventElement;
import com.preemptive.dasho.GraphicsDeviceInfo;
import com.preemptive.dasho.HardwareIdentity;
import com.preemptive.dasho.LabeledValue;
import com.preemptive.dasho.LicenseRecord2;
import com.preemptive.dasho.LogAdapter;
import com.preemptive.dasho.MemoryInfo;
import com.preemptive.dasho.MemoryUsage;
import com.preemptive.dasho.MetricsCollector;
import com.preemptive.dasho.NamedDimensions;
import com.preemptive.dasho.NetworkHostInfo;
import com.preemptive.dasho.ProgressReporterAdapter;
import com.preemptive.dasho.RemoteArtifactFetcher;
import com.preemptive.dasho.TimeZoneState;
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

