package com.preemptive.dasho.support.crypto;

import com.preemptive.dasho.app.SupportKitLoader;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class Md5Hasher {
    private static final String SALT;
    private static final byte[] EMPTY_DIGEST;
    private final MessageDigest messageDigest;

    public Md5Hasher() {
        MessageDigest v1 = null;
        try {
            v1 = MessageDigest.getInstance("MD5");
        }
        catch (NoSuchAlgorithmException v2) {
            SupportKitLoader.getSupportKit().getService().severe(v2.toString());
        }
        this.messageDigest = v1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public byte[] hash(String param1) {
        if (param1 == null) return EMPTY_DIGEST;
        if (param1.length() == 0) {
            return EMPTY_DIGEST;
        }
        byte[] v2 = param1.getBytes();
        if (this.messageDigest == null) {
            return v2;
        }
        MessageDigest v3 = this.messageDigest;
        synchronized (v3) {
            this.messageDigest.reset();
            this.messageDigest.update(v2, 0, v2.length);
            return this.messageDigest.digest();
        }
    }

    static {
        EMPTY_DIGEST = new byte[0];
        SALT = "MD5";
    }
}
