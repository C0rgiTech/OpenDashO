package com.preemptive.dasho;

import com.preemptive.dasho.AbstractReportElement;
import com.preemptive.dasho.AppStopReport;
import com.preemptive.dasho.ApplicationElement;
import com.preemptive.dasho.AttemptLimiter;
import com.preemptive.dasho.AttributionReportSection;
import com.preemptive.dasho.CompanyInfoElement;
import com.preemptive.dasho.ContextSnapshot;
import com.preemptive.dasho.FaultEventElement;
import com.preemptive.dasho.LogAdapter;
import com.preemptive.dasho.MetricsCollector;
import com.preemptive.dasho.PerformanceProbe;
import com.preemptive.dasho.ProgressReporterAdapter;
import com.preemptive.dasho.RemoteArtifactFetcher;
import com.preemptive.dasho.RuntimeContext;
import com.preemptive.dasho.SessionEventBlock;
import com.preemptive.dasho.SessionStartElement;
import com.preemptive.dasho.SessionStopReport;
import com.preemptive.dasho.SignatureInfo;
import com.preemptive.dasho.StackFrame;
import com.preemptive.dasho.SupportKitLoader;
import com.preemptive.dasho.SystemProfile;
import com.preemptive.dasho.TamperReport;
import com.preemptive.dasho.UniqueIdGenerator;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;

public final class AnalyticsEventSender {
    private static final RuntimeContext LOGGER = SupportKitLoader.getSupportKit();
    private static final LogAdapter PLATFORM_INFO = LOGGER.getService();
    public static final String OPT_IN_KEY;
    public static final String SEND_DISABLED_KEY;
    public static final String OFFLINE_SUPPORT_KEY;
    public static final String LOG_MESSAGES_KEY;
    public static final String SSL_KEY;
    public static final String ENDPOINT_KEY;
    public static final String FULL_DATA_KEY;
    public static final String OMIT_PII_KEY;
    private static final String SYSTEM_PROFILE_PREFIX;
    private static final String PERFORMANCE_PROBE_PREFIX;
    public static final String DEFAULT_ENDPOINT;
    public static final String COMMUNITY_ENDPOINT;
    private static String sessionId;
    private static String companyId;
    private static String applicationId;
    private static String channelId;
    private static String validatedCompanyId;
    private static String libraryVersion;
    private static String validatedApplicationId;
    private static Object sessionLock;
    public static boolean enabled;
    private static boolean optedIn;
    private static boolean sendDisabled;
    private static boolean offlineSupported;
    private static boolean logMessages;
    private static boolean fullData;
    private static MetricsCollector sender;
    private static int queueCapacity;
    public static boolean initialized;
    private static String lastError;
    private static UniqueIdGenerator endpoint;
    private static ProgressReporterAdapter eventQueue;
    private static final ThreadLocal contextThreadLocal;
    private static int retryCount;
    private static final Vector<Thread> senderThreads;

    public static synchronized void initialize() {
        if (!initialized) {
            endpoint = null;
            sessionId = null;
            companyId = null;
            applicationId = null;
            channelId = null;
            validatedCompanyId = null;
            libraryVersion = null;
            validatedApplicationId = null;
            logMessages = AnalyticsEventSender.validateIdentifier(FULL_DATA_KEY, true);
            fullData = AnalyticsEventSender.validateIdentifier(OMIT_PII_KEY, false);
            enabled = AnalyticsEventSender.validateIdentifier(OPT_IN_KEY, true);
            optedIn = AnalyticsEventSender.validateIdentifier(SEND_DISABLED_KEY, false);
            sendDisabled = AnalyticsEventSender.validateIdentifier(LOG_MESSAGES_KEY, true);
            offlineSupported = AnalyticsEventSender.validateIdentifier(SSL_KEY, true);
            lastError = AnalyticsEventSender.formatEndpoint(ENDPOINT_KEY, null);
            queueCapacity = 10000;
            sender = null;
            sessionLock = null;
            LOGGER.setContextObject(null);
            LOGGER.setLoggingEnabled(logMessages);
            LOGGER.setDebugEnabled(fullData);
        }
    }

    public static synchronized boolean isEnabled() {
        return initialized;
    }

    public static void setEnabled(boolean param0) {
        enabled = AnalyticsEventSender.validateIdentifier("ris.optin", param0);
    }

