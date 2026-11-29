package com.preemptive.dasho.app.licensing;

import com.preemptive.dasho.support.http.ContentTypeHolder;
import com.preemptive.dasho.support.time.CurrentDateProvider;
import com.preemptive.dasho.support.http.HttpRequestBuilder;
import com.preemptive.dasho.support.logging.InvalidInputException;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.http.ParsedHttpResponse;
import com.preemptive.dasho.app.Platform;
import com.preemptive.dasho.bytecode.analysis.StacklessException;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import java.net.ProtocolException;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;

public class ActivationServerClient {
    private final HttpRequestBuilder logger;
    private final Platform retryTimeoutMillis;
    private final LogPrintStream maintenanceTimeoutMillis;
    private final CurrentDateProvider connectTimeoutMillis;
    private Integer baseUrl;
    private Integer lastError;

    public ActivationServerClient(HttpRequestBuilder param1, Platform param2, LogPrintStream param3, CurrentDateProvider param4) {
        this.logger = param1;
        this.retryTimeoutMillis = param2;
        this.maintenanceTimeoutMillis = param3;
        this.connectTimeoutMillis = param4;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public ContentTypeHolder activate(String param1, String param2, @Nullable Map<String, String> param3, String param4, LicenseManager.UpdateStatus param5) throws StacklessException {
        long v6 = this.connectTimeoutMillis.now().getTime();
        StacklessException v8 = null;
        boolean v9 = false;
        while (true) {
            UnsupportedFormatException unsupportedFormatException;
            StacklessException v112;
            block12: {
                try {
                    while (true) {
                        ContentTypeHolder v10 = this.checkLicense(param1, param2, param3, param4);
                        if (v10.mediaTypeFlags != 503) return v10;
                        if (v10.mediaType.getHeader("X-PREEMPTIVE-ARS") == null) return v10;
                        if (param5 != LicenseManager.UpdateStatus.EXCEPTION_AND_MAINTENANCE) {
                            v8 = new StacklessException("The activation server is currently under maintenance. Please try again later.");
                            throw v8;
                        }
                        if (!this.shouldRetry(v6)) {
                            v8 = new StacklessException("The request for the server timed out while waiting for maintenance to complete.");
                            throw v8;
                        }
                        if (!v9) {
                            UnsupportedFormatException unsupportedFormatException2;
                            unsupportedFormatException2 = new UnsupportedFormatException(String.format("The activation server is currently under maintenance. DashO will retry every %d second(s) for the next %d minute(s).", this.getTimeoutSeconds(), this.getRetryCount()));
                            this.maintenanceTimeoutMillis.printMessage(unsupportedFormatException2);
                            v9 = true;
                        }
                        if (v10.mediaTypeName != null) {
                            InvalidInputException invalidInputException;
                            invalidInputException = new InvalidInputException("Server Maintenance Message: " + v10.mediaTypeName);
                            this.maintenanceTimeoutMillis.printMessage(invalidInputException);
                        }
                        this.reset();
                    }
                }
                catch (StacklessException v114) {
                    v112 = v114;
                    if (param5 != LicenseManager.UpdateStatus.NEVER) break block12;
                    throw v114;
                }
            }
            if (v8 != null) {
                throw v112;
            }
            v8 = v112;
            String v12 = v112.getMessage();
            if (v12.startsWith(param4)) {
                v12 = v12.substring(param4.length());
            }
            unsupportedFormatException = new UnsupportedFormatException("Error communicating with the activation server (will try again in 30 seconds): " + v12);
            this.maintenanceTimeoutMillis.printMessage(unsupportedFormatException);
            this.initialize();
        }
    }

    private final ContentTypeHolder checkLicense(String param1, String param2, @Nullable Map<String, String> param3, String param4) throws StacklessException {
        StacklessException stacklessException;
        ContentTypeHolder v6222222;
        ParsedHttpResponse v5;
        try {
            v5 = this.logger.buildRequest(param1, param2, param3);
        }
        catch (Exception v9) {
            throw new StacklessException(param4 + "Error trying to contact licensing server", v9);
        }
        v6222222 = new ContentTypeHolder();
        try {
            v6222222.mediaType = v5;
            v6222222.mediaTypeFlags = v5.getStatus();
            if (v6222222.mediaTypeFlags != 200 && v6222222.mediaTypeFlags != 503) {
                return v6222222;
            }
        }
        catch (ProtocolException v7) {
            stacklessException = new StacklessException(param4 + "Unable to interpret response", v7);
            throw stacklessException;
        }
        try {
            v6222222.mediaTypeName = v5.getContent();
            return v6222222;
        }
        catch (ProtocolException v7) {
            throw new StacklessException(param4 + "Unable to interpret content", v7);
        }
    }

    public int getRetryCount() {
        if (this.baseUrl != null) {
            return this.baseUrl;
        }
        this.baseUrl = this.parseStatus("DASHO_MAINTENANCE_RETRY_TIMEOUT", "minutes");
        return this.baseUrl;
    }

    public int getTimeoutSeconds() {
        if (this.lastError != null) {
            return this.lastError;
        }
        this.lastError = this.parseStatus("DASHO_MAINTENANCE_RETRY_DELAY", "seconds");
        return this.lastError;
    }

    public boolean shouldRetry(long param1) {
        long v3 = param1 + TimeUnit.MINUTES.toMillis(this.getRetryCount());
        if (v3 <= this.connectTimeoutMillis.now().getTime()) return false;
        return true;
    }

    public void reset() {
        try {
            TimeUnit.SECONDS.sleep(this.getTimeoutSeconds());
        }
        catch (InterruptedException interruptedException) {}
    }

    public void initialize() {
        try {
            TimeUnit.SECONDS.sleep(this.logger.getTimeout());
        }
        catch (InterruptedException interruptedException) {}
    }

    private final int parseStatus(String param1, String param2) {
        String v3 = this.retryTimeoutMillis.getLibraryName(param1);
        if (v3 == null) return 30;
        try {
            int v4 = Integer.parseInt(v3);
            if (v4 >= 0) {
                return v4;
            }
            this.maintenanceTimeoutMillis.printMessage(new UnsupportedFormatException(String.format("Invalid setting for %s: %s is not a positive number. Using 30 %s.", param1, v3, param2)));
            return 30;
        }
        catch (NumberFormatException numberFormatException) {
            this.maintenanceTimeoutMillis.printMessage(new UnsupportedFormatException(String.format("Invalid setting for %s: %s. Using 30 %s.", param1, v3, param2)));
            return 30;
        }
    }
}
