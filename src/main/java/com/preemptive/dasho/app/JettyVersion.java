package com.preemptive.dasho.app;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import java.io.InputStream;
import java.time.Instant;
import java.util.Properties;

public class JettyVersion {
    private static final Logger version;
    public static final String buildNumber;
    public static final String gitHash;
    public static final boolean timestamp;
    public static final String versionText;
    public static final String buildPropertiesPath;
    private static final Properties productName;

   private static String substituteProperty(String param0) {
      try {
         long v1 = Long.parseLong(param0);
         return Instant.ofEpochMilli(v1).toString();
      } catch (NumberFormatException var4) {
         version.fatal(var4);
         return "unknown";
      }
   }

    static {
        version = ResourceLoader.getLogger(JettyVersion.class);
        productName = new Properties();
        try (InputStream v0 = JettyVersion.class.getResourceAsStream("/org/eclipse/jetty/version/build.properties")) {
            JettyVersion.productName.load(v0);
        }
        catch (Exception exception) {
            JettyVersion.version.fatal(exception);
        }
        String v6 = JettyVersion.productName.getProperty("buildNumber", "unknown");
        if (v6.startsWith("${")) {
            v6 = "unknown";
        }
        versionText = v6;
        System.setProperty("jetty.git.hash", JettyVersion.versionText);
        buildPropertiesPath = JettyVersion.substituteProperty(JettyVersion.productName.getProperty("timestamp", "unknown"));
        Package v1 = JettyVersion.class.getPackage();
        buildNumber = v1 != null && "Eclipse Jetty Project".equals(v1.getImplementationVendor()) && v1.getImplementationVersion() != null ? v1.getImplementationVersion() : System.getProperty("jetty.version", JettyVersion.productName.getProperty("version", "9.4.z-SNAPSHOT"));
        gitHash = "<a href=\"https://eclipse.org/jetty\">Powered by Jetty:// " + JettyVersion.buildNumber + "</a>";
        timestamp = !JettyVersion.buildNumber.matches("^.*\\.(RC|M)[0-9]+$");
    }
}
