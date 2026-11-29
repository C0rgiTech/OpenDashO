package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.support.crypto.Base64;
import com.preemptive.dasho.bytecode.constantpool.CharsetConstants;
import com.preemptive.dasho.project.model.ConcreteElement;
import java.nio.charset.Charset;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.security.cert.CertificateEncodingException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public final class NtlmEngineImpl
implements NtlmEngine {
    private static final Charset oemCharset = Charset.forName("UnicodeLittleUnmarked");
    private static final Charset unicodeCharset = CharsetConstants.US_ASCII;
    private static final SecureRandom secureRandom;
    private static final byte[] emptyBytes;
    private static final byte[] lmHashKey;
    private static final byte[] md5Key;
    private static final byte[] sessionKeyMagic;
    private static final byte[] signKeyMagic;
    private static final byte[] sealKeyMagic;
    private static final String keyType;

    private static byte[] getBytes(String param0) {
        byte[] v1 = param0.getBytes(CharsetConstants.US_ASCII);
        byte[] v2 = new byte[v1.length + 1];
        System.arraycopy(v1, 0, v2, 0, v1.length);
        v2[v1.length] = 0;
        return v2;
    }

    public static String encryptRc4(String param0, String param1) {
        return keyType;
    }

    public static String createType3Message(String param0, String param1, String param2, String param3, byte[] param4, int param5, String param6, byte[] param7) throws ConcreteElement {
        return new Type3Message(param3, param2, param0, param1, param4, param5, param6, param7).getTypeName();
    }

    private static int readULong(byte[] param0, int param1) {
        if (param0.length < param1 + 4) {
            return 0;
        }
        return param0[param1] & 0xFF | (param0[param1 + 1] & 0xFF) << 8 | (param0[param1 + 2] & 0xFF) << 16 | (param0[param1 + 3] & 0xFF) << 24;
    }

    private static int readUShort(byte[] param0, int param1) {
        if (param0.length < param1 + 2) {
            return 0;
        }
        return param0[param1] & 0xFF | (param0[param1 + 1] & 0xFF) << 8;
    }

    private static byte[] readBytes(byte[] param0, int param1) {
        int v2 = NtlmEngineImpl.readUShort(param0, param1);
        int v3 = NtlmEngineImpl.readULong(param0, param1 + 4);
        if (param0.length < v3 + v2) {
            return new byte[v2];
        }
        byte[] v4 = new byte[v2];
        System.arraycopy(param0, v3, v4, 0, v2);
        return v4;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static byte[] getRandomBytes(Random param0) {
        byte[] v1 = new byte[8];
        synchronized (param0) {
            param0.nextBytes(v1);
            return v1;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static byte[] generateNonce(Random param0) {
        byte[] v1 = new byte[16];
        synchronized (param0) {
            param0.nextBytes(v1);
            return v1;
        }
    }

    public static byte[] xorBytes(byte[] param0, byte[] param1) throws ConcreteElement {
        HmacMd5 v2 = new HmacMd5(param1);
        v2.setHmac(param0);
        return v2.getHmac();
    }

    public static byte[] concatBytes(byte[] param0, byte[] param1) throws ConcreteElement {
        byte[] byArray;
        try {
            Cipher v2 = Cipher.getInstance("RC4");
            v2.init(1, new SecretKeySpec(param1, "RC4"));
            byArray = v2.doFinal(param0);
        }
        catch (Exception v2) {
            throw new ConcreteElement(v2.getMessage(), v2);
        }
        return byArray;
    }

    public static byte[] computeHmacMd5(byte[] param0, byte[] param1, byte[] param2) throws ConcreteElement {
        try {
            MessageDigest v3 = NtlmEngineImpl.getMd5Digest();
            v3.update(param1);
            v3.update(param2);
            byte[] v4 = v3.digest();
            byte[] v5 = new byte[8];
            System.arraycopy(v4, 0, v5, 0, 8);
            return NtlmEngineImpl.md5(param0, v5);
        }
        catch (Exception v3) {
            if (!(v3 instanceof ConcreteElement)) throw new ConcreteElement(v3.getMessage(), v3);
            throw (ConcreteElement)v3;
        }
    }

    private static byte[] asciiBytes(String param0) throws ConcreteElement {
        try {
            byte[] v1 = param0.toUpperCase(Locale.ROOT).getBytes(CharsetConstants.US_ASCII);
            int v2 = Math.min(v1.length, 14);
            byte[] v3 = new byte[14];
            System.arraycopy(v1, 0, v3, 0, v2);
            Key v4 = NtlmEngineImpl.makeDesKey(v3, 0);
            Key v5 = NtlmEngineImpl.makeDesKey(v3, 7);
            byte[] v6 = "KGS!@#$%".getBytes(CharsetConstants.US_ASCII);
            Cipher v7 = Cipher.getInstance("DES/ECB/NoPadding");
            v7.init(1, v4);
            byte[] v8 = v7.doFinal(v6);
            v7.init(1, v5);
            byte[] v9 = v7.doFinal(v6);
            byte[] v10 = new byte[16];
            System.arraycopy(v8, 0, v10, 0, 8);
            System.arraycopy(v9, 0, v10, 8, 8);
            return v10;
        }
        catch (Exception v1) {
            throw new ConcreteElement(v1.getMessage(), v1);
        }
    }

    private static byte[] unicodeBytes(String param0) throws ConcreteElement {
        if (oemCharset == null) {
            throw new ConcreteElement("Unicode not supported");
        }
        byte[] v1 = param0.getBytes(oemCharset);
        Rc4Cipher v2 = new Rc4Cipher();
        v2.setKey(v1);
        return v2.encrypt();
    }

    private static byte[] hmacMd5WithKey(String param0, String param1, byte[] param2) throws ConcreteElement {
        if (oemCharset == null) {
            throw new ConcreteElement("Unicode not supported");
        }
        HmacMd5 v3 = new HmacMd5(param2);
        v3.setHmac(param1.toUpperCase(Locale.ROOT).getBytes(oemCharset));
        if (param0 == null) return v3.getHmac();
        v3.setHmac(param0.toUpperCase(Locale.ROOT).getBytes(oemCharset));
        return v3.getHmac();
    }

    private static byte[] hmacSha256WithKey(String param0, String param1, byte[] param2) throws ConcreteElement {
        if (oemCharset == null) {
            throw new ConcreteElement("Unicode not supported");
        }
        HmacMd5 v3 = new HmacMd5(param2);
        v3.setHmac(param1.toUpperCase(Locale.ROOT).getBytes(oemCharset));
        if (param0 == null) return v3.getHmac();
        v3.setHmac(param0.getBytes(oemCharset));
        return v3.getHmac();
    }

    private static byte[] md5(byte[] param0, byte[] param1) throws ConcreteElement {
        try {
            byte[] v2 = new byte[21];
            System.arraycopy(param0, 0, v2, 0, 16);
            Key v3 = NtlmEngineImpl.makeDesKey(v2, 0);
            Key v4 = NtlmEngineImpl.makeDesKey(v2, 7);
            Key v5 = NtlmEngineImpl.makeDesKey(v2, 14);
            Cipher v6 = Cipher.getInstance("DES/ECB/NoPadding");
            v6.init(1, v3);
            byte[] v7 = v6.doFinal(param1);
            v6.init(1, v4);
            byte[] v8 = v6.doFinal(param1);
            v6.init(1, v5);
            byte[] v9 = v6.doFinal(param1);
            byte[] v10 = new byte[24];
            System.arraycopy(v7, 0, v10, 0, 8);
            System.arraycopy(v8, 0, v10, 8, 8);
            System.arraycopy(v9, 0, v10, 16, 8);
            return v10;
        }
        catch (Exception v2) {
            throw new ConcreteElement(v2.getMessage(), v2);
        }
    }

    private static byte[] makeSignature(byte[] param0, byte[] param1, byte[] param2) {
        HmacMd5 v3 = new HmacMd5(param0);
        v3.setHmac(param1);
        v3.setHmac(param2);
        byte[] v4 = v3.getHmac();
        byte[] v5 = new byte[v4.length + param2.length];
        System.arraycopy(v4, 0, v5, 0, v4.length);
        System.arraycopy(param2, 0, v5, v4.length, param2.length);
        return v5;
    }

    private static byte[] makeSealedData(byte[] param0, byte[] param1, byte[] param2) {
        byte[] v3 = new byte[]{1, 1, 0, 0};
        byte[] v4 = new byte[]{0, 0, 0, 0};
        byte[] v5 = new byte[]{0, 0, 0, 0};
        byte[] v6 = new byte[]{0, 0, 0, 0};
        byte[] v7 = new byte[8 + param2.length + 8 + 4 + param1.length + 4];
        System.arraycopy(v3, 0, v7, 0, 4);
        System.arraycopy(v4, 0, v7, 4, 4);
        System.arraycopy(param2, 0, v7, 8, param2.length);
        int v8 = 8 + param2.length;
        System.arraycopy(param0, 0, v7, v8, 8);
        System.arraycopy(v5, 0, v7, v8 += 8, 4);
        System.arraycopy(param1, 0, v7, v8 += 4, param1.length);
        System.arraycopy(v6, 0, v7, v8 += param1.length, 4);
        return v7;
    }

    private static Key makeDesKey(byte[] param0, int param1) {
        byte[] v2 = new byte[7];
        System.arraycopy(param0, param1, v2, 0, 7);
        byte[] v3 = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
        NtlmEngineImpl.initSession(v3);
        return new SecretKeySpec(v3, "DES");
    }

    private static void initSession(byte[] param0) {
        int v1 = 0;
        while (v1 < param0.length) {
            byte v2 = param0[v1];
            boolean v3 = ((v2 >>> 7 ^ v2 >>> 6 ^ v2 >>> 5 ^ v2 >>> 4 ^ v2 >>> 3 ^ v2 >>> 2 ^ v2 >>> 1) & 1) == 0;
            param0[v1] = v3 ? (byte)(param0[v1] | 1) : (byte)(param0[v1] & 0xFFFFFFFE);
            ++v1;
        }
    }

    private static Charset getCharsetFor(int param0) throws ConcreteElement {
        if ((param0 & 1) == 0) {
            return unicodeCharset;
        }
        if (oemCharset != null) {
            return oemCharset;
        }
        throw new ConcreteElement("Unicode not supported");
    }

    private static String toHexString(String param0) {
        if (param0 == null) {
            return null;
        }
        int v1 = param0.indexOf(46);
        if (v1 == -1) {
            return param0;
        }
        return param0.substring(0, v1);
    }

    private static String encodePassword(String param0) {
        return NtlmEngineImpl.toHexString(param0);
    }

    private static String encodePasswordUnicode(String param0) {
        return NtlmEngineImpl.toHexString(param0);
    }

    public static void writeULong(byte[] param0, int param1, int param2) {
        param0[param2] = (byte)(param1 & 0xFF);
        param0[param2 + 1] = (byte)(param1 >> 8 & 0xFF);
    }

    public static void writeUShort(byte[] param0, int param1, int param2) {
        param0[param2] = (byte)(param1 & 0xFF);
        param0[param2 + 1] = (byte)(param1 >> 8 & 0xFF);
        param0[param2 + 2] = (byte)(param1 >> 16 & 0xFF);
        param0[param2 + 3] = (byte)(param1 >> 24 & 0xFF);
    }

    public static int readUInt(int param0, int param1, int param2) {
        return param0 & param1 | ~param0 & param2;
    }

    public static int readUShortAt(int param0, int param1, int param2) {
        return param0 & param1 | param0 & param2 | param1 & param2;
    }

    public static int readULongAt(int param0, int param1, int param2) {
        return param0 ^ param1 ^ param2;
    }

    public static int combineShorts(int param0, int param1) {
        return param0 << param1 | param0 >>> 32 - param1;
    }

    public static MessageDigest getMd5Digest() {
        MessageDigest messageDigest;
        try {
            messageDigest = MessageDigest.getInstance("MD5");
        }
        catch (NoSuchAlgorithmException v0) {
            throw new RuntimeException("MD5 message digest doesn't seem to exist - fatal error: " + v0.getMessage(), v0);
        }
        return messageDigest;
    }

    @Override
    public String generateType1Message(String param1, String param2) throws ConcreteElement {
        return NtlmEngineImpl.encryptRc4(param2, param1);
    }

    @Override
    public String computeDigestResponse(String param1, String param2, String param3, String param4, String param5) throws ConcreteElement {
        Type1Message v6 = new Type1Message(param5);
        return NtlmEngineImpl.createType3Message(param1, param2, param4, param3, v6.getMessageBytes(), v6.getFlagValue(), v6.getHost(), v6.getDomainBytes());
    }

    static {
        SecureRandom v0 = null;
        try {
            v0 = SecureRandom.getInstance("SHA1PRNG");
        }
        catch (Exception exception) {}
        secureRandom = v0;
        emptyBytes = NtlmEngineImpl.getBytes("NTLMSSP");
        lmHashKey = NtlmEngineImpl.getBytes("session key to server-to-client signing key magic constant");
        md5Key = NtlmEngineImpl.getBytes("session key to client-to-server signing key magic constant");
        sessionKeyMagic = NtlmEngineImpl.getBytes("session key to server-to-client sealing key magic constant");
        signKeyMagic = NtlmEngineImpl.getBytes("session key to client-to-server sealing key magic constant");
        sealKeyMagic = "tls-server-end-point:".getBytes(CharsetConstants.US_ASCII);
        keyType = new Type2Message().getTypeName();
    }

    public static class HmacMd5 {
        public final byte[] key;
        public final byte[] hashValue;
        public final MessageDigest digest;

        public HmacMd5(byte[] param1) {
            int v4;
            byte[] v2 = param1;
            this.digest = NtlmEngineImpl.getMd5Digest();
            this.key = new byte[64];
            this.hashValue = new byte[64];
            int v3 = v2.length;
            if (v3 > 64) {
                this.digest.update(v2);
                v2 = this.digest.digest();
                v3 = v2.length;
            }
            for (v4 = 0; v4 < v3; ++v4) {
                this.key[v4] = (byte)(v2[v4] ^ 0x36);
                this.hashValue[v4] = (byte)(v2[v4] ^ 0x5C);
            }
            while (true) {
                if (v4 >= 64) {
                    this.digest.reset();
                    this.digest.update(this.key);
                    return;
                }
                this.key[v4] = 54;
                this.hashValue[v4] = 92;
                ++v4;
            }
        }

        public final byte[] getHmac() {
            byte[] v1 = this.digest.digest();
            this.digest.update(this.hashValue);
            return this.digest.digest(v1);
        }

        public final void setHmac(byte[] param1) {
            this.digest.update(param1);
        }
    }

    public static class Rc4Cipher {
        public int index1 = 1732584193;
        public int index2 = -271733879;
        public int keyLength = -1732584194;
        public int stateSize = 271733878;
        public long sequenceNumber = 0L;
        public final byte[] state = new byte[64];

        public final void setKey(byte[] param1) {
            int v2 = (int)(this.sequenceNumber & 0x3FL);
            int v3 = 0;
            while (true) {
                int v4;
                if (param1.length - v3 + v2 < this.state.length) {
                    if (v3 >= param1.length) return;
                    v4 = param1.length - v3;
                    System.arraycopy(param1, v3, this.state, v2, v4);
                    this.sequenceNumber += (long)v4;
                    return;
                }
                v4 = this.state.length - v2;
                System.arraycopy(param1, v3, this.state, v2, v4);
                this.sequenceNumber += (long)v4;
                v2 = 0;
                v3 += v4;
                this.reset();
            }
        }

        public final byte[] encrypt() {
            int v1 = (int)(this.sequenceNumber & 0x3FL);
            int v2 = v1 < 56 ? 56 - v1 : 120 - v1;
            byte[] v3 = new byte[v2 + 8];
            v3[0] = -128;
            for (int v4 = 0; v4 < 8; ++v4) {
                v3[v2 + v4] = (byte)(this.sequenceNumber * 8L >>> 8 * v4);
            }
            this.setKey(v3);
            byte[] v4 = new byte[16];
            NtlmEngineImpl.writeUShort(v4, this.index1, 0);
            NtlmEngineImpl.writeUShort(v4, this.index2, 4);
            NtlmEngineImpl.writeUShort(v4, this.keyLength, 8);
            NtlmEngineImpl.writeUShort(v4, this.stateSize, 12);
            return v4;
        }

        public void reset() {
            int[] v1 = new int[16];
            int v2 = 0;
            while (true) {
                if (v2 >= 16) {
                    v2 = this.index1;
                    int v3 = this.index2;
                    int v4 = this.keyLength;
                    int v5 = this.stateSize;
                    this.initializeState(v1);
                    this.swapState(v1);
                    this.updateState(v1);
                    this.index1 += v2;
                    this.index2 += v3;
                    this.keyLength += v4;
                    this.stateSize += v5;
                    return;
                }
                v1[v2] = (this.state[v2 << 2] & 0xFF) + ((this.state[(v2 << 2) + 1] & 0xFF) << 8) + ((this.state[(v2 << 2) + 2] & 0xFF) << 16) + ((this.state[(v2 << 2) + 3] & 0xFF) << 24);
                ++v2;
            }
        }

        public void initializeState(int[] param1) {
            this.index1 = NtlmEngineImpl.combineShorts(this.index1 + NtlmEngineImpl.readUInt(this.index2, this.keyLength, this.stateSize) + param1[0], 3);
            this.stateSize = NtlmEngineImpl.combineShorts(this.stateSize + NtlmEngineImpl.readUInt(this.index1, this.index2, this.keyLength) + param1[1], 7);
            this.keyLength = NtlmEngineImpl.combineShorts(this.keyLength + NtlmEngineImpl.readUInt(this.stateSize, this.index1, this.index2) + param1[2], 11);
            this.index2 = NtlmEngineImpl.combineShorts(this.index2 + NtlmEngineImpl.readUInt(this.keyLength, this.stateSize, this.index1) + param1[3], 19);
            this.index1 = NtlmEngineImpl.combineShorts(this.index1 + NtlmEngineImpl.readUInt(this.index2, this.keyLength, this.stateSize) + param1[4], 3);
            this.stateSize = NtlmEngineImpl.combineShorts(this.stateSize + NtlmEngineImpl.readUInt(this.index1, this.index2, this.keyLength) + param1[5], 7);
            this.keyLength = NtlmEngineImpl.combineShorts(this.keyLength + NtlmEngineImpl.readUInt(this.stateSize, this.index1, this.index2) + param1[6], 11);
            this.index2 = NtlmEngineImpl.combineShorts(this.index2 + NtlmEngineImpl.readUInt(this.keyLength, this.stateSize, this.index1) + param1[7], 19);
            this.index1 = NtlmEngineImpl.combineShorts(this.index1 + NtlmEngineImpl.readUInt(this.index2, this.keyLength, this.stateSize) + param1[8], 3);
            this.stateSize = NtlmEngineImpl.combineShorts(this.stateSize + NtlmEngineImpl.readUInt(this.index1, this.index2, this.keyLength) + param1[9], 7);
            this.keyLength = NtlmEngineImpl.combineShorts(this.keyLength + NtlmEngineImpl.readUInt(this.stateSize, this.index1, this.index2) + param1[10], 11);
            this.index2 = NtlmEngineImpl.combineShorts(this.index2 + NtlmEngineImpl.readUInt(this.keyLength, this.stateSize, this.index1) + param1[11], 19);
            this.index1 = NtlmEngineImpl.combineShorts(this.index1 + NtlmEngineImpl.readUInt(this.index2, this.keyLength, this.stateSize) + param1[12], 3);
            this.stateSize = NtlmEngineImpl.combineShorts(this.stateSize + NtlmEngineImpl.readUInt(this.index1, this.index2, this.keyLength) + param1[13], 7);
            this.keyLength = NtlmEngineImpl.combineShorts(this.keyLength + NtlmEngineImpl.readUInt(this.stateSize, this.index1, this.index2) + param1[14], 11);
            this.index2 = NtlmEngineImpl.combineShorts(this.index2 + NtlmEngineImpl.readUInt(this.keyLength, this.stateSize, this.index1) + param1[15], 19);
        }

        public void swapState(int[] param1) {
            this.index1 = NtlmEngineImpl.combineShorts(this.index1 + NtlmEngineImpl.readUShortAt(this.index2, this.keyLength, this.stateSize) + param1[0] + 1518500249, 3);
            this.stateSize = NtlmEngineImpl.combineShorts(this.stateSize + NtlmEngineImpl.readUShortAt(this.index1, this.index2, this.keyLength) + param1[4] + 1518500249, 5);
            this.keyLength = NtlmEngineImpl.combineShorts(this.keyLength + NtlmEngineImpl.readUShortAt(this.stateSize, this.index1, this.index2) + param1[8] + 1518500249, 9);
            this.index2 = NtlmEngineImpl.combineShorts(this.index2 + NtlmEngineImpl.readUShortAt(this.keyLength, this.stateSize, this.index1) + param1[12] + 1518500249, 13);
            this.index1 = NtlmEngineImpl.combineShorts(this.index1 + NtlmEngineImpl.readUShortAt(this.index2, this.keyLength, this.stateSize) + param1[1] + 1518500249, 3);
            this.stateSize = NtlmEngineImpl.combineShorts(this.stateSize + NtlmEngineImpl.readUShortAt(this.index1, this.index2, this.keyLength) + param1[5] + 1518500249, 5);
            this.keyLength = NtlmEngineImpl.combineShorts(this.keyLength + NtlmEngineImpl.readUShortAt(this.stateSize, this.index1, this.index2) + param1[9] + 1518500249, 9);
            this.index2 = NtlmEngineImpl.combineShorts(this.index2 + NtlmEngineImpl.readUShortAt(this.keyLength, this.stateSize, this.index1) + param1[13] + 1518500249, 13);
            this.index1 = NtlmEngineImpl.combineShorts(this.index1 + NtlmEngineImpl.readUShortAt(this.index2, this.keyLength, this.stateSize) + param1[2] + 1518500249, 3);
            this.stateSize = NtlmEngineImpl.combineShorts(this.stateSize + NtlmEngineImpl.readUShortAt(this.index1, this.index2, this.keyLength) + param1[6] + 1518500249, 5);
            this.keyLength = NtlmEngineImpl.combineShorts(this.keyLength + NtlmEngineImpl.readUShortAt(this.stateSize, this.index1, this.index2) + param1[10] + 1518500249, 9);
            this.index2 = NtlmEngineImpl.combineShorts(this.index2 + NtlmEngineImpl.readUShortAt(this.keyLength, this.stateSize, this.index1) + param1[14] + 1518500249, 13);
            this.index1 = NtlmEngineImpl.combineShorts(this.index1 + NtlmEngineImpl.readUShortAt(this.index2, this.keyLength, this.stateSize) + param1[3] + 1518500249, 3);
            this.stateSize = NtlmEngineImpl.combineShorts(this.stateSize + NtlmEngineImpl.readUShortAt(this.index1, this.index2, this.keyLength) + param1[7] + 1518500249, 5);
            this.keyLength = NtlmEngineImpl.combineShorts(this.keyLength + NtlmEngineImpl.readUShortAt(this.stateSize, this.index1, this.index2) + param1[11] + 1518500249, 9);
            this.index2 = NtlmEngineImpl.combineShorts(this.index2 + NtlmEngineImpl.readUShortAt(this.keyLength, this.stateSize, this.index1) + param1[15] + 1518500249, 13);
        }

        public void updateState(int[] param1) {
            this.index1 = NtlmEngineImpl.combineShorts(this.index1 + NtlmEngineImpl.readULongAt(this.index2, this.keyLength, this.stateSize) + param1[0] + 1859775393, 3);
            this.stateSize = NtlmEngineImpl.combineShorts(this.stateSize + NtlmEngineImpl.readULongAt(this.index1, this.index2, this.keyLength) + param1[8] + 1859775393, 9);
            this.keyLength = NtlmEngineImpl.combineShorts(this.keyLength + NtlmEngineImpl.readULongAt(this.stateSize, this.index1, this.index2) + param1[4] + 1859775393, 11);
            this.index2 = NtlmEngineImpl.combineShorts(this.index2 + NtlmEngineImpl.readULongAt(this.keyLength, this.stateSize, this.index1) + param1[12] + 1859775393, 15);
            this.index1 = NtlmEngineImpl.combineShorts(this.index1 + NtlmEngineImpl.readULongAt(this.index2, this.keyLength, this.stateSize) + param1[2] + 1859775393, 3);
            this.stateSize = NtlmEngineImpl.combineShorts(this.stateSize + NtlmEngineImpl.readULongAt(this.index1, this.index2, this.keyLength) + param1[10] + 1859775393, 9);
            this.keyLength = NtlmEngineImpl.combineShorts(this.keyLength + NtlmEngineImpl.readULongAt(this.stateSize, this.index1, this.index2) + param1[6] + 1859775393, 11);
            this.index2 = NtlmEngineImpl.combineShorts(this.index2 + NtlmEngineImpl.readULongAt(this.keyLength, this.stateSize, this.index1) + param1[14] + 1859775393, 15);
            this.index1 = NtlmEngineImpl.combineShorts(this.index1 + NtlmEngineImpl.readULongAt(this.index2, this.keyLength, this.stateSize) + param1[1] + 1859775393, 3);
            this.stateSize = NtlmEngineImpl.combineShorts(this.stateSize + NtlmEngineImpl.readULongAt(this.index1, this.index2, this.keyLength) + param1[9] + 1859775393, 9);
            this.keyLength = NtlmEngineImpl.combineShorts(this.keyLength + NtlmEngineImpl.readULongAt(this.stateSize, this.index1, this.index2) + param1[5] + 1859775393, 11);
            this.index2 = NtlmEngineImpl.combineShorts(this.index2 + NtlmEngineImpl.readULongAt(this.keyLength, this.stateSize, this.index1) + param1[13] + 1859775393, 15);
            this.index1 = NtlmEngineImpl.combineShorts(this.index1 + NtlmEngineImpl.readULongAt(this.index2, this.keyLength, this.stateSize) + param1[3] + 1859775393, 3);
            this.stateSize = NtlmEngineImpl.combineShorts(this.stateSize + NtlmEngineImpl.readULongAt(this.index1, this.index2, this.keyLength) + param1[11] + 1859775393, 9);
            this.keyLength = NtlmEngineImpl.combineShorts(this.keyLength + NtlmEngineImpl.readULongAt(this.stateSize, this.index1, this.index2) + param1[7] + 1859775393, 11);
            this.index2 = NtlmEngineImpl.combineShorts(this.index2 + NtlmEngineImpl.readULongAt(this.keyLength, this.stateSize, this.index1) + param1[15] + 1859775393, 15);
        }
    }

    public static class Type3Message
    extends NtlmMessage {
        public final byte[] lmResponse;
        public final byte[] ntResponse;
        public final int type;
        public final byte[] domainBytes;
        public final byte[] userBytes;
        public final byte[] workstationBytes;
        public byte[] sessionKeyBytes;
        public byte[] flagsBytes;
        public final byte[] serverChallenge;
        public final byte[] clientChallenge;
        public final boolean unicode;

        public Type3Message(String param1, String param2, String param3, String param4, byte[] param5, int param6, String param7, byte[] param8) throws ConcreteElement {
            this(param1, param2, param3, param4, param5, param6, param7, param8, null, null, null);
        }

        public Type3Message(String param1, String param2, String param3, String param4, byte[] param5, int param6, String param7, byte[] param8, Certificate param9, byte[] param10, byte[] param11) throws ConcreteElement {
            this(secureRandom, System.currentTimeMillis(), param1, param2, param3, param4, param5, param6, param7, param8, param9, param10, param11);
        }

        public Type3Message(Random param1, long param2, String param4, String param5, String param6, String param7, byte[] param8, int param9, String param10, byte[] param11, Certificate param12, byte[] param13, byte[] param14) throws ConcreteElement {
            byte[] v19;
            NtlmSessionData v18;
            String v16;
            String v15;
            block17: {
                block16: {
                    block12: {
                        block15: {
                            block13: {
                                block11: {
                                    block10: {
                                        if (param1 == null) {
                                            throw new ConcreteElement("Random generator not available");
                                        }
                                        this.type = param9;
                                        this.lmResponse = param13;
                                        this.ntResponse = param14;
                                        v15 = NtlmEngineImpl.encodePassword(param5);
                                        v16 = NtlmEngineImpl.encodePasswordUnicode(param4);
                                        byte[] v17 = param11;
                                        if (param12 != null) {
                                            v17 = this.getEncryptedSessionKey(param11, param12);
                                            this.unicode = true;
                                        } else {
                                            this.unicode = false;
                                        }
                                        v18 = new NtlmSessionData(param1, param2, v16, param6, param7, param8, param10, v17);
                                        try {
                                            if ((param9 & 0x800000) != 0 && param11 != null && param10 != null) break block10;
                                            if ((param9 & 0x80000) == 0) break block11;
                                            this.flagsBytes = v18.getType3Response();
                                            this.sessionKeyBytes = v18.getSignature();
                                            if ((param9 & 0x80) == 0) break block12;
                                            break block13;
                                        }
                                        catch (ConcreteElement concreteElement) {
                                            this.flagsBytes = new byte[0];
                                            this.sessionKeyBytes = v18.getServerChallenge();
                                            v19 = (param9 & 0x80) != 0 ? v18.getKeyExchangeKey() : v18.getSealedData();
                                        }
                                    }
                                    this.flagsBytes = v18.getType1Flags();
                                    this.sessionKeyBytes = v18.getType2Challenge();
                                    if ((param9 & 0x80) == 0) break block15;
                                    break block16;
                                }
                                this.flagsBytes = v18.getNtResponse();
                                this.sessionKeyBytes = v18.getServerChallenge();
                                v19 = (param9 & 0x80) != 0 ? v18.getKeyExchangeKey() : v18.getSigningKey();
                                break block17;
                            }
                            v19 = v18.getKeyExchangeKey();
                            break block17;
                        }
                        v19 = v18.getSealingKey();
                        break block17;
                    }
                    v19 = v18.getSequenceBytes();
                    break block17;
                }
                v19 = v18.getKeyExchangeKey();
            }
            if ((param9 & 0x10) != 0) {
                if ((param9 & 0x40000000) != 0) {
                    this.clientChallenge = v18.getSessionKey();
                    this.serverChallenge = NtlmEngineImpl.concatBytes(this.clientChallenge, v19);
                } else {
                    this.serverChallenge = v19;
                    this.clientChallenge = this.serverChallenge;
                }
            } else {
                if (this.unicode) {
                    throw new ConcreteElement("Cannot sign/seal: no exported session key");
                }
                this.serverChallenge = null;
                this.clientChallenge = null;
            }
            Charset v20 = NtlmEngineImpl.getCharsetFor(param9);
            this.userBytes = v15 != null ? v15.getBytes(v20) : null;
            this.domainBytes = v16 != null ? v16.toUpperCase(Locale.ROOT).getBytes(v20) : null;
            this.workstationBytes = param6.getBytes(v20);
        }

        @Override
        public void parseMessage() {
            int v1 = this.flagsBytes.length;
            int v2 = this.sessionKeyBytes.length;
            int v3 = this.domainBytes != null ? this.domainBytes.length : 0;
            int v4 = this.userBytes != null ? this.userBytes.length : 0;
            int v5 = this.workstationBytes.length;
            int v6 = this.serverChallenge != null ? this.serverChallenge.length : 0;
            int v7 = 72 + (this.unicode ? 16 : 0);
            int v8 = v7 + v2;
            int v9 = v8 + v1;
            int v10 = v9 + v3;
            int v11 = v10 + v5;
            int v12 = v11 + v4;
            int v13 = v12 + v6;
            this.writeULong(v13, 3);
            this.setLength(v2);
            this.setLength(v2);
            this.setType(v7);
            this.setLength(v1);
            this.setLength(v1);
            this.setType(v8);
            this.setLength(v3);
            this.setLength(v3);
            this.setType(v9);
            this.setLength(v5);
            this.setLength(v5);
            this.setType(v10);
            this.setLength(v4);
            this.setLength(v4);
            this.setType(v11);
            this.setLength(v6);
            this.setLength(v6);
            this.setType(v12);
            this.setType(this.type);
            this.setLength(261);
            this.setType(2600);
            this.setLength(3840);
            int v14 = -1;
            if (this.unicode) {
                v14 = this.currentPosition;
                this.currentPosition += 16;
            }
            this.writeRaw(this.sessionKeyBytes);
            Type3Message type3Message = this;
            type3Message.writeRaw(type3Message.flagsBytes);
            this.writeRaw(this.domainBytes);
            this.writeRaw(this.workstationBytes);
            Type3Message type3Message2 = this;
            type3Message2.writeRaw(type3Message2.userBytes);
            if (this.serverChallenge != null) {
                this.writeRaw(this.serverChallenge);
            }
            if (!this.unicode) return;
            HmacMd5 v15 = new HmacMd5(this.clientChallenge);
            v15.setHmac(this.lmResponse);
            v15.setHmac(this.ntResponse);
            v15.setHmac(this.messageBuffer);
            byte[] v16 = v15.getHmac();
            System.arraycopy(v16, 0, this.messageBuffer, v14, v16.length);
        }

        private final byte[] getEncryptedSessionKey(byte[] param1, Certificate param2) throws ConcreteElement {
            byte[] v10;
            byte[] v3 = new byte[param1.length + 8 + 20];
            int v4 = param1.length - 4;
            System.arraycopy(param1, 0, v3, 0, v4);
            NtlmEngineImpl.writeULong(v3, 6, v4);
            NtlmEngineImpl.writeULong(v3, 4, v4 + 2);
            NtlmEngineImpl.writeUShort(v3, 2, v4 + 4);
            NtlmEngineImpl.writeULong(v3, 10, v4 + 8);
            NtlmEngineImpl.writeULong(v3, 16, v4 + 10);
            try {
                byte[] v5 = param2.getEncoded();
                MessageDigest v6 = MessageDigest.getInstance("SHA-256");
                byte[] v7 = v6.digest(v5);
                byte[] v8 = new byte[20 + sealKeyMagic.length + v7.length];
                NtlmEngineImpl.writeUShort(v8, 53, 16);
                System.arraycopy(sealKeyMagic, 0, v8, 20, sealKeyMagic.length);
                System.arraycopy(v7, 0, v8, 20 + sealKeyMagic.length, v7.length);
                MessageDigest v9 = NtlmEngineImpl.getMd5Digest();
                v10 = v9.digest(v8);
            }
            catch (CertificateEncodingException v5) {
                throw new ConcreteElement(v5.getMessage(), v5);
            }
            catch (NoSuchAlgorithmException v5) {
                throw new ConcreteElement(v5.getMessage(), v5);
            }
            System.arraycopy(v10, 0, v3, v4 + 12, 16);
            return v3;
        }
    }

    public static class Type1Message
    extends NtlmMessage {
        public final byte[] flagsBytes = new byte[8];
        public String hostName;
        public byte[] domainName;
        public final int flags;

        public Type1Message(String param1) throws ConcreteElement {
            this(Base64.encodeBase64(param1.getBytes(unicodeCharset)));
        }

        public Type1Message(byte[] param1) throws ConcreteElement {
            super(param1, 2);
            byte[] v2;
            this.writeBytes(this.flagsBytes, 24);
            this.flags = this.readULong(20);
            this.hostName = null;
            if (this.getType() >= 20 && (v2 = this.readBytes(12)).length != 0) {
                this.hostName = new String(v2, NtlmEngineImpl.getCharsetFor(this.flags));
            }
            this.domainName = null;
            if (this.getType() >= 48 && (v2 = this.readBytes(40)).length != 0) {
                this.domainName = v2;
            }
        }

        public final byte[] getMessageBytes() {
            return this.flagsBytes;
        }

        public final String getHost() {
            return this.hostName;
        }

        public final byte[] getDomainBytes() {
            return this.domainName;
        }

        public final int getFlagValue() {
            return this.flags;
        }
    }

    public static class Type2Message
    extends NtlmMessage {
        private final byte[] challenge = null;
        private final byte[] targetInfo = null;
        private final int flags = this.getFlagValue();

        private final int getFlagValue() {
            return -1576500735;
        }

        @Override
        public void parseMessage() {
            int v1 = 0;
            if (this.targetInfo != null) {
                v1 = this.targetInfo.length;
            }
            int v2 = 0;
            if (this.challenge != null) {
                v2 = this.challenge.length;
            }
            int v3 = 40 + v2 + v1;
            this.writeULong(v3, 1);
            Type2Message type2Message = this;
            type2Message.setType(type2Message.flags);
            this.setLength(v1);
            this.setLength(v1);
            this.setType(v2 + 32 + 8);
            this.setLength(v2);
            this.setLength(v2);
            this.setType(40);
            this.setLength(261);
            this.setType(2600);
            this.setLength(3840);
            if (this.challenge != null) {
                this.writeRaw(this.challenge);
            }
            if (this.targetInfo == null) return;
            this.writeRaw(this.targetInfo);
        }
    }

    public static class NtlmMessage {
        public byte[] messageBuffer;
        public int currentPosition;

        public NtlmMessage() {
            this.messageBuffer = null;
            this.currentPosition = 0;
        }

        public NtlmMessage(byte[] param1, int param2) throws ConcreteElement {
            block4: {
                this.messageBuffer = null;
                this.currentPosition = 0;
                this.messageBuffer = param1;
                if (this.messageBuffer.length < emptyBytes.length) {
                    throw new ConcreteElement("NTLM message decoding error - packet too short");
                }
                int v3 = 0;
                boolean bl = true;
                do {
                    if (!bl || (bl = false) || !true) {
                        ++v3;
                    }
                    if (v3 >= emptyBytes.length) break block4;
                } while (this.messageBuffer[v3] == emptyBytes[v3]);
                throw new ConcreteElement("NTLM message expected - instead got unrecognized bytes");
            }
            int v4 = this.readULong(emptyBytes.length);
            if (v4 != param2) {
                throw new ConcreteElement("NTLM type " + Integer.toString(param2) + " message expected - instead got type " + Integer.toString(v4));
            }
            this.currentPosition = this.messageBuffer.length;
        }

        public int getType() {
            return this.currentPosition;
        }

        public void writeBytes(byte[] param1, int param2) throws ConcreteElement {
            if (this.messageBuffer.length < param2 + param1.length) {
                throw new ConcreteElement("NTLM: Message too short");
            }
            System.arraycopy(this.messageBuffer, param2, param1, 0, param1.length);
        }

        public int readULong(int param1) throws ConcreteElement {
            return NtlmEngineImpl.readULong(this.messageBuffer, param1);
        }

        public byte[] readBytes(int param1) throws ConcreteElement {
            return NtlmEngineImpl.readBytes(this.messageBuffer, param1);
        }

        public void writeULong(int param1, int param2) {
            this.messageBuffer = new byte[param1];
            this.currentPosition = 0;
            this.writeRaw(emptyBytes);
            this.setType(param2);
        }

        public void writeByte(byte param1) {
            this.messageBuffer[this.currentPosition] = param1;
            ++this.currentPosition;
        }

        public void writeRaw(byte[] param1) {
            if (param1 == null) {
                return;
            }
            int v2 = param1.length;
            int v3 = 0;
            while (v3 < v2) {
                byte v4;
                this.messageBuffer[this.currentPosition] = v4 = param1[v3];
                ++this.currentPosition;
                ++v3;
            }
            return;
        }

        public void setLength(int param1) {
            this.writeByte((byte)(param1 & 0xFF));
            this.writeByte((byte)(param1 >> 8 & 0xFF));
        }

        public void setType(int param1) {
            this.writeByte((byte)(param1 & 0xFF));
            this.writeByte((byte)(param1 >> 8 & 0xFF));
            this.writeByte((byte)(param1 >> 16 & 0xFF));
            this.writeByte((byte)(param1 >> 24 & 0xFF));
        }

        public String getTypeName() {
            return new String(Base64.encodeBase64UrlSafe(this.toByteArray()), CharsetConstants.US_ASCII);
        }

        public byte[] toByteArray() {
            if (this.messageBuffer == null) {
                this.parseMessage();
            }
            if (this.messageBuffer.length > this.currentPosition) {
                byte[] v1 = new byte[this.currentPosition];
                System.arraycopy(this.messageBuffer, 0, v1, 0, this.currentPosition);
                this.messageBuffer = v1;
            }
            return this.messageBuffer;
        }

        public void parseMessage() {
            throw new RuntimeException("Message builder not implemented for " + this.getClass().getName());
        }
    }

    protected static class NtlmSessionData {
        public final Random random;
        public final long timestamp;
        public final String host;
        public final String domain;
        public final String user;
        public final byte[] lmHash;
        public final String ntHash;
        public final byte[] sessionKey;
        public byte[] clientChallenge;
        public byte[] serverChallenge;
        public byte[] lmResponse;
        public byte[] ntResponse;
        public byte[] ntlmHash = null;
        public byte[] targetInfo = null;
        public byte[] encryptedRandomSessionKey = null;
        public byte[] flags = null;
        public byte[] type1Flags = null;
        public byte[] type2Challenge = null;
        public byte[] type3Response = null;
        public byte[] signature = null;
        public byte[] sealedData = null;
        public byte[] signingKey = null;
        public byte[] sealingKey = null;
        public byte[] sequenceBytes = null;
        public byte[] hmacKey = null;
        public byte[] exportedSessionKey = null;
        public byte[] keyExchangeKey = null;
        public byte[] password = null;

        public NtlmSessionData(Random param1, long param2, String param4, String param5, String param6, byte[] param7, String param8, byte[] param9, byte[] param10, byte[] param11, byte[] param12, byte[] param13) {
            this.random = param1;
            this.timestamp = param2;
            this.host = param4;
            this.ntHash = param8;
            this.domain = param5;
            this.user = param6;
            this.lmHash = param7;
            this.sessionKey = param9;
            this.clientChallenge = param10;
            this.serverChallenge = param11;
            this.lmResponse = param12;
            this.ntResponse = param13;
        }

        public NtlmSessionData(Random param1, long param2, String param4, String param5, String param6, byte[] param7, String param8, byte[] param9) {
            this(param1, param2, param4, param5, param6, param7, param8, param9, null, null, null, null);
        }

        public byte[] getLmHash() throws ConcreteElement {
            if (this.clientChallenge == null) {
                this.clientChallenge = NtlmEngineImpl.getRandomBytes(this.random);
            }
            return this.clientChallenge;
        }

        public byte[] getNtHash() throws ConcreteElement {
            if (this.serverChallenge == null) {
                this.serverChallenge = NtlmEngineImpl.getRandomBytes(this.random);
            }
            return this.serverChallenge;
        }

        public byte[] getSessionKey() throws ConcreteElement {
            if (this.lmResponse == null) {
                this.lmResponse = NtlmEngineImpl.generateNonce(this.random);
            }
            return this.lmResponse;
        }

        public byte[] getClientChallenge() throws ConcreteElement {
            if (this.ntlmHash == null) {
                this.ntlmHash = NtlmEngineImpl.asciiBytes(this.user);
            }
            return this.ntlmHash;
        }

        public byte[] getServerChallenge() throws ConcreteElement {
            if (this.targetInfo == null) {
                this.targetInfo = NtlmEngineImpl.md5(this.getClientChallenge(), this.lmHash);
            }
            return this.targetInfo;
        }

        public byte[] getLmResponse() throws ConcreteElement {
            if (this.encryptedRandomSessionKey == null) {
                this.encryptedRandomSessionKey = NtlmEngineImpl.unicodeBytes(this.user);
            }
            return this.encryptedRandomSessionKey;
        }

        public byte[] getNtResponse() throws ConcreteElement {
            if (this.flags == null) {
                this.flags = NtlmEngineImpl.md5(this.getLmResponse(), this.lmHash);
            }
            return this.flags;
        }

        public byte[] getNtlmHash() throws ConcreteElement {
            if (this.type2Challenge == null) {
                this.type2Challenge = NtlmEngineImpl.hmacMd5WithKey(this.host, this.domain, this.getLmResponse());
            }
            return this.type2Challenge;
        }

        public byte[] getTargetInfo() throws ConcreteElement {
            if (this.type1Flags == null) {
                this.type1Flags = NtlmEngineImpl.hmacSha256WithKey(this.host, this.domain, this.getLmResponse());
            }
            return this.type1Flags;
        }

        public byte[] getEncryptedRandomSessionKey() {
            if (this.ntResponse == null) {
                long v1 = this.timestamp;
                v1 += 11644473600000L;
                v1 *= 10000L;
                this.ntResponse = new byte[8];
                for (int v3 = 0; v3 < 8; ++v3) {
                    this.ntResponse[v3] = (byte)v1;
                    v1 >>>= 8;
                }
            }
            return this.ntResponse;
        }

        public byte[] getFlagsBytes() throws ConcreteElement {
            if (this.signature == null) {
                this.signature = NtlmEngineImpl.makeSealedData(this.getNtHash(), this.sessionKey, this.getEncryptedRandomSessionKey());
            }
            return this.signature;
        }

        public byte[] getType1Flags() throws ConcreteElement {
            if (this.sealedData == null) {
                this.sealedData = NtlmEngineImpl.makeSignature(this.getTargetInfo(), this.lmHash, this.getFlagsBytes());
            }
            return this.sealedData;
        }

        public byte[] getType2Challenge() throws ConcreteElement {
            if (this.type3Response == null) {
                this.type3Response = NtlmEngineImpl.makeSignature(this.getNtlmHash(), this.lmHash, this.getLmHash());
            }
            return this.type3Response;
        }

        public byte[] getType3Response() throws ConcreteElement {
            if (this.signingKey == null) {
                this.signingKey = NtlmEngineImpl.computeHmacMd5(this.getLmResponse(), this.lmHash, this.getLmHash());
            }
            return this.signingKey;
        }

        public byte[] getSignature() throws ConcreteElement {
            if (this.sealingKey == null) {
                byte[] v1 = this.getLmHash();
                this.sealingKey = new byte[24];
                System.arraycopy(v1, 0, this.sealingKey, 0, v1.length);
                Arrays.fill(this.sealingKey, v1.length, this.sealingKey.length, (byte)0);
            }
            return this.sealingKey;
        }

        public byte[] getSealedData() throws ConcreteElement {
            if (this.sequenceBytes == null) {
                this.sequenceBytes = new byte[16];
                System.arraycopy(this.getClientChallenge(), 0, this.sequenceBytes, 0, 8);
                Arrays.fill(this.sequenceBytes, 8, 16, (byte)0);
            }
            return this.sequenceBytes;
        }

        public byte[] getSigningKey() throws ConcreteElement {
            if (this.hmacKey == null) {
                Rc4Cipher v1 = new Rc4Cipher();
                v1.setKey(this.getLmResponse());
                this.hmacKey = v1.encrypt();
            }
            return this.hmacKey;
        }

        public byte[] getSealingKey() throws ConcreteElement {
            if (this.exportedSessionKey == null) {
                byte[] v1 = this.getTargetInfo();
                byte[] v2 = new byte[16];
                System.arraycopy(this.getType1Flags(), 0, v2, 0, 16);
                this.exportedSessionKey = NtlmEngineImpl.xorBytes(v2, v1);
            }
            return this.exportedSessionKey;
        }

        public byte[] getSequenceBytes() throws ConcreteElement {
            if (this.keyExchangeKey == null) {
                byte[] v1 = this.getSignature();
                byte[] v2 = new byte[this.lmHash.length + v1.length];
                System.arraycopy(this.lmHash, 0, v2, 0, this.lmHash.length);
                System.arraycopy(v1, 0, v2, this.lmHash.length, v1.length);
                this.keyExchangeKey = NtlmEngineImpl.xorBytes(v2, this.getSigningKey());
            }
            return this.keyExchangeKey;
        }

        public byte[] getKeyExchangeKey() throws ConcreteElement {
            if (this.password != null) return this.password;
            try {
                byte[] v1 = new byte[14];
                System.arraycopy(this.getClientChallenge(), 0, v1, 0, 8);
                Arrays.fill(v1, 8, 14, (byte)-67);
                Key v2 = NtlmEngineImpl.makeDesKey(v1, 0);
                Key v3 = NtlmEngineImpl.makeDesKey(v1, 7);
                byte[] v4 = new byte[8];
                System.arraycopy(this.getServerChallenge(), 0, v4, 0, 8);
                Cipher v5 = Cipher.getInstance("DES/ECB/NoPadding");
                v5.init(1, v2);
                byte[] v6 = v5.doFinal(v4);
                v5 = Cipher.getInstance("DES/ECB/NoPadding");
                v5.init(1, v3);
                byte[] v7 = v5.doFinal(v4);
                this.password = new byte[16];
                System.arraycopy(v6, 0, this.password, 0, v6.length);
                System.arraycopy(v7, 0, this.password, v6.length, v7.length);
                return this.password;
            }
            catch (Exception v1) {
                throw new ConcreteElement(v1.getMessage(), v1);
            }
        }
    }
}
