package com.preemptive.dasho.app;

import com.preemptive.dasho.support.time.CurrentDateProvider;
import com.preemptive.dasho.support.http.HttpRequestBuilder;
import com.preemptive.dasho.app.licensing.LicenseManager;
import com.preemptive.dasho.app.licensing.LicenseVerifier;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.bytecode.analysis.StacklessException;

public final class ApplicationLauncher {
    public static boolean runCheck(ProductInfo param0, LogPrintStream param1, CurrentDateProvider param2, boolean param3) throws StacklessException {
        return ApplicationLauncher.createChecker(param0, param1, param2).validateLicense(param3);
    }

    public static LicenseManager createChecker(ProductInfo param0, LogPrintStream param1, CurrentDateProvider param2) {
        return new LicenseManager(param0, param1, new HttpRequestBuilder(param0), PlatformUtils.getInstance(), new LicenseVerifier(), param2);
    }
}
