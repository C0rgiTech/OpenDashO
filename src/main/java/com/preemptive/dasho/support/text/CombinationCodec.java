package com.preemptive.dasho.support.text;

import com.preemptive.dasho.support.crypto.AesCipherHelper;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.exception.DashOException;
import java.io.OutputStream;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.SortedSet;
import java.util.TreeSet;

public class CombinationCodec {
    private final TextCodec2 licenseKey;
    private final AesCipherHelper license;
    public LogPrintStream log = new LogPrintStream((OutputStream)System.out, System.err);
    private static BigInteger[] FACTORIALS = new BigInteger[1000];

    public CombinationCodec(TextCodec2 param1, AesCipherHelper param2) {
        this.licenseKey = param1;
        this.license = param2;
    }

    public ArrayList<String> encodeItems(byte[] param1, ArrayList<String> param2) {
        Collections.sort(param2);
        ArrayList<String> v3 = new ArrayList<String>();
        ArrayList<String> v4 = new ArrayList<String>();
        boolean v5 = false;
        var v6 = param2.iterator();
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                if (v3.size() == 999) {
                    v5 = true;
                }
            }
            if (!v6.hasNext()) {
                BigInteger v10 = new BigInteger(param1);
                ArrayList<String> v11 = CombinationCodec.fromIndices(CombinationCodec.toIndexArray(v10, v3.size()), v3);
                if (v4.size() <= 0) return v11;
                Collections.shuffle(v4);
                v11.addAll(v4);
                return v11;
            }
            String v8 = v6.next();
            if (v5) {
                v4.add(v8);
                continue;
            }
            v3.add(v8);
        }
    }

    public final String encode(ArrayList<String> param1) throws DashOException {
        ArrayList<String> v2 = null;
        if (param1.size() >= 1000) {
            v2 = new ArrayList();
            for (int v3 = 0; v3 < 999; ++v3) {
                v2.add(param1.get(v3));
            }
        } else {
            v2 = param1;
        }
        return this.toBase64(CombinationCodec.toBigInteger(CombinationCodec.toIndices(v2)).toByteArray());
    }

    public int getByteLength(int param1) {
        if (param1 >= 1000) {
            param1 = 999;
        }
        BigInteger v2 = FACTORIALS[param1];
        int v3 = 0;
        while ((v2 = v2.shiftRight(1)).compareTo(BigInteger.valueOf(1L)) >= 0) {
            ++v3;
        }
        return v3 / 8;
    }

    private static int[] toIndexArray(BigInteger param0, int param1) {
        int[] v2 = new int[param1];
        int v3 = v2.length - 1;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                v3 += -1;
            }
            if (v3 < 0) {
                return v2;
            }
            if (FACTORIALS[v3].compareTo(param0) > 0) continue;
            v2[v3] = param0.divide(FACTORIALS[v3]).intValue();
            param0 = param0.mod(FACTORIALS[v3]);
        }
    }

    private static ArrayList<String> fromIndices(int[] param0, ArrayList<String> param1) {
        ArrayList<String> v2 = new ArrayList<String>();
        int v3 = param0.length - 1;
        while (v3 >= 0) {
            v2.add(param1.remove(param0[v3]));
            v3 += -1;
        }
        return v2;
    }

    private static int[] toIndices(ArrayList<String> param0) {
        TreeSet<String> v1 = new TreeSet<String>();
        int v2 = param0.size();
        int[] v3 = new int[v2];
        for (int v4 = v2 - 1; v4 >= 0; v4 += -1) {
            String v5 = param0.get(v4);
            v1.add(v5);
            SortedSet<String> v6 = v1.headSet(v5);
            v3[v4] = v6.size();
        }
        return v3;
    }

    private static BigInteger toBigInteger(int[] param0) {
        BigInteger v1 = BigInteger.valueOf(0L);
        int v2 = param0.length - 1;
        while (v2 >= 0) {
            if (param0[v2] != 0) {
                v1 = v1.add(FACTORIALS[param0.length - v2 - 1].multiply(BigInteger.valueOf(param0[v2])));
            }
            v2 += -1;
        }
        return v1;
    }

    public byte[] decodeBytes(String param1, int param2, boolean param3, int[] param4) {
        byte[] v8;
        byte[] v5 = this.licenseKey.encode(param1);
        byte v6 = (byte)(0x10 | (byte)(this.licenseKey.getCode() << 1));
        byte v7 = this.license == null ? (byte)0 : 1;
        v6 = (byte)(v6 | v7);
        if (this.license != null) {
            byte[] v9 = this.license.decrypt(v5);
            v8 = new byte[v9.length + 1];
            v8[0] = v6;
            int v11 = param2 % 16 > 0 ? param2 / 16 * 16 - v9.length : param2 - v8.length;
            if (v11 < 0) {
                param4[0] = param4[0] - v11;
                if (!param3) return null;
                int v12 = ((-v11 << 3) + 1) / this.licenseKey.getEncodingKind();
                if (v12 >= param1.length()) return null;
                String v13 = param1.substring(0, param1.length() - v12);
                return this.decodeBytes(v13, param2, true, param4);
            }
            System.arraycopy(v9, 0, v8, 1, v9.length);
            return v8;
        }
        v8 = new byte[v5.length + 1];
        v8[0] = v6;
        int v9 = param2 - v8.length;
        if (v9 >= 0) {
            System.arraycopy(v5, 0, v8, 1, v5.length);
            return v8;
        }
        param4[0] = param4[0] - v9;
        if (!param3) return null;
        int v10 = ((-v9 << 3) + 1) / this.licenseKey.getEncodingKind();
        if (v10 >= param1.length()) return null;
        String v11 = param1.substring(0, param1.length() - v10);
        return this.decodeBytes(v11, param2, true, param4);
    }

    public String toBase64(byte[] param1) throws DashOException {
        byte[] v7;
        if (param1.length <= 1) {
            return "";
        }
        byte v2 = param1[0];
        int v3 = (v2 & 0x7F) >> 4;
        byte v4 = (byte)(v2 & 1);
        int v5 = (v2 & 0xE) >> 1;
        if (v3 != 1) {
            throw new DashOException("The watermark string cannot be recovered. This module may not have a watermark.");
        }
        TextCodec2 v6 = TextCodec2.forCode(v5);
        if (v6 == null) {
            throw new DashOException("Character encoding with id " + v5 + " is not defined in this version. ");
        }
        if (v4 != 1) {
            v7 = new byte[param1.length - 1];
            System.arraycopy(param1, 1, v7, 0, v7.length);
            return v6.decode(v7).trim();
        }
        if (this.license == null) {
            throw new DashOException("The watermark string is encrypted but no passphrase has been specified.");
        }
        try {
            byte[] v8 = new byte[param1.length - 1];
            System.arraycopy(param1, 1, v8, 0, param1.length - 1);
            v7 = this.license.encrypt(v8);
            return v6.decode(v7).trim();
        }
        catch (Exception v8) {
            throw new DashOException("Could not decrypt watermark. Check your passphrase.", v8);
        }
    }

    static {
        CombinationCodec.FACTORIALS[0] = BigInteger.valueOf(1L);
        BigInteger v0 = new BigInteger(new byte[]{1});
        int v1 = 1;
        while (v1 < 1000) {
            CombinationCodec.FACTORIALS[v1] = v0 = v0.multiply(BigInteger.valueOf(v1));
            ++v1;
        }
    }
}
