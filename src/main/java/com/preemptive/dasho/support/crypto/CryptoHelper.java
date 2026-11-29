package com.preemptive.dasho.support.crypto;

import com.preemptive.dasho.bytecode.model.BytecodeProcessingException;
import com.preemptive.dasho.support.logging.ErrorReporter;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.ShortBufferException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class CryptoHelper {
    public static ErrorReporter DIGEST;
    private final Base64 LOG;
    private final Cipher cipher;
    private final SecretKey secretKey;

    public static int crypt(byte[] param0, int param1, int param2, byte[] param3, int param4, int param5) {
        int v7;
        int v6 = 1776651266;
        for (v7 = param1; v7 < param1 + param2; ++v7) {
            v6 = v6 * 31 + param0[v7];
        }
        v7 = param4;
        while (v7 < param4 + param5) {
            v6 = v6 * 31 + param3[v7];
            ++v7;
        }
        return v6;
    }

    public CryptoHelper(String param1, String param2) throws BytecodeProcessingException {
        String v3;
        try {
            v3 = CryptoHelper.decryptString(param1);
        }
        catch (IllegalArgumentException v4) {
            throw new BytecodeProcessingException(v4);
        }
        try {
            this.cipher = Cipher.getInstance(param1);
        }
        catch (NoSuchPaddingException v4) {
            throw new BytecodeProcessingException("Unsupported padding type: " + param1, v4);
        }
        catch (NoSuchAlgorithmException v4) {
            throw new BytecodeProcessingException("Unsupported encryption scheme: " + param1, v4);
        }
        this.LOG = new Base64();
        try {
            byte[] v4 = this.LOG.decodeFromString(param2);
            this.secretKey = new SecretKeySpec(v4, v3);
            return;
        }
        catch (Exception v4) {
            throw new BytecodeProcessingException("Bad key", v4);
        }
    }

    public static String decryptString(String param0) {
        IllegalArgumentException illegalArgumentException;
        try {
            return param0.substring(0, param0.indexOf(47));
        }
        catch (Exception v2) {
        throw new IllegalArgumentException("Unsupported scheme", v2);
    }
    }

    public static int encrypt(byte[] param0, int param1) {
        if (DIGEST != null) {
            byte[] v2 = new byte[4];
            System.arraycopy(param0, param1, v2, 0, 4);
            CryptoHelper.initKey(DIGEST, "checksum", v2);
        }
        int v2 = (param0[param1 + 1] << 24 & 0xFF000000) + (param0[param1 + 3] << 16 & 0xFF0000) + (param0[param1] << 8 & 0xFF00) + (param0[param1 + 2] & 0xFF);
        if (DIGEST != null) {
            DIGEST.report(String.format("checksum: 0x%08x", v2));
        }
        return v2;
    }

   public static int decrypt(byte[] param0, int param1) {
      int v2 = 0;
      int v3 = 4 + param1 + 1;

      for (int v4 = 4; v4 < v3; v4++) {
         v2++;
         if ((param0[v4] & 32) != 0) {
            break;
         }
      }

      return v2;
   }

    public final int getBlockSize() {
        return this.cipher.getBlockSize();
    }

    public final void decryptInPlace(byte[] param1, int param2) throws BytecodeProcessingException {
        try {
            IvParameterSpec v3 = new IvParameterSpec(param1, param2, this.cipher.getBlockSize());
            this.cipher.init(2, (Key)this.secretKey, v3);
        }
        catch (InvalidKeyException v3) {
            throw new BytecodeProcessingException("Encrypted file and encryption key are mismatched", v3);
        }
        catch (Exception v3) {
            throw new BytecodeProcessingException("Initialization vector in encrypted file appears to be corrupt", v3);
        }
    }

    public final int encryptTo(byte[] param1, int param2, int param3, byte[] param4, int param5) throws BytecodeProcessingException {
        BytecodeProcessingException bytecodeProcessingException;
        try {
            return this.cipher.update(param1, param2, param3, param4, param5);
        }
        catch (ShortBufferException v6) {}
        throw new BytecodeProcessingException("Output buffer is too short");
    }

    public final int decryptTo(byte[] param1, int param2, int param3, byte[] param4, int param5) throws BytecodeProcessingException {
        GeneralSecurityException v62;
        if (DIGEST != null) {
            DIGEST.report("doFinal(<1>, " + param2 + ", " + param3 + ", <2>, " + param5 + ")");
            CryptoHelper.initKey(DIGEST, "<1>", param1);
            CryptoHelper.initKey(DIGEST, "<2>", param4);
        }
        try {
            return this.cipher.doFinal(param1, param2, param3, param4, param5);
        }
        catch (IllegalBlockSizeException generalSecurityException) {
            throw new BytecodeProcessingException("Unable to decrypt data", generalSecurityException);
        }
        catch (ShortBufferException generalSecurityException) {
            throw new BytecodeProcessingException("Unable to decrypt data", generalSecurityException);
        }
        catch (BadPaddingException v63) {
            throw new BytecodeProcessingException("Unable to decrypt data", v63);
        }
    }

    public static void initKey(ErrorReporter param0, String param1, byte[] param2) {
        StringBuilder v3 = new StringBuilder();
        v3.append(param1).append("(").append(param2.length).append("):");
        int v4 = 0;
        int v5 = param2.length;
        int v6 = 0;
        while (true) {
            block4: {
                block3: {
                    if (v6 >= v5) break block3;
                    byte v7 = param2[v6];
                    v3.append(String.format(" %02x", v7));
                    if (++v4 <= 24) break block4;
                    v3.append(" ...");
                }
                param0.report(v3.toString());
                return;
            }
            ++v6;
        }
    }
}
