package com.preemptive.dasho.support.validation;

import java.io.IOException;

import com.preemptive.dasho.support.io.DashoInstallation;
import com.preemptive.dasho.app.licensing.License;
import com.preemptive.dasho.app.licensing.LicenseManager2;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.exception.DashOError;
import java.io.File;
import java.nio.file.Files;

public class LegacyFeatureChecker {
    private final ProjectConfig project;
    private final LogPrintStream logStream;

    public LegacyFeatureChecker(ProjectConfig param1, LogPrintStream param2) {
        this.project = param1;
        this.logStream = param2;
    }

    public void checkLegacyFeatures() {
        if (this.project.isAppletProject()) {
            throw new DashOError("PreEmptive Analytics features have been removed from PreEmptive Protection DashO. Opening your project file in the GUI and saving it will strip removed features from your project file.");
        }
        LegacyFeatureChecker.reportLicenseState(this.logStream);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void reportLicenseState(LogPrintStream param0) {
        File v2;
        License v1 = License.getInstance();
        if (v1 != null && v1.getModified()) {
            return;
        }
        try {
            v2 = LicenseManager2.getLicenseDirectory();
            if (v2 == null) {
                return;
            }
        }
        catch (Exception exception) {
            return;
        }
        {
            File v3 = DashoInstallation.getInstance().getHomeDirectory();
            try {
                if (!Files.isSameFile(v2.getParentFile().toPath(), v3.toPath())) return;
            }
            catch (Exception v4) {
                return;
            }
            param0.printMessage(new UnsupportedFormatException("DashO's license file is in DashO's install directory. This capability is deprecated and will stop working in a future major release of DashO. Please contact PreEmptive Solutions for a Floating license."));
            return;
        }
    }
}