    public static boolean isOptedIn() {
        return enabled;
    }

    public static synchronized void setCompanyId(String param0) {
        block4: {
            block3: {
                if (initialized) break block3;
                if (!AnalyticsEventSender.isValidIdentifier(param0)) break block4;
                companyId = param0;
            }
            return;
        }
        PLATFORM_INFO.warning("Setting of company ID to blank/null ignored");
    }

    public static synchronized void setApplicationId(String param0) {
        if (!initialized) {
            applicationId = param0;
        }
    }

    public static synchronized void setChannelId(String param0) {
        if (!initialized) {
            if (AnalyticsEventSender.isValidIdentifier(param0)) {
                channelId = param0;
            } else {
                PLATFORM_INFO.warning("Setting of application ID to blank/null ignored");
            }
        }
    }

    public static synchronized void setEndpoint(String param0) {
        if (initialized) {
            return;
        }
        validatedCompanyId = AnalyticsEventSender.isValidIdentifier(param0) ? param0 : null;
    }

    public static synchronized void setOfflineEndpoint(String param0) {
        if (!initialized) {
            validatedApplicationId = AnalyticsEventSender.isValidIdentifier(param0) ? param0 : null;
        }
    }

    public static void shutdown() {
        AnalyticsEventSender.trackObject(sessionLock, null, null);
    }

    public static synchronized void trackObject(Object param0, SignatureInfo param1, Properties param2) {
        if (!initialized && enabled) {
            AnalyticsEventSender.trackWithPayload(param0, AnalyticsEventSender.newRequest(param1), param2);
        }
    }

    public static void refreshOptIn() {
        AnalyticsEventSender.trackDefault(null, null);
    }

    public static synchronized void trackDefault(SignatureInfo param0, Properties param1) {
        if (!initialized) {
            return;
        }
        AnalyticsEventSender.sendPayload(AnalyticsEventSender.newRequest(param0), param1);
    }

    public static void disable() {
        AnalyticsEventSender.trackTimed(null, null);
    }

    public static synchronized void trackTimed(SignatureInfo param0, Properties param1) {
        AttributionReportSection v2 = AnalyticsEventSender.newRequest(param0);
        AnalyticsEventSender.dispatchAsync(AnalyticsEventSender.dispatch(v2, param1), v2, param1, new TamperReport(AnalyticsEventSender.getEndpoint(), v2, param1));
    }

    public static void trackError(String param0, String param1, int param2) {
        AnalyticsEventSender.trackException(param0, param1, param2, null, null, null, null, null);
    }

    public static synchronized void trackException(String param0, String param1, int param2, StackTraceElement[] param3, String param4, String param5, SignatureInfo param6, Properties param7) {
        AttributionReportSection v8 = AnalyticsEventSender.newRequest(param6);
        boolean v9 = AnalyticsEventSender.dispatch(v8, param7);
        FaultEventElement v10 = new FaultEventElement(AnalyticsEventSender.getEndpoint(), param0, param1, param2, AnalyticsEventSender.toStackFrames(param3), v8, param7);
        v10.setComment(param4);
        v10.setContact(param5);
        AnalyticsEventSender.dispatchAsync(v9, v8, param7, v10);
    }

    public static void setLastError(String param0) {
        AnalyticsEventSender.trackCustomEvent(param0, null, null);
    }

    public static void trackPageView(String param0, Properties param1) {
        AnalyticsEventSender.trackCustomEvent(param0, null, param1);
    }

    public static synchronized void trackCustomEvent(String param0, SignatureInfo param1, Properties param2) {
        if (initialized && enabled && AnalyticsEventSender.isValidIdentifier(param0)) {
            AnalyticsEventSender.sendWithTimeout(param1, param0, 0, param2);
        }
    }

    public static void trackState(String param0, Properties param1) {
        AnalyticsEventSender.trackLink(param0, null, param1);
    }

    public static synchronized void trackLink(String param0, SignatureInfo param1, Properties param2) {
        if (!(initialized && enabled && AnalyticsEventSender.isValidIdentifier(param0))) {
            return;
        }
        AnalyticsEventSender.sendWithTimeout(param1, param0, 1, param2);
    }

