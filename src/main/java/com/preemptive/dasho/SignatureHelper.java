package com.preemptive.dasho;

import com.preemptive.dasho.AESEngine;
import com.preemptive.dasho.AesDecrypter;
import com.preemptive.dasho.ByteArrayHolder;
import com.preemptive.dasho.ByteArraySlice;
import com.preemptive.dasho.CbcBlockCipher;
import com.preemptive.dasho.Pkcs7Padding;
import java.io.ByteArrayInputStream;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

public final class SignatureHelper {
    private static final String messageDigest = "SHA-256";
    private static final String signature = "SHA1withRSA";
    private static final String secureRandom = "X.509";
    private static final String certificateFactory = "SHA1PRNG";

    public static byte[] sign(boolean param0, byte[] param1, byte[] param2, byte[] param3) throws GeneralSecurityException {
        try {
            AesDecrypter v4 = new AesDecrypter(new CbcBlockCipher(new AESEngine()), new Pkcs7Padding());
            v4.init(param0, new ByteArraySlice(new ByteArrayHolder(param1), param2));
            byte[] v5 = new byte[v4.getBlockSize(param3.length)];
            int v6 = v4.processBytes(param3, 0, param3.length, v5, 0);
            v6 += v4.doFinal(v5, v6);
            return SignatureHelper.hashWithKey(v5, v6);
        }
        catch (RuntimeException v4) {
            throw v4;
        }
        catch (Exception v4) {
            throw new GeneralSecurityException(v4);
        }
    }

    public static byte[] hmac(byte[] param0, int param1) throws GeneralSecurityException {
        MessageDigest v2 = MessageDigest.getInstance("SHA-256");
        for (int v3 = 0; v3 < param1; ++v3) {
            v2.reset();
            param0 = v2.digest(param0);
        }
        return param0;
    }

    public static boolean verify(byte[] param0, byte[] param1, byte[] param2) throws GeneralSecurityException {
        X509Certificate v3 = (X509Certificate)CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(param0));
        Signature v4 = Signature.getInstance(v3.getSigAlgName());
        v4.initVerify(v3);
        v4.update(param1);
        return v4.verify(param2);
    }

    public static byte[] hashWithKey(byte[] param0, int param1) {
        int v2 = param0.length;
        if (v2 < param1) {
            throw new RuntimeException(param1 + " > " + v2);
        }
        if (v2 == param1) {
            return param0;
        }
        byte[] v3 = new byte[param1];
        System.arraycopy(param0, 0, v3, 0, param1);
        return v3;
    }
}

