package com.preemptive.dasho;

import com.preemptive.dasho.LicenseKeyDeriver;
import com.preemptive.dasho.LicenseResponseDecoder;
import com.preemptive.dasho.StacklessException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class LicenseFileDecoder {
    public static String decode(byte[] param0) throws StacklessException {
        StacklessException stacklessException;
        byte[] v9;
        if (param0.length < 40) {
            return null;
        }
        ByteBuffer v1 = ByteBuffer.wrap(param0);
        int v2 = v1.getInt();
        if (v2 != 1145261900) {
            return null;
        }
        int v3 = v1.getInt();
        if (v3 != 1) {
            throw new StacklessException("Unsupported license format version: " + v3 + " (this version supports v1 only)");
        }
        int v4 = param0.length - 8 - 32;
        if (v4 <= 0) {
            throw new StacklessException("License file is truncated (invalid v1 format)");
        }
        byte[] v5 = new byte[v4];
        byte[] v6 = new byte[32];
        v1.get(v5);
        v1.get(v6);
        byte[] v7 = new byte[8 + v4];
        ByteBuffer v8 = ByteBuffer.wrap(v7);
        v8.putInt(1145261900);
        v8.putInt(1);
        v8.put(v5);
        try {
            v9 = LicenseFileDecoder.decrypt(v7);
        }
        catch (Exception v10) {
            throw new StacklessException("Failed to verify license authentication: " + v10.getMessage(), v10);
        }
        if (!LicenseFileDecoder.verifyChecksum(v6, v9)) {
            throw new StacklessException("License file failed authentication check - file may be corrupted or tampered with");
        }
        try {
            return LicenseResponseDecoder.decode(v5);
        }
        catch (Exception v10) {
            stacklessException = new StacklessException("Failed to decrypt license file: " + v10.getMessage(), v10);
        }
        throw stacklessException;
    }

    private static byte[] decrypt(byte[] param0) throws Exception {
        try {
            String v1 = LicenseFileDecoder.getAlgorithm();
            byte[] v2 = Base64.getDecoder().decode(v1);
            Mac v3 = Mac.getInstance("HmacSHA256");
            v3.init(new SecretKeySpec(v2, 0, v2.length, "HmacSHA256"));
            return v3.doFinal(param0);
        }
        catch (InvalidKeyException v1) {
            throw new IllegalStateException("Invalid HMAC key", v1);
        }
        catch (NoSuchAlgorithmException v1) {
            throw new IllegalStateException("HmacSHA256 algorithm not available", v1);
        }
    }

    private static String getAlgorithm() throws Exception {
        IllegalStateException illegalStateException;
        try {
            SecretKeySpec secretKeySpec;
            String v0 = LicenseKeyDeriver.getCachedKey();
            byte[] v1 = Base64.getDecoder().decode(v0);
            Mac v2 = Mac.getInstance("HmacSHA256");
            secretKeySpec = new SecretKeySpec(v1, 0, v1.length, "HmacSHA256");
            v2.init(secretKeySpec);
            byte[] v3 = v2.doFinal("DashO-License-HMAC-Key".getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(v3);
        }
        catch (InvalidKeyException v0) {
            throw new IllegalStateException("Invalid key for HKDF", v0);
        }
        catch (NoSuchAlgorithmException v0) {
            illegalStateException = new IllegalStateException("HmacSHA256 algorithm not available", v0);
        }
        
        throw illegalStateException;
    }

    private static boolean verifyChecksum(byte[] param0, byte[] param1) {
        if (param0.length != param1.length) {
            return false;
        }
        int v2 = 0;
        for (int v3 = 0; v3 < param0.length; v2 |= param0[v3] ^ param1[v3], ++v3) {
        }
        if (v2 != 0) return false;
        return true;
    }
}