    public static void trackAppStart(String param0, Properties param1) {
        AnalyticsEventSender.trackAppStop(param0, null, param1);
    }

    public static synchronized void trackAppStop(String param0, SignatureInfo param1, Properties param2) {
        if (!(initialized && enabled && AnalyticsEventSender.isValidIdentifier(param0))) {
            return;
        }
        AnalyticsEventSender.sendWithTimeout(param1, param0, 2, param2);
    }

    public static void flushQueue() {
        AnalyticsEventSender.queueRequest(null, null);
    }

    public static synchronized void queueRequest(SignatureInfo param0, Properties param1) {
        if (!initialized || !enabled) {
            return;
        }
        AnalyticsEventSender.send(param0, null);
    }

    public static void trackUser(String param0, Properties param1) {
        AnalyticsEventSender.trackNavigation(param0, null, param1);
    }

    public static synchronized void trackNavigation(String param0, SignatureInfo param1, Properties param2) {
        if (!initialized || !enabled) {
            return;
        }
        AnalyticsEventSender.sendRaw(param0, param1, param2);
    }

    public static boolean isQueueEmpty() {
        return UniqueIdGenerator.isUuid(companyId) && UniqueIdGenerator.isUuid(channelId);
    }

    public static void recordFailure(Throwable param0, int param1) {
        AnalyticsEventSender.trackFailure(param0, param1, null, null, null, null);
    }

    public static synchronized void trackFailure(Throwable param0, int param1, String param2, String param3, SignatureInfo param4, Properties param5) {
        try {
            if (initialized && enabled && contextThreadLocal.get() != param0) {
                FaultEventElement v6 = new FaultEventElement(AnalyticsEventSender.getEndpoint(), param1, param0, AnalyticsEventSender.newRequest(param4), param5);
                v6.setComment(param2);
                v6.setContact(param3);
                eventQueue.sendPacket(v6);
                contextThreadLocal.set(param0);
            }
            return;
        }
        catch (ThreadDeath v7) {
            throw v7;
        }
        catch (Throwable v6) {
            PLATFORM_INFO.severe(v6.getLocalizedMessage());
            return;
        }
    }

    public static synchronized void trackFailureDetailed(Throwable param0, int param1, String param2, String param3, SignatureInfo param4, Properties param5, boolean param6) {
        try {
            if (contextThreadLocal.get() == param0) return;
            AttributionReportSection v7 = AnalyticsEventSender.newRequest(param4);
            boolean v8 = param6 && AnalyticsEventSender.dispatch(v7, param5);
            FaultEventElement v9 = new FaultEventElement(AnalyticsEventSender.getEndpoint(), param1, param0, v7, param5);
            v9.setComment(param2);
            v9.setContact(param3);
            AnalyticsEventSender.dispatchAsync(v8, v7, param5, v9);
            contextThreadLocal.set(param0);
            return;
        }
        catch (Throwable v7) {
            PLATFORM_INFO.severe(v7.getLocalizedMessage());
            return;
        }
    }

    public static RemoteArtifactFetcher buildEvent(boolean param0, String param1) throws MalformedURLException {
        try {
            String string;
            boolean bl = AnalyticsEventSender.validateIdentifier("ris.ssl", param0);
            if (AnalyticsEventSender.isValidIdentifier(param1)) {
                string = param1;
                return LOGGER.createMessage(bl, AnalyticsEventSender.formatEndpoint("ris.endpoint", string));
            }
            string = "so-s.info/endpoint";
            return LOGGER.createMessage(bl, AnalyticsEventSender.formatEndpoint("ris.endpoint", string));
        }
        catch (IOException v2) {
            if (!(v2 instanceof MalformedURLException)) throw new RuntimeException(v2);
            throw (MalformedURLException)v2;
        }
    }

