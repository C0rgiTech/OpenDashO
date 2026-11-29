package com.preemptive.dasho.support.crypto;

import java.security.Key;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public final class AesCipherHelper {
    private final Cipher decryptCipher;
    private final Cipher encryptCipher;
    private static final byte[] key = new byte[]{57, 34, -56, 17, -85, -100, -13, -126};

    public AesCipherHelper(String param1) {
        try {
            SecretKeyFactory v2 = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            PBEKeySpec v3 = new PBEKeySpec(param1.toCharArray(), key, 19, 256);
            SecretKey v4 = v2.generateSecret(v3);
            SecretKeySpec v5 = new SecretKeySpec(v4.getEncoded(), "AES");
            this.decryptCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            this.encryptCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            IvParameterSpec v6 = new IvParameterSpec(new byte[16]);
            this.decryptCipher.init(1, (Key)v5, v6);
            this.encryptCipher.init(2, (Key)v5, v6);
            return;
        }
        catch (RuntimeException v2) {
            throw v2;
        }
        catch (Exception v2) {
            throw new RuntimeException(v2);
        }
    }

    public final byte[] decrypt(byte[] param1) {
        byte[] byArray;
        try {
            byArray = this.decryptCipher.doFinal(param1);
        }
        catch (Exception v2) {
            v2.printStackTrace();
            return null;
        }
        return byArray;
    }

    public final byte[] encrypt(byte[] param1) throws Exception {
        return this.encryptCipher.doFinal(param1);
    }

    public static int getKeyLength() {
        return 16;
    }
}
