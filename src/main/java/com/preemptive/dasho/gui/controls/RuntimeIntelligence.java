package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.app.analytics.AnalyticsEventSender;
import com.preemptive.dasho.app.analytics.AnalyticsBufferingSender;
import com.preemptive.dasho.app.analytics.ApplicationElement;
import com.preemptive.dasho.support.collections.CachedIdentifierProvider;
import com.preemptive.dasho.support.collections.CatalogEntryView;
import com.preemptive.dasho.bytecode.model.ClassFileStamp;
import com.preemptive.dasho.app.analytics.CompanyInfoElement;
import com.preemptive.dasho.project.rules.DefaultSettings;
import com.preemptive.dasho.app.analytics.DiskVolumeInfo;
import com.preemptive.dasho.support.collections.DownloadCacheAdapter;
import com.preemptive.dasho.support.logging.ExceptionElement;
import com.preemptive.dasho.project.rules.ExecutionTimingEntry;
import com.preemptive.dasho.app.analytics.FaultEventElement;
import com.preemptive.dasho.app.analytics.GraphicsDeviceInfo;
import com.preemptive.dasho.app.licensing.HardwareIdentity;
import com.preemptive.dasho.app.JavaRuntimeInfo;
import com.preemptive.dasho.support.collections.LabeledValue;
import com.preemptive.dasho.app.licensing.LicenseRecord2;
import com.preemptive.dasho.app.licensing.LicenseServiceRequest;
import com.preemptive.dasho.support.logging.LogAdapter;
import com.preemptive.dasho.support.crypto.Md5Hasher;
import com.preemptive.dasho.app.analytics.MemoryInfo;
import com.preemptive.dasho.app.analytics.MemoryUsage;
import com.preemptive.dasho.app.analytics.MemoryUsageMonitor;
import com.preemptive.dasho.app.analytics.MetricsCollector;
import com.preemptive.dasho.support.collections.NamedDimensions;
import com.preemptive.dasho.support.http.NetworkHostInfo;
import com.preemptive.dasho.support.io.OfflineResourceDirectory;
import com.preemptive.dasho.app.analytics.OsInfo;
import com.preemptive.dasho.support.logging.ProgressReporterAdapter;
import com.preemptive.dasho.project.rules.ProjectLogger;
import com.preemptive.dasho.support.reflect.ReflectiveMethodInvoker;
import com.preemptive.dasho.project.rules.RemoteArtifactFetcher;
import com.preemptive.dasho.app.analytics.RuntimeContext;
import com.preemptive.dasho.bytecode.instructions.StackFrame;
import com.preemptive.dasho.support.time.TimeProvider;
import com.preemptive.dasho.support.time.TimeZoneState;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.TimeZone;
import java.util.logging.LogManager;
import java.util.logging.Logger;
import java.util.prefs.Preferences;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.LookAndFeel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