    private static void trackWithPayload(Object param0, AttributionReportSection param1, Properties param2) {
        // OpenDashO: telemetry is disabled - nothing leaves the machine.
        if (true) {
            return;
        }
        if (!UniqueIdGenerator.isUuid(companyId)) {
            PLATFORM_INFO.severe("Company ID '" + companyId + "' is not valid.");
            return;
        }
        if (!UniqueIdGenerator.isUuid(channelId)) {
            PLATFORM_INFO.severe("Application ID '" + channelId + "' is not valid.");
            return;
        }
            LOGGER.setDebugEnabled(fullData);
            LOGGER.setContextObject(param0);
            if (validatedApplicationId == null) {
                validatedApplicationId = LOGGER.getErrorMessage();
            }
        try {
            eventQueue = LOGGER.createReport(new CompanyInfoElement(sessionId, companyId), new ApplicationElement(channelId, applicationId, validatedCompanyId, libraryVersion, validatedApplicationId), AnalyticsEventSender.getSender(), AnalyticsEventSender.buildEvent(offlineSupported, lastError));
        }
        catch (Exception v3) {
            PLATFORM_INFO.severe("Unable to create analytics report: " + v3.getLocalizedMessage());
            return;
        }
        eventQueue.setIndeterminate(!optedIn);
        eventQueue.setCancelable(sendDisabled);
        endpoint = eventQueue.getProgressBar();
        LOGGER.setLoggingEnabled(logMessages);
        eventQueue.updateProgress(new ContextSnapshot(endpoint, param1, param2));
        eventQueue.sendPacket(new SessionStartElement(endpoint, param1, null));
        initialized = true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static void sendPayload(AttributionReportSection param0, Properties param1) {
        Throwable v3222 = null;
        block12: {
            initialized = false;
            int v2 = Thread.currentThread().getPriority();
            if (eventQueue != null) {
                eventQueue.start();
                if (endpoint != null) {
                    if (logMessages) {
                        try {
                            Thread.currentThread().setPriority(v2 + 2);
                        }
                        catch (Exception exception) {}
                        while (!senderThreads.isEmpty()) {
                            Thread.yield();
                        }
                    }
                    eventQueue.sendPacket(new SessionStopReport(endpoint, param0, null));
                    eventQueue.sendPacket(new AppStopReport(endpoint, param0, param1));
                }
                eventQueue.stop();
            }
            LOGGER.setContextObject(null);
            try {
                Thread.currentThread().setPriority(v2);
            }
            catch (Exception exception) {}
            catch (Throwable v3222x) {
                try {
                    Thread.currentThread().setPriority(v2);
                }
                catch (Exception exception) {}
            }
            break block12;
        }
        eventQueue = null;
        endpoint = null;
        if (v3222 instanceof RuntimeException) {
            throw (RuntimeException)v3222;
        }
        if (v3222 instanceof Error) {
            throw (Error)v3222;
        }
    }

    public static void sendWithTimeout(SignatureInfo param0, String param1, int param2, Properties param3) {
        eventQueue.sendPacket(new SessionEventBlock(AnalyticsEventSender.getEndpoint(), param1, AnalyticsEventSender.newRequest(param0), param3, param2));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static void send(final SignatureInfo param0, final Properties param1) {
        Vector<Thread> v2 = senderThreads;
        synchronized (v2) {
            if (senderThreads.size() >= 128) return;
            final UniqueIdGenerator v3 = AnalyticsEventSender.getEndpoint();
            final ProgressReporterAdapter v4 = eventQueue;
            Thread v5 = new Thread(){

                public void run() {
                    try {
                        Thread v1 = Thread.currentThread();
                        v1.setPriority(6);
                        v1.setName("RI-SystemProfile@" + this.hashCode());
                        v4.sendPacket(new SystemProfile(v3, AnalyticsEventSender.newRequest(param0), param1));
                        return;
                    }
                    finally {
                        senderThreads.remove(this);
                        return;
                    }
                }
            };
            senderThreads.add(v5);
            v5.start();
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static void sendRaw(final String param0, final SignatureInfo param1, final Properties param2) {
        Vector<Thread> v3 = senderThreads;
        synchronized (v3) {
            if (senderThreads.size() >= 128) return;
            final UniqueIdGenerator v4 = AnalyticsEventSender.getEndpoint();
            final ProgressReporterAdapter v5 = eventQueue;
            Thread v6 = new Thread(){

                public void run() {
                    try {
                        Thread v1 = Thread.currentThread();
                        v1.setPriority(6);
                        v1.setName("RI-PerformanceProbe@" + this.hashCode());
                        v5.sendPacket(new PerformanceProbe(v4, param0, AnalyticsEventSender.newRequest(param1), param2));
                        return;
                    }
                    finally {
                        senderThreads.remove(this);
                        return;
                    }
                }
            };
            senderThreads.add(v6);
            v6.start();
            return;
        }
    }

    private static boolean dispatch(AttributionReportSection param0, Properties param1) {
        if (AnalyticsEventSender.isEnabled()) return false;
        boolean bl = true;
        boolean v2 = bl;
        if (!v2) return v2;
        AnalyticsEventSender.trackWithPayload(sessionLock, param0, param1);
        return v2;
    }

    private static void dispatchAsync(boolean param0, AttributionReportSection param1, Properties param2, AbstractReportElement param3) {
        if (initialized) {
            eventQueue.sendPacket(param3);
            if (param0) {
                AnalyticsEventSender.sendPayload(param1, param2);
            }
        }
    }

    private static MetricsCollector getSender() {
        MetricsCollector metricsCollector;
        block1: {
            if (sender != null) break block1;
            metricsCollector = new AttemptLimiter(queueCapacity);
            return metricsCollector;
        }
        metricsCollector = sender;
        return metricsCollector;
    }

    private static UniqueIdGenerator getEndpoint() {
        return endpoint;
    }

    private static boolean isValidIdentifier(String param0) {
        if (param0 == null) return false;
        if (param0.length() <= 0) return false;
        return true;
    }

    private static boolean validateIdentifier(String param0, boolean param1) {
        boolean bl;
        String v2 = System.getProperty(param0);
        if (AnalyticsEventSender.isValidIdentifier(v2)) {
            bl = Boolean.parseBoolean(v2);
            return bl;
        }
        bl = param1;
        return bl;
    }

    private static String formatEndpoint(String param0, String param1) {
        String v2 = System.getProperty(param0);
        return AnalyticsEventSender.isValidIdentifier(v2) ? v2 : param1;
    }

    private static AttributionReportSection newRequest(SignatureInfo param0) {
        if (param0 == null) {
            return new AttributionReportSection(null, 0L, null, null, null, null);
        }
        return new AttributionReportSection(param0.stringField, param0.timestamp, param0.name, param0.checksum, null, null);
    }

    public static void reset() {
        if (!initialized) {
            return;
        }
        new Thread(new Runnable(){

            public void run() {
                eventQueue.getResponseCode();
            }
        }).start();
    }

    private static StackFrame[] toStackFrames(StackTraceElement[] param0) {
        int v2;
        ArrayList<StackFrame> v1;
        if (param0 != null) {
            v1 = new ArrayList<StackFrame>();
            v2 = param0.length;
        } else {
            return null;
        }
        for (int v3 = 0; v3 < v2; ++v3) {
            StackTraceElement v4 = param0[v3];
            if (v4 == null) continue;
            v1.add(new StackFrame(v4.getClassName(), v4.getMethodName(), v4.getFileName(), v4.getLineNumber()));
        }
        return v1.toArray(new StackFrame[0]);
    }

    public static synchronized String getCompanyId() {
        return applicationId;
    }

    public static synchronized String getApplicationId() {
        return sessionId;
    }

    public static /* synthetic */ String getChannelId() {
        return "RI-SystemProfile@";
    }

    public static /* synthetic */ String getLibraryVersion() {
        return "RI-PerformanceProbe@";
    }

    static {
        enabled = true;
        sendDisabled = true;
        offlineSupported = true;
        logMessages = true;
        fullData = false;
        contextThreadLocal = new ThreadLocal();
        retryCount = 128;
        senderThreads = new Vector(retryCount);
        OPT_IN_KEY = "ris.optin";
        SEND_DISABLED_KEY = "ris.send.disabled";
        LOG_MESSAGES_KEY = "ris.support.offline";
        OFFLINE_SUPPORT_KEY = "ris.log.messages";
        SSL_KEY = "ris.ssl";
        FULL_DATA_KEY = "ris.full.data";
        OMIT_PII_KEY = "ris.omit.pii";
        ENDPOINT_KEY = "ris.endpoint";
        DEFAULT_ENDPOINT = "so-s.info/endpoint";
        COMMUNITY_ENDPOINT = "so-s.info/community";
        SYSTEM_PROFILE_PREFIX = "RI-SystemProfile@";
        PERFORMANCE_PROBE_PREFIX = "RI-PerformanceProbe@";
        AnalyticsEventSender.initialize();
    }
}

