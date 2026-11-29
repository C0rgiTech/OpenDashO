package com.preemptive.dasho;

import com.preemptive.dasho.License;
import java.util.Calendar;
import java.util.Date;

public abstract class ProductInfo {
    private static final Date EVALUATION_CUTOFF_DATE;

    public abstract String getDisplayName();

    public String getProductNameForDisplay() {
        return this.getProductName();
    }

    public abstract String getProductName();

    public abstract String getShortName();

    public int getMaxJavaVersion() {
        return 16;
    }

    public String getVersion() {
        return "12.9.0";
    }

    public int getMajorVersion() {
        return 12;
    }

    public int getMinorVersion() {
        return 9;
    }

    public int getBuildNumber() {
        return 12583;
    }

    public int getPatchVersion() {
        return 0;
    }

    public String getVersionWithBuild() {
        return "12.9.0 (12583)";
    }

    public String getFullVersionNumber() {
        return "12.9.0+12583";
    }

    public abstract String getEdition();

    public boolean isEvaluationLicense() {
        License v1 = License.getInstance();
        return v1 == null || v1.evaluation;
    }

    public abstract boolean isConsoleMode();

    public boolean isBuildExpired() {
        Calendar v1 = Calendar.getInstance();
        v1.set(11, 0);
        v1.set(13, 0);
        v1.set(12, 0);
        v1.set(14, 0);
        return v1.getTime().after(EVALUATION_CUTOFF_DATE);
    }

    public int getReleaseYear() {
        return 2026;
    }

    public String getProductKey() {
        return "199B01BD-F7C1-4A54-83C4-96734E9BA531";
    }

    public String getApplicationIdForLicense() {
        return this.getApplicationId(this.isEvaluationLicense());
    }

    public abstract String getApplicationId(boolean var1);

    public String getMainClassNameForLicense() {
        return this.getMainClassName(this.isEvaluationLicense());
    }

    public abstract String getMainClassName(boolean var1);

    static {
        Calendar v0 = Calendar.getInstance();
        v0.clear();
        v0.set(2026, 9, 2);
        v0.add(5, 270);
        EVALUATION_CUTOFF_DATE = v0.getTime();
    }
}