public final class RuntimeIntelligence
extends CachedIdentifierProvider
implements RuntimeContext {
    private final TimeZone TIME_ZONE = TimeZone.getTimeZone("GMT");
    private final String HTTPS_PREFIX;
    private final String HTTP_PREFIX;
    private final String LANGUAGE_NAME;
    private final String JAVA_VERSION_PROPERTY;
    private final String PATH_SEPARATOR;
    private final String USER_NAME_PROPERTY;
    private final String LOCALHOST;
    private final String LOOPBACK_ADDRESS;
    private final String OS_PATCH_PROPERTY;
    private final String UNKNOWN;
    private final String OS_NAME_PROPERTY;
    private final String OS_VERSION_PROPERTY;
    private final String USER_DOMAIN_ENV;
    private final String SPACE;
    private final LogAdapter logger;
    private final Md5Hasher runtimeInfo;
    private final String applicationName;
    private ReflectiveMethodInvoker licenseInfo;
    private ReflectiveMethodInvoker licenseToken;
    private ReflectiveMethodInvoker licenseExpiry;
    private CatalogEntryView licenseState;
    private String licenseKey;
    private ClassFileStamp errorHandler = null;
    private boolean enabled = true;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public RuntimeIntelligence(String param1) {
        this.HTTPS_PREFIX = "https://";
        this.HTTP_PREFIX = "http://";
        this.LANGUAGE_NAME = "Java";
        this.JAVA_VERSION_PROPERTY = "java.runtime.version";
        this.PATH_SEPARATOR = "\\";
        this.USER_NAME_PROPERTY = "user.name";
        this.LOCALHOST = "localhost";
        this.LOOPBACK_ADDRESS = "127.0.0.1";
        this.OS_PATCH_PROPERTY = "sun.os.patch.level";
        this.UNKNOWN = "unknown";
        this.OS_NAME_PROPERTY = "os.name";
        this.OS_VERSION_PROPERTY = "os.version";
        this.USER_DOMAIN_ENV = "USERDOMAIN";
        this.SPACE = " ";
        this.applicationName = param1;
        this.runtimeInfo = new Md5Hasher();
        LogManager v2 = LogManager.getLogManager();
        synchronized (v2) {
            Logger v3 = v2.getLogger("com.preemptive.RuntimeIntelligence");
            if (v3 == null || !(v3 instanceof LogAdapter)) {
                v3 = new ProjectLogger("com.preemptive.RuntimeIntelligence");
                v2.addLogger(v3);
            }
            this.logger = (ProjectLogger)v3;
            return;
        }
    }

    public String getLanguageName() {
        return this.LANGUAGE_NAME;
    }

    public String getApplicationName() {
        return this.applicationName;
    }

    public Calendar getStartTime() {
        return Calendar.getInstance(this.TIME_ZONE, Locale.US);
    }

    public void setLoggingEnabled(boolean param1) {
        this.enabled = param1;
    }

    public void setContextObject(Object param1) {
    }

    public LogAdapter getService() {
        return this.logger;
    }

    public ProgressReporterAdapter createReport(CompanyInfoElement param1, ApplicationElement param2, MetricsCollector param3, RemoteArtifactFetcher param4) {
        return new AnalyticsBufferingSender(param1, param2, param3, param4, "true".equalsIgnoreCase(System.getProperty(AnalyticsEventSender.OFFLINE_SUPPORT_KEY, "false")));
    }

    public RemoteArtifactFetcher createMessage(boolean param1, String param2) throws MalformedURLException {
        String string;
        StringBuilder stringBuilder = new StringBuilder();
        if (param1) {
            string = this.HTTPS_PREFIX;
            return new LicenseServiceRequest(new URL(stringBuilder.append(string).append(param2).toString()));
        }
        string = this.HTTP_PREFIX;
        return new LicenseServiceRequest(new URL(stringBuilder.append(string).append(param2).toString()));
    }

    public DownloadCacheAdapter createCacheStore(String param1, MetricsCollector param2) {
        return new OfflineResourceDirectory(param1, param2);
    }

    public NamedDimensions getProxySettings() {
        NamedDimensions v1 = null;
        if (GraphicsEnvironment.isHeadless()) return v1;
        if (!this.enabled) return v1;
        try {
            GraphicsDevice v2 = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            Rectangle v3 = v2.getDefaultConfiguration().getBounds();
            return new NamedDimensions(v2.getIDstring(), v3.width, v3.height, v2.getDisplayMode().getRefreshRate());
        }
        catch (ThreadDeath v2) {
            throw v2;
        }
        catch (Throwable v2) {
            this.logger.severe(v2.getLocalizedMessage());
        }
        return v1;
    }

    public GraphicsDeviceInfo getHttpClient() {
        GraphicsDeviceInfo v1 = null;
        if (GraphicsEnvironment.isHeadless()) return v1;
        if (!this.enabled) return v1;
        try {
            GraphicsDevice v432 = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            long v3 = v432.getDisplayMode().getBitDepth();
            return new GraphicsDeviceInfo(v432.getIDstring(), v3 <= 0L ? 0L : (long)Math.pow(2.0, v3), v432.getAvailableAcceleratedMemory());
        }
        catch (ThreadDeath v432) {
            throw v432;
        }
        catch (Throwable v432) {
            this.logger.severe(v432.getLocalizedMessage());
        }
        return v1;
    }

    public MemoryUsage getMetrics() {
        long v1 = Runtime.getRuntime().totalMemory();
        return new MemoryUsage(v1, Math.max(1L, v1 - Runtime.getRuntime().freeMemory()));
    }

    public DiskVolumeInfo[] getPropertyGroups() {
        ArrayList<DiskVolumeInfo> v1 = new ArrayList<DiskVolumeInfo>();
        if (this.enabled) {
            if (this.licenseInfo == null) {
                this.licenseInfo = new ReflectiveMethodInvoker(File.class, "getTotalSpace", null);
            }
            if (this.licenseToken == null) {
                this.licenseToken = new ReflectiveMethodInvoker(File.class, "getFreeSpace", null);
            }
            File[] v2 = File.listRoots();
            int v3 = 0;
            while (v3 < v2.length) {
                File v4 = v2[v3];
                Long v5 = (Long)this.licenseInfo.invokeNoArgs(v4);
                Long v6 = (Long)this.licenseToken.invokeNoArgs(v4);
                String string = v4.getPath();
                long l2 = v5 == null ? 0L : v5;
                long l = v6 == null ? 0L : v6;
                v1.add(new DiskVolumeInfo(string, l2, l));
                ++v3;
            }
        }
        return v1.toArray(new DiskVolumeInfo[v1.size()]);
    }

    public String getPlatformVersion() {
        if (this.enabled) {
            String v1 = this.resolveIdentifier();
            if (v1 != null) return v1;
            return this.UNAVAILABLE;
        }
        String v1 = OsInfo.isWindows() ? this.getHostName() : null;
        if (v1 != null) return v1 + this.PATH_SEPARATOR + System.getProperty(this.USER_NAME_PROPERTY);
        InetAddress v2 = this.getLocalAddress();
        v1 = v2 == null ? null : v2.getHostName();
        return v1 + this.PATH_SEPARATOR + System.getProperty(this.USER_NAME_PROPERTY);
    }

    public ClassFileStamp getErrorHandler() {
        if (this.errorHandler == null) {
            String v1 = null;
            String v2 = null;
            if (this.enabled) {
                v1 = this.UNAVAILABLE;
                v2 = this.LOOPBACK_ADDRESS;
            } else {
                InetAddress v3 = this.getLocalAddress();
                if (v3 == null) {
                    v1 = this.LOCALHOST;
                    v2 = this.LOOPBACK_ADDRESS;
                } else {
                    v1 = v3.getHostName();
                    v2 = v3.getHostAddress();
                }
            }
            this.errorHandler = new ClassFileStamp(v1, v2, Locale.getDefault().toString(), this.LANGUAGE_NAME, System.getProperty(this.JAVA_VERSION_PROPERTY));
        }
        return this.errorHandler;
    }

    public byte[] readResourceBytes(String param1) {
        return this.runtimeInfo.hash(param1);
    }

    public NetworkHostInfo[] getSubscribers() {
        ArrayList<NetworkHostInfo> v1 = new ArrayList<NetworkHostInfo>();
        if (!this.enabled) {
            if (this.licenseExpiry == null) {
                this.licenseExpiry = new ReflectiveMethodInvoker("java.net.NetworkInterface", "getHardwareAddress", null);
            }
            try {
                Enumeration<NetworkInterface> v2 = NetworkInterface.getNetworkInterfaces();
                while (v2.hasMoreElements()) {
                    NetworkInterface v3 = v2.nextElement();
                    Enumeration<InetAddress> v4 = v3.getInetAddresses();
                    while (v4.hasMoreElements()) {
                        InetAddress v5 = v4.nextElement();
                        if (v5.isLoopbackAddress()) continue;
                        v1.add(new NetworkHostInfo(v3.getName(), v5.getHostAddress(), (byte[])this.licenseExpiry.invokeNoArgs(v3)));
                    }
                }
            }
            catch (SocketException socketException) {
                try {
                    v1.add(new NetworkHostInfo(null, InetAddress.getLocalHost().getHostAddress(), null));
                }
                catch (Exception exception) {}
            }
        }
        ArrayList<NetworkHostInfo> arrayList = v1;
        return arrayList.toArray(new NetworkHostInfo[arrayList.size()]);
    }

    public ExecutionTimingEntry[] getProcessors() {
        if (!this.enabled) {
            return new ExecutionTimingEntry[0];
        }
        Collection<ExecutionTimingEntry> v1 = this.getLicenseState().readMemoryValues();
        return v1.toArray(new ExecutionTimingEntry[v1.size()]);
    }

    public int getProcessorCount() {
        return Math.max(this.getConnectTimeout(), this.getConnectTimeout());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final int getConnectTimeout() {
        try {
            ThreadMXBean v1 = ManagementFactory.getThreadMXBean();
            if (!v1.isThreadCpuTimeSupported()) return -1;
            boolean v2 = v1.isThreadCpuTimeEnabled();
            try {
                long v18;
                if (!v2) {
                    v1.setThreadCpuTimeEnabled(true);
                }
                long[] v3 = v1.getAllThreadIds();
                int v4 = v3.length;
                long[] v5 = new long[v4];
                for (int v6 = 0; v6 < v4; ++v6) {
                    v5[v6] = v1.getThreadCpuTime(v3[v6]);
                }
                long v6 = System.currentTimeMillis();
                try {
                    Thread.sleep(500L);
                }
                catch (Exception v8) {
                    // empty catch block
                }
                long[] v8 = v1.getAllThreadIds();
                v4 = v8.length;
                long[] v9 = new long[v4];
                for (int v10 = 0; v10 < v4; ++v10) {
                    v9[v10] = v1.getThreadCpuTime(v8[v10]);
                }
                long v10 = System.currentTimeMillis();
                long v12 = 0L;
                HashMap<Long, Long> v14 = new HashMap<Long, Long>();
                v4 = v3.length;
                for (int v15 = 0; v15 < v4; ++v15) {
                    long v16 = v5[v15];
                    if (v16 <= -1L) continue;
                    v14.put(v3[v15], v16);
                    v12 += v16;
                }
                long v15 = 0L;
                v4 = v8.length;
                for (int v17 = 0; v17 < v4; ++v17) {
                    long v23 = v9[v17];
                    if (v23 > -1L) {
                        v14.remove(v8[v17]);
                        v15 += v23;
                    }
                }
                java.util.Iterator<Long> v20 = v14.values().iterator();
                double v21 = (double)v15;
                while (v20.hasNext()) {
                    v21 += (double)v20.next();
                }
                v21 /= 10000.0;
                v21 /= (double)Runtime.getRuntime().availableProcessors();
                int v19 = (int)Math.min(100L, Math.max(Math.round(v21 / (double)(v10 - v6)), 0L));
                return v19;
            }
            finally {
                if (!v2) {
                    v1.setThreadCpuTimeEnabled(false);
                }
            }
        }
        catch (Exception exception) {
            return -1;
        }
    }

    public LicenseRecord2 getRepository() {
        int v122 = 0;
        String v1 = System.getProperty(this.OS_PATCH_PROPERTY);
        RuntimeIntelligence runtimeIntelligence = this;
        String v2 = runtimeIntelligence.getProperty(runtimeIntelligence.getProperty(System.getProperty(runtimeIntelligence.OS_NAME_PROPERTY), System.getProperty(this.OS_VERSION_PROPERTY)), v1 != null && !v1.equalsIgnoreCase(this.UNKNOWN) ? v1 : null);
        long v3 = 0L;
        long v5 = 0L;
        if (v1 != null && (v122 = RuntimeIntelligence.getIntProperty(v1, 0)) >= 0) {
            int v9;
            int v10;
            int v8 = RuntimeIntelligence.getSystemPropertyInt(v1, v122);
            v3 = Long.parseLong(v1.substring(v122, v8));
            if (v8 < v1.length() && v1.charAt(v8) == '.' && (v10 = RuntimeIntelligence.getSystemPropertyInt(v1, v9 = v8 + 1)) > v9) {
                v5 = Long.parseLong(v1.substring(v9, v10));
            }
        }
        String v9 = null;
        if (this.enabled) {
            CatalogEntryView v10 = this.getLicenseState();
            Calendar v11 = v10.getTimestamp();
            long l = v11 == null ? 0L : v11.getTimeInMillis();
            v122 = (int)l;
            if (!this.enabled) {
                v9 = v10.getDescription();
            }
        }
        return new LicenseRecord2(v2, v3, v5, v122, v9);
    }

    public TimeZoneState getServerUrl() {
        TimeZone v1 = TimeZone.getDefault();
        return new TimeZoneState(v1.getRawOffset() / 60000, v1.inDaylightTime(new Date()));
    }

    public String getHostName() {
        block4: {
            block3: {
                if (this.enabled) return null;
                if (!OsInfo.isWindows() || this.licenseKey != null) break block3;
                this.licenseKey = OsInfo.normalizeOsName(this.USER_DOMAIN_ENV);
                if (this.licenseKey == null && this.enabled) break block4;
            }
            return this.licenseKey;
        }
        ((JavaRuntimeInfo)this.getLicenseState()).getHomeDirectory();
        return this.licenseKey;
    }

    public MemoryInfo getThreadPool() {
        MemoryInfo memoryInfo;
        if (this.enabled) {
            memoryInfo = new MemoryInfo(this.getLicenseState().getMajorVersion(), this.getLicenseState().getMinorVersion(), this.getLicenseState().getPatchVersion());
            return memoryInfo;
        }
        memoryInfo = new MemoryInfo(0, 0, 0);
        return memoryInfo;
    }

    public HardwareIdentity getCredentials() {
        String v1 = null;
        String v2 = null;
        if (this.enabled) {
            CatalogEntryView v3 = this.getLicenseState();
            v1 = v3.getVersionString();
            v2 = v3.getDateTimeText();
        }
        return new HardwareIdentity(v1, v2);
    }

    private final CatalogEntryView getLicenseState() {
        if (this.licenseState != null) return this.licenseState;
        if (OsInfo.isWindows()) {
            this.licenseState = TimeProvider.getInstance();
            return this.licenseState;
        }
        if (!OsInfo.isMacOsX()) {
            this.licenseState = MemoryUsageMonitor.getInstance();
            return this.licenseState;
        }
        this.licenseState = DefaultSettings.getInstance();
        return this.licenseState;
    }

    private final String getProperty(String param1, String param2) {
        String v3 = param1;
        if (v3 != null && v3.length() != 0) {
            if (param2 != null && param2.length() > 0) {
                v3 = v3 + this.SPACE + param2;
            }
        } else {
            v3 = param2;
        }
        if (v3 == null) return "";
        String string = v3.trim();
        return string;
    }

    private static int getIntProperty(String param0, int param1) {
        int v2 = param0.length();
        int v3 = param1 - 1;
        do {
            if (++v3 < v2) continue;
            return -1;
        } while (!Character.isDigit(param0.charAt(v3)));
        return v3;
    }

    private static int getSystemPropertyInt(String param0, int param1) {
        int v2 = param0.length();
        int v3 = param1 - 1;
        do {
            if (++v3 < v2) continue;
            return v2;
        } while (Character.isDigit(param0.charAt(v3)));
        return v3;
    }

   private final InetAddress getLocalAddress() {
      InetAddress v1 = null;

      try {
         var v2 = InetAddress.getLocalHost();
         if (!v2.isLoopbackAddress()) {
            v1 = v2;
            if (this.isIpv4Address(v2)) {
               return v2;
            }
         }
      } catch (UnknownHostException var6) {
      }

      try {
         var var8 = NetworkInterface.getNetworkInterfaces();

         while (var8.hasMoreElements()) {
            var v3 = (NetworkInterface)var8.nextElement();
            var v4 = v3.getInetAddresses();

            while (v4.hasMoreElements()) {
               var v5 = (InetAddress)v4.nextElement();
               if (!v5.isLoopbackAddress()) {
                  if (v1 == null) {
                     v1 = v5;
                  }

                  if (this.isIpv4Address(v5)) {
                     return v5;
                  }
               }
            }
         }
      } catch (SocketException var7) {
      }

      return v1;
   }

    public byte[] getFingerprint() {
        int v42 = 0;
        NetworkHostInfo v5;
        byte[] v1 = null;
        NetworkHostInfo[] v2 = this.getSubscribers();
        try {
            InetAddress v3 = InetAddress.getLocalHost();
            while (v1 == null && v42 < v2.length) {
                v5 = v2[v42++];
                if (!v3.equals(((NetworkHostInfo)v5).hostAddress)) continue;
                v1 = ((NetworkHostInfo)v5).rawAddress;
            }
        }
        catch (UnknownHostException unknownHostException) {}
        int v3 = 0;
        while (v1 == null && v3 < v2.length) {
            v1 = v2[v3++].rawAddress;
        }
        if (v1 != null) return v1;
        Enumeration<NetworkInterface> v44;
        try {
            v44 = NetworkInterface.getNetworkInterfaces();
        }
        catch (SocketException socketException) {
            return v1;
        }
        block6: while (v1 == null) {
            InetAddress v7;
            if (!v44.hasMoreElements()) return v1;
            NetworkInterface v45 = (NetworkInterface)v44.nextElement();
            Enumeration<InetAddress> v6 = v45.getInetAddresses();
            do {
                if (!v6.hasMoreElements()) continue block6;
            } while ((v7 = v6.nextElement()).isLoopbackAddress() || (v1 = v7.getAddress()) == null);
            v1[0] = (byte)(v1[0] | 1);
        }
        return v1;
    }

    public void handleFailure(Throwable param1, FaultEventElement param2) {
        block0: while (param1 != null) {
            ExceptionElement v3 = new ExceptionElement(param1.getClass().getName(), param1.getMessage());
            StackTraceElement[] v4 = param1.getStackTrace();
            int v5 = v4.length;
            boolean v6 = false;
            int v7 = 0;
            while (true) {
                if (v7 < v5) {
                    StackTraceElement v8 = v4[v7];
                    if (v8 != null) {
                        v3.addChild(new StackFrame(v8.getClassName(), v8.getMethodName(), v8.getFileName(), v8.getLineNumber()));
                        v6 = true;
                    }
                } else {
                    if (!v6) {
                        v3.addChild(StackFrame.copy());
                    }
                    param2.addException(v3);
                    param1 = param1.getCause();
                    continue block0;
                }
                ++v7;
            }
        }
        return;
    }

    public boolean reportError(Object param1, final Throwable param2, final LabeledValue param3) {
        final Component v4 = ActiveWindowResolver.resolveComponent(param1);
        if (v4 == null) {
            return false;
        }
        Runnable v5 = new Runnable(){

            public void run() {
                DetailTextArea detailTextArea;
                DetailTextArea detailTextArea2;
                block7: {
                    LookAndFeel v1 = UIManager.getLookAndFeel();
                    if (v1 == null) {
                        try {
                            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                            break block7;
                        }
                        catch (Exception v2) {
                            RuntimeIntelligence.this.logger.severe(v2.getLocalizedMessage());
                        }
                        try {
                            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                        }
                        catch (Exception v3) {
                            RuntimeIntelligence.this.logger.severe(v3.getLocalizedMessage());
                        }
                    }
                }
                Font v2 = UIManager.getFont("Label.font");
                Font v3 = v2.deriveFont(0);
                final Font v42 = v2.deriveFont(1);
                int v5 = v2.getSize();
                final MatteBorder v6 = BorderFactory.createMatteBorder(0, 0, v5 / 4, 0, UIManager.getColor("textHighlight"));
                detailTextArea2 = new DetailTextArea((param3.name == null ? "This application" : param3.name) + " has encountered a problem" + (param2 instanceof Error ? " and must be terminated" : "") + ". We are sorry for the inconvenience.");
                DetailTextArea v7 = detailTextArea2;
                v7.setFont(v42);
                v7.setColumns(32);
                String v8 = param2.getClass().getName();
                String v9 = param2.getLocalizedMessage();
                if (v9 != null && v9.length() > 0) {
                    v8 = v8 + ": " + v9;
                }
                DetailTextArea v10 = new DetailTextArea(v8);
                v10.setFont(v3);
                detailTextArea = new DetailTextArea("Please tell " + (param3.value == null ? "us" : param3.value) + " about this problem.");
                DetailTextArea v11 = detailTextArea;
                v11.setFont(v42);
                v11.setColumns(32);
                DetailTextArea v12 = new DetailTextArea("To help improve the software you use, " + (param3.value == null ? "we are" : param3.value + " is") + " interested in learning more about this error. We have created a report about the error for you to send to us.");
                v12.setFont(v3);
                v12.setColumns(32);
                JButton v13 = new JButton("Add Details");
                JButton v14 = new JButton("Send");
                JButton v15 = new JButton("Don't Send");
                JPanel v16 = new JPanel(new GridBagLayout());
                v16.setBorder(BorderFactory.createCompoundBorder(v6, new EmptyBorder(v5, v5, v5, v5)));
                GridBagConstraints v17 = new GridBagConstraints();
                v17.weightx = 1.0;
                v17.fill = 2;
                v16.add((Component)v7, v17);
                JPanel v18 = new JPanel(new GridBagLayout());
                v18.setBorder(BorderFactory.createCompoundBorder(v6, new EmptyBorder(v5, v5, v5, v5)));
                v17 = new GridBagConstraints();
                v17.weightx = 1.0;
                v17.weighty = 1.0;
                v17.fill = 1;
                v17.insets = new Insets(0, 0, v5, 0);
                v18.add((Component)v10, v17);
                v17 = new GridBagConstraints();
                v17.weightx = 1.0;
                v17.fill = 2;
                v17.gridy = 1;
                v18.add((Component)v11, v17);
                v17.gridy = 2;
                v17.insets = new Insets(v5, 0, 0, 0);
                v18.add((Component)v12, v17);
                JPanel v19 = new JPanel(new GridBagLayout());
                v19.setBorder(new EmptyBorder(v5, v5, v5, v5));
                v17 = new GridBagConstraints();
                v17.weightx = 1.0;
                v17.anchor = 17;
                v17.insets = new Insets(0, 0, 0, v5);
                v19.add((Component)v13, v17);
                v17.gridx = 1;
                v17.weightx = 0.0;
                v17.insets = new Insets(0, v5, 0, v5);
                v19.add((Component)v14, v17);
                v17.gridx = 2;
                v17.insets = new Insets(0, 0, 0, 0);
                v19.add((Component)v15, v17);
                Frame v20 = JOptionPane.getFrameForComponent(v4);
                final JDialog v21 = new JDialog(v20, true);
                v14.addActionListener(new ActionListener(){

                    public void actionPerformed(ActionEvent param1) {
                        RuntimeIntelligence.this.logger.fine("Sending error report");
                        param3.overridden = true;
                        v21.dispose();
                    }
                });
                v15.addActionListener(new ActionListener(){

                    public void actionPerformed(ActionEvent param1) {
                        param3.overridden = false;
                        v21.dispose();
                    }
                });
                v13.addActionListener(new ActionListener(){

                    public void actionPerformed(ActionEvent param1) {
                        RuntimeIntelligence.this.showErrorDialog(v21, v42, v6, param3);
                    }
                });
                String v22 = param3.name;
                if (v22 == null && (v22 = v20 == null ? null : v20.getTitle()) == null) {
                    v22 = "Error";
                }
                v21.setTitle(v22);
                v21.add((Component)v16, "North");
                v21.add((Component)v18, "Center");
                v21.add((Component)v19, "South");
                v21.setDefaultCloseOperation(2);
                v21.getRootPane().setDefaultButton(v15);
                v21.pack();
                v21.pack();
                v21.setLocationRelativeTo(v4);
                v15.requestFocusInWindow();
                v21.setVisible(true);
            }
        };
        try {
            if (SwingUtilities.isEventDispatchThread()) {
                v5.run();
                return true;
            }
            SwingUtilities.invokeAndWait(v5);
            return true;
        }
        catch (ThreadDeath v7) {
            throw v7;
        }
        catch (Throwable v6) {
            this.logger.severe(v6.getMessage());
            return true;
        }
    }

    public String computeIdentifier() {
        Preferences v1 = Preferences.userRoot().node("PAAPI_UNIQUE");
        return v1.get("uniqueID", null);
    }

    public boolean acceptIdentifier(String param1) {
        Preferences v2 = Preferences.userRoot().node("PAAPI_UNIQUE");
        v2.put("uniqueID", param1);
        return false;
    }

    private final void showErrorDialog(JDialog param1, Font param2, MatteBorder param3, final LabeledValue param4) {
        int v5 = param2.getSize();
        DetailTextArea v6 = new DetailTextArea("To help us determine the cause of this error, please describe what you were doing when the error occurred. You may also provide your e-mail address if you wish to receive updates about this issue.");
        v6.setFont(param2);
        v6.setColumns(32);
        final JTextField v7 = new JTextField(32);
        final JTextArea v8 = new JTextArea(10, 32);
        v8.setLineWrap(true);
        v8.setWrapStyleWord(true);
        JButton v9 = new JButton("Close");
        JPanel v10 = new JPanel(new GridBagLayout());
        v10.setBorder(BorderFactory.createCompoundBorder(param3, BorderFactory.createEmptyBorder(v5, v5, v5, v5)));
        GridBagConstraints v11 = new GridBagConstraints();
        v11.weightx = 1.0;
        v11.fill = 2;
        v10.add((Component)v6, v11);
        JPanel v12 = new JPanel(new GridBagLayout());
        v12.setBorder(BorderFactory.createCompoundBorder(param3, BorderFactory.createEmptyBorder(v5, v5, v5, v5)));
        v11 = new GridBagConstraints();
        v11.fill = 1;
        v11.gridwidth = 2;
        v11.weightx = 1.0;
        v11.weighty = 1.0;
        v12.add((Component)new JScrollPane(v8, 22, 31), v11);
        v11 = new GridBagConstraints();
        v11.gridy = 1;
        v11.anchor = 13;
        v11.insets = new Insets(v5, 0, 0, 0);
        v12.add((Component)new JLabel("E-mail:"), v11);
        v11.fill = 2;
        v11.insets = new Insets(v5, v5, 0, 0);
        v11.gridx = 1;
        v12.add((Component)v7, v11);
        JPanel v13 = new JPanel(new GridBagLayout());
        v13.setBorder(BorderFactory.createEmptyBorder(v5, v5, v5, v5));
        v11 = new GridBagConstraints();
        v11.weightx = 1.0;
        v11.anchor = 13;
        v13.add((Component)v9, v11);
        final JDialog v14 = new JDialog((Dialog)param1, true);
        v9.addActionListener(new ActionListener(){

            public void actionPerformed(ActionEvent param1) {
                param4.key = v8.getText();
                param4.displayName = v7.getText();
                v14.dispose();
            }
        });
        v14.setTitle("Error Report Details");
        v14.add((Component)v10, "North");
        v14.add((Component)v12, "Center");
        v14.add((Component)v13, "South");
        v14.setDefaultCloseOperation(0);
        v14.addWindowListener(new WindowAdapter(){

            public void windowClosing(WindowEvent param1) {
                super.windowClosing(param1);
                param4.key = v8.getText();
                param4.displayName = v7.getText();
                v14.dispose();
            }
        });
        v14.pack();
        v14.pack();
        v14.setLocationRelativeTo(param1);
        v8.setText(param4.key);
        v7.setText(param4.displayName);
        v8.requestFocusInWindow();
        v14.setVisible(true);
    }

    private static class DetailTextArea
    extends JTextArea {
        public DetailTextArea(String param1) {
            super(param1);
            this.setBackground(UIManager.getColor("Panel.background"));
            this.setEditable(false);
            this.setLineWrap(true);
            this.setWrapStyleWord(true);
            this.setHighlighter(null);
            this.setBorder(BorderFactory.createEmptyBorder());
        }
    }
}
