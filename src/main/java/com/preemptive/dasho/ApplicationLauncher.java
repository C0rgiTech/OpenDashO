package com.preemptive.dasho;

import com.preemptive.dasho.CurrentDateProvider;
import com.preemptive.dasho.HttpRequestBuilder;
import com.preemptive.dasho.LicenseManager;
import com.preemptive.dasho.LicenseVerifier;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.PlatformUtils;
import com.preemptive.dasho.ProductInfo;
import com.preemptive.dasho.StacklessException;

public final class ApplicationLauncher {
    public static boolean runCheck(ProductInfo param0, LogPrintStream param1, CurrentDateProvider param2, boolean param3) throws StacklessException {
        return ApplicationLauncher.createChecker(param0, param1, param2).validateLicense(param3);
    }

    public static LicenseManager createChecker(ProductInfo param0, LogPrintStream param1, CurrentDateProvider param2) {
        return new LicenseManager(param0, param1, new HttpRequestBuilder(param0), PlatformUtils.getInstance(), new LicenseVerifier(), param2);
    }
}

