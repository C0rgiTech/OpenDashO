package com.preemptive.dasho.app.licensing;

import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class LicenseKeyDeriver {
    private static final char[] LEGACY_PASSWORD = new char[]{'P', 'r', 'e', 'E', 'm', 'p', 't', 'i', 'v', 'e', 'S', 'o'};
    private static final char[] PASSWORD_SUFFIX = new char[]{'l', 'u', 't', 'i', 'o', 'n', 's', 'D', 'a', 's', 'h', 'O'};
    private static volatile String cachedKey;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static String getCachedKey() {
        if (cachedKey != null) {
            return cachedKey;
        }
        Class<LicenseKeyDeriver> v0 = LicenseKeyDeriver.class;
        synchronized (LicenseKeyDeriver.class) {
            if (cachedKey != null) return cachedKey;
            cachedKey = LicenseKeyDeriver.deriveKey();
            // ** MonitorExit[v0] (shouldn't be in output)
            return cachedKey;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public static String deriveLegacyKey() {
      var v0 = getPasswordChars();
      var v1 = getSaltBytes();

      String v5;
      try {
         var v2 = new PBEKeySpec(v0, v1, 65536, 128);
         boolean var14 = false /* VF: Semaphore variable */;

         try {
            var14 = true;
            byte var10001 = 9;
            var10001 = 9;
            byte var10000 = 18;
            var10001 = 4;
            var10000 = 4;
            var10001 = 6;
            var10000 = 6;
            boolean var26 = true;
            var10000 = 4;
            var v3 = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            var v4 = v3.generateSecret(v2).getEncoded();
            v5 = java.util.Base64.getEncoder().encodeToString(v4);
            var14 = false;
         } finally {
            if (var14) {
               v2.clearPassword();
            }
         }

         v2.clearPassword();
      } catch (InvalidKeySpecException | NoSuchAlgorithmException var16) {
         throw new IllegalStateException("Unable to derive legacy license encryption key", var16);
      } finally {
         Arrays.fill(v0, '\u0000');
      }

      return v5;
   }

    @Deprecated
    public static String getBuiltinKey() {
        byte[] v0 = new byte[16];
        int[] v1 = new int[]{1125366832, 280951505, -1966666424, -132250126};
        int v2 = 0;
        while (v2 < 4) {
            int v3 = v1[v2] ^ 0xA3D9C15B;
            v0[v2 << 2] = (byte)(v3 >>> 24);
            v0[(v2 << 2) + 1] = (byte)(v3 >>> 16);
            v0[(v2 << 2) + 2] = (byte)(v3 >>> 8);
            v0[(v2 << 2) + 3] = (byte)v3;
            ++v2;
        }
        return Base64.getEncoder().encodeToString(v0);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   private static String deriveKey() {
      var v0 = getPasswordChars();
      var v1 = getSaltBytes();

      String v5;
      try {
         var v2 = new PBEKeySpec(v0, v1, 600000, 128);
         boolean var14 = false /* VF: Semaphore variable */;

         try {
            var14 = true;
            boolean var10001 = true;
            byte var10000 = 5;
            var v3 = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            var v4 = v3.generateSecret(v2).getEncoded();
            v5 = java.util.Base64.getEncoder().encodeToString(v4);
            var14 = false;
         } finally {
            if (var14) {
               v2.clearPassword();
            }
         }

         v2.clearPassword();
      } catch (InvalidKeySpecException | NoSuchAlgorithmException var16) {
         throw new IllegalStateException("Unable to derive license encryption key", var16);
      } finally {
         Arrays.fill(v0, '\u0000');
      }

      return v5;
   }

    private static char[] getPasswordChars() {
        char[] v0 = new char[LEGACY_PASSWORD.length + PASSWORD_SUFFIX.length];
        System.arraycopy(LEGACY_PASSWORD, 0, v0, 0, LEGACY_PASSWORD.length);
        System.arraycopy(PASSWORD_SUFFIX, 0, v0, LEGACY_PASSWORD.length, PASSWORD_SUFFIX.length);
        return v0;
    }

    private static byte[] getSaltBytes() {
        byte[] v0 = new byte[16];
        LicenseKeyDeriver.fillSaltBytes(6285511251166610963L, v0, 0);
        LicenseKeyDeriver.fillSaltBytes(-5587303532510324671L, v0, 8);
        return v0;
    }

    private static void fillSaltBytes(long param0, byte[] param2, int param3) {
        int v4 = 7;
        while (v4 >= 0) {
            param2[param3 + v4] = (byte)(param0 & 0xFFL);
            param0 >>>= 8;
            v4 += -1;
        }
        return;
    }
}
