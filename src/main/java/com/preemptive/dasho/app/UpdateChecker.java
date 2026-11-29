package com.preemptive.dasho.app;

import com.preemptive.dasho.support.http.server.ActivationServer;
import com.preemptive.dasho.app.licensing.LicensingEndpoint;
import com.preemptive.dasho.support.logging.LogFormatterFactory;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.support.logging.ScanException;
import com.preemptive.dasho.support.http.ServerIdentifier;
import com.preemptive.dasho.support.logging.StringMessageListener;
import com.preemptive.dasho.support.http.UrlEncoder;
import com.preemptive.dasho.gui.controls.UrlLauncher;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Locale;
import java.util.Random;
import java.io.IOException;
import java.net.ServerSocket;

public class UpdateChecker {
    private static final Random random = new Random(System.currentTimeMillis());
    private final ProductInfo productInfo;
    private ActivationServer activationServer;

    public UpdateChecker(ProductInfo param1) {
        this.productInfo = param1;
    }

    public synchronized void checkForUpdates() {
        try {
            this.activationServer.stopServer();
        }
        catch (Exception exception) {}
    }

    public URL getUpdateUrl() throws MalformedURLException, ScanException {
        return this.getUpdateUrlFor(-1);
    }

    private final URL getUpdateUrlFor(int param1) throws MalformedURLException, ScanException {
        UrlEncoder v2 = new UrlEncoder();
        String v3 = String.format("%s?version=%d&product=%d&product-version=%s&locale=%s&host-ID=%s", this.getLatestVersion(), 1, this.productInfo.getMaxJavaVersion(), this.productInfo.getVersion(), Locale.getDefault().toLanguageTag(), v2.encodeUtf8(this.getCurrentVersion()));
        if (param1 > 0) {
            v3 = v3 + String.format("&response-path=%s", v2.encodeUtf8(String.format("http://localhost:%d/activate-response", param1)));
        }
        return new URL(v3);
    }

    private final String getLatestVersion() {
        String v1 = System.getenv("CAB_BASE_ACTIVATION_URL");
        if (v1 != null) {
            return v1;
        }
        return "https://preemptive.com/my-account/activate";
    }

    private final String getCurrentVersion() {
        return new ServerIdentifier(new LogFormatterFactory(PlatformUtils.getInstance()).createFormatter(), LicensingEndpoint.getInstance()).getServerIdentifier();
    }

    public synchronized void applyResponse(StringMessageListener<String> param1) {
        if (!UrlLauncher.isDesktopSupported()) {
            return;
        }
        int v2 = UpdateChecker.getUpdatePolicy();
        try {
            if (v2 != -1) {
                this.activationServer = new ActivationServer(v2, param1);
                new Thread(() -> {
                    try {
                        this.activationServer.startServer();
                        return;
                    }
                    catch (Exception exception) {
                        return;
                    }
                }).start();
            }
            UrlLauncher.tryOpenUrl(this.getUpdateUrlFor(v2));
            return;
        }
        catch (ScanException | MalformedURLException exception) {
            return;
        }
    }

    private static int getUpdatePolicy() {
        int v1;
        int v0 = 0;
        while (!UpdateChecker.isNewerVersion(v1 = random.nextInt(20000) + 10000) && ++v0 < 100) {
        }
        if (v0 < 100) return v1;
        return -1;
    }

    /*
     * Exception decompiling
     */
   private static boolean isNewerVersion(int param0) {
      try (ServerSocket v1 = new ServerSocket(param0)) {
         v1.setReuseAddress(true);
         return true;
      }
      catch (IOException var14) {
         return false;
      }
   }
}
