package com.preemptive.dasho.app.licensing;

import com.preemptive.dasho.app.analytics.AnalyticsEventSender;
import com.preemptive.dasho.app.ApplicationLauncher;
import com.preemptive.dasho.app.CommandLineArguments2;
import com.preemptive.dasho.support.time.CurrentDateProvider;
import com.preemptive.dasho.support.io.DashoInstallation;
import com.preemptive.dasho.support.io.FileAccessFactory;
import com.preemptive.dasho.gui.controls.JavaCompatibilityChecker;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.app.OptionSpecification;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.bytecode.analysis.StacklessException;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.dasho.app.UserPreferences;
import javax.annotation.Nullable;

public abstract class LicenseOption<T extends CommandLineArguments2> {
    public ProductInfo productInfo;
    public LogPrintStream licenseString;
    public CurrentDateProvider email;

    public LicenseOption(ProductInfo param1, LogPrintStream param2) {
        this.productInfo = param1;
        this.licenseString = param2;
        this.email = new CurrentDateProvider();
        if (DashoInstallation.getInstance() == null) {
            DashoInstallation.copyFrom(new DashoInstallation(PlatformUtils.getInstance(), System.getProperties(), param1, new FileAccessFactory()));
        }
    }

    public abstract String getDescription();

    @NonNull
    public abstract T parseArguments(String ... var1);

    public abstract int getArgumentCount(T var1);

    @Nullable
    public abstract Integer readIntegerOption(T var1);

    public abstract boolean handleVersionRequest(T var1);

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public int handleArguments(String ... param1) {
        JavaCompatibilityChecker.reportUnsupported(false);
        T v2 = this.parseArguments(param1);
        Integer v3 = this.readIntegerOption(v2);
        if (v3 != null) {
            JavaCompatibilityChecker.checkVersion(this.licenseString);
            return v3;
        }
        AnalyticsEventSender.setCompanyId(this.productInfo.getProductKey());
        AnalyticsEventSender.setChannelId(this.productInfo.getApplicationIdForLicense());
        AnalyticsEventSender.setApplicationId(this.productInfo.getMainClassNameForLicense());
        AnalyticsEventSender.setEndpoint(this.productInfo.getVersionWithBuild());
        try {
            if (!ApplicationLauncher.runCheck(this.productInfo, this.licenseString, this.email, v2.isPrintStackTraces())) {
                this.licenseString.println(String.format("You must activate PreEmptive Protection DashO using the GUI or use alternative means to provide a license to run %s. See the User Guide for details.", new Object[]{this.getDescription()}));
                this.handleVersionRequest(v2);
                JavaCompatibilityChecker.checkVersion(this.licenseString);
                return 1;
            }
        }
        catch (StacklessException v4) {
            this.licenseString.printException(v4);
            if (v2.isPrintStackTraces()) {
                this.handleVersionRequest(v2);
            } else {
                this.printUsage();
            }
            JavaCompatibilityChecker.checkVersion(this.licenseString);
            return 1;
        }
        if (this.handleVersionRequest(v2)) {
            JavaCompatibilityChecker.checkVersion(this.licenseString);
            return 0;
        }
        AnalyticsEventSender.setChannelId(this.productInfo.getApplicationIdForLicense());
        AnalyticsEventSender.setApplicationId(this.productInfo.getMainClassNameForLicense());
        AnalyticsEventSender.setOfflineEndpoint(License.getInstance().getLicenseId());
        boolean v0 = this.productInfo.isEvaluationLicense() || UserPreferences.applyTelemetryOptOut(this.licenseString);
        AnalyticsEventSender.setEnabled(v0);
        AnalyticsEventSender.shutdown();
        int v5 = 1;
        try {
            AnalyticsEventSender.flushQueue();
            JavaCompatibilityChecker.checkVersion(this.licenseString);
            License v6 = License.getInstance();
            if (!v6.isExpired()) {
                this.licenseString.printException(new StacklessException(v6.getCustomMessage()));
                this.printUsage();
                return 1;
            }
            if (v6.isSupportValid(this.email)) {
                this.licenseString.printMessage(new UnsupportedFormatException(v6.getExpirationMessage(this.email)));
            }
            v5 = this.getArgumentCount(v2);
        }
        finally {
            AnalyticsEventSender.refreshOptIn();
        }
        return v5;
    }

    public static OptionSpecification createTask() {
        return new OptionSpecification("--license", 1, "Specify a DashO license"){

            @Override
            public String getValueLabel(int param1) {
                return "licenseString {LicenseKey[:e-mail]}";
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                if (param2 == null) {
                    return false;
                }
                LicenseOption.setLicense(param2);
                return true;
            }
        };
    }

    private final void printUsage() {
        License v1 = License.getInstance();
        if (v1 == null) {
            return;
        }
        StringBuilder v2 = new StringBuilder(v1.getLicenseKey());
        if (!v1.getDirty()) {
            v2.append(" (from ");
            if (v1.getModified()) {
                v2.append("environment)");
            } else {
                v2.append("file)");
            }
        }
        this.licenseString.println("Licensed to: " + v1.getKeyId());
        this.licenseString.println(v1.getLicenseDescription() + ": " + v2);
        String v3 = StringUtils.reverse(v1.getLicensee());
        if (v3 != null) {
            this.licenseString.println(v3);
        }
        this.licenseString.println(v1.getUsageStatement(false));
        this.licenseString.println();
        this.licenseString.flush();
    }

    public static void setLicense(@NonNull String param0) {
        AnalyticsEventSender.setOfflineEndpoint(License.parsePair(param0).getLeft());
        System.setProperty("DASHO_LICENSE", param0);
    }
}
