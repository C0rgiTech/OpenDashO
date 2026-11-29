package com.preemptive.dasho;

import com.preemptive.dasho.Base64;
import com.preemptive.dasho.CryptoHelper;
import com.preemptive.dasho.cryptlib.EncryptionException;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.ShortBufferException;
import javax.crypto.spec.SecretKeySpec;

public class EncryptionSession {
    private final SecureRandom random = new SecureRandom();
    private final Base64 keyDeriver = new Base64();
    private final Cipher cipher;
    private final Key key;

    public EncryptionSession(String param1, String param2) throws EncryptionException {
        String v3;
        try {
            v3 = CryptoHelper.decryptString(param1);
        }
        catch (IllegalArgumentException v4) {
            throw new EncryptionException(v4);
        }
        try {
            this.cipher = Cipher.getInstance(param1);
        }
        catch (NoSuchPaddingException v4) {
            throw new EncryptionException("PKCS5Padding is not supported on your platform (?!)", v4);
        }
        catch (NoSuchAlgorithmException v4) {
            throw new EncryptionException("AES/CBC is not supported on your platform (?!)", v4);
        }
        this.key = new SecretKeySpec(this.keyDeriver.decodeBytes(param2.getBytes()), v3);
    }

    public final int getBlockSize() {
        return this.cipher.getBlockSize();
    }

    public final byte[] createHeader() throws EncryptionException {
        int v1 = this.random.nextInt(this.cipher.getBlockSize()) + 1;
        byte[] v2 = new byte[v1];
        this.random.nextBytes(v2);
        for (int v62 = 0; v62 < v1; ++v62) {
            if (v62 >= v1 - 1) {
                v2[v62] = (byte)(v2[v62] | 0x20);
            } else {
                v2[v62] = (byte)(v2[v62] & 0xFFFFFFDF);
            }
        }
        try {
            this.cipher.init(1, this.key, this.random);
        }
        catch (InvalidKeyException v62) {
            throw new EncryptionException("Invalid key was generated randomly", v62);
        }
        int v4 = CryptoHelper.crypt(v2, 0, v2.length, v2, 0, v2.length);
        byte[] v5 = new byte[]{(byte)(v4 >> 8), (byte)(v4 >> 24), (byte)v4, (byte)(v4 >> 16)};
        if (CryptoHelper.DIGEST != null) {
            CryptoHelper.DIGEST.report(String.format("checksum: 0x%08x", v4));
            CryptoHelper.initKey(CryptoHelper.DIGEST, "checksum", v5);
            CryptoHelper.initKey(CryptoHelper.DIGEST, "chaff", v2);
            CryptoHelper.initKey(CryptoHelper.DIGEST, "IV", v2);
        }
        return this.concat(v5, v2);
    }

    public final int update(byte[] param1, int param2, int param3, byte[] param4) throws EncryptionException {
        int n;
        try {
            n = this.cipher.update(param1, param2, param3, param4);
        }
        catch (ShortBufferException v5) {
            throw new EncryptionException("Unable to encrypt data (update)", v5);
        }
        return n;
    }

    public final int doFinal(byte[] param1, int param2, int param3, byte[] param4) throws EncryptionException {
        try {
            return this.cipher.doFinal(param1, param2, param3, param4);
        }
        catch (ShortBufferException v52) {
            throw new EncryptionException("Unable to encrypt data (subarray)", v52);
        }
        catch (BadPaddingException v52) {
            throw new EncryptionException("Unable to encrypt data (subarray)", v52);
        }
        catch (IllegalBlockSizeException v52) {
            throw new EncryptionException("Unable to encrypt data (subarray)", v52);
        }
    }

    private final byte[] concat(byte[] ... param1) {
        int v2 = 0;
        for (byte[] v62 : param1) {
            v2 += v62.length;
        }
        byte[] v3 = new byte[v2];
        int v4 = 0;
        for (byte[] v62 : param1) {
            System.arraycopy(v62, 0, v3, v4, v62.length);
            v4 += v62.length;
        }
        return v3;
    }
}

