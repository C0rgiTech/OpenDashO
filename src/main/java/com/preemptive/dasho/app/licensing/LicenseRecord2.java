package com.preemptive.dasho.app.licensing;

public class LicenseRecord2 {
    public final String licenseKey;
    public final long issuedAt;
    public final long expiresAt;
    public final long checkedAt;
    public final String licensee;

    public LicenseRecord2(String param1, long param2, long param4, long param6, String param8) {
        this.licenseKey = param1;
        this.issuedAt = param2;
        this.expiresAt = param4;
        this.checkedAt = param6;
        this.licensee = param8;
    }
}
