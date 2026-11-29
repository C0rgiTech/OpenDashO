package com.preemptive.dasho.support.crypto;

import com.preemptive.dasho.support.text.BaseNCodec;
import com.preemptive.dasho.support.text.CharsetUtils;
import com.preemptive.dasho.support.logging.ParsingMode;

public class Base64
extends BaseNCodec {
    private static final byte[] STANDARD_ENCODE_TABLE = new byte[]{65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 43, 47};
    private static final byte[] URL_SAFE_ENCODE_TABLE = new byte[]{65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 45, 95};
    private static final byte[] STANDARD_DECODE_TABLE = new byte[]{-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 62, -1, 62, -1, 63, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61, -1, -1, -1, -1, -1, -1, -1, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, -1, -1, -1, -1, 63, -1, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51};
    private final byte[] encodeTable;
    private final byte[] decodeTable = STANDARD_DECODE_TABLE;
    private final byte[] urlSafeDecodeTable;
    private final int lineSeparatorLength;
    private final int chunkSize;

    public static byte[] encodeBase64(byte[] param0) {
        return new Base64().encode(param0);
    }

    public static byte[] encodeBase64UrlSafe(byte[] param0) {
        return Base64.encodeBase64Chunked(param0, false);
    }

    public static byte[] encodeBase64Chunked(byte[] param0, boolean param1) {
        return Base64.encodeBase64WithUrlSafe(param0, param1, false);
    }

    public static byte[] encodeBase64WithUrlSafe(byte[] param0, boolean param1, boolean param2) {
        return Base64.encodeWithLineLength(param0, param1, param2, Integer.MAX_VALUE);
    }

    public static byte[] encodeWithLineLength(byte[] param0, boolean param1, boolean param2, int param3) {
        if (param0 == null) return param0;
        if (param0.length == 0) {
            return param0;
        }
        Base64 v4 = param1 ? new Base64(param2) : new Base64(0, CRLF, param2);
        long v5 = v4.getEncodedLengthOf(param0);
        if (v5 <= (long)param3) return v4.decodeBytes(param0);
        throw new IllegalArgumentException("Input array too big, the output array would be bigger (" + v5 + ") than the specified maximum size of " + param3);
    }

    public Base64() {
        this(0);
    }

    public Base64(boolean param1) {
        this(76, CRLF, param1);
    }

    public Base64(int param1) {
        this(param1, CRLF);
    }

    public Base64(int param1, byte[] param2) {
        this(param1, param2, false);
    }

    public Base64(int param1, byte[] param2, boolean param3) {
        this(param1, param2, param3, DEFAULT_CODEC_POLICY);
    }

    public Base64(int param1, byte[] param2, boolean param3, ParsingMode param4) {
        super(3, 4, param1, param2 == null ? 0 : param2.length, (byte)61, param4);
        if (param2 != null) {
            if (this.containsAlphabetOrPad(param2)) {
                String v5 = CharsetUtils.fromUtf8(param2);
                throw new IllegalArgumentException("lineSeparator must not contain base64 characters: [" + v5 + "]");
            }
            if (param1 > 0) {
                this.chunkSize = 4 + param2.length;
                this.urlSafeDecodeTable = new byte[param2.length];
                System.arraycopy(param2, 0, this.urlSafeDecodeTable, 0, param2.length);
            } else {
                this.chunkSize = 4;
                this.urlSafeDecodeTable = null;
            }
        } else {
            this.chunkSize = 4;
            this.urlSafeDecodeTable = null;
        }
        this.lineSeparatorLength = this.chunkSize - 1;
        this.encodeTable = param3 ? URL_SAFE_ENCODE_TABLE : STANDARD_ENCODE_TABLE;
    }

    @Override
    public final void decode(byte[] param1, int param2, int param3, BaseNCodec.CodecContext param4) {
        block11: {
            byte v7 = 0;
            if (param4.eof) {
                return;
            }
            if (param3 < 0) {
                param4.eof = true;
            }
            int v5 = 0;
            boolean bl = true;
            byte[] v6 = this.encodeToBuffer(this.lineSeparatorLength, param4);
            do {
                if (!bl || (bl = false) || !true) {
                    byte v8;
                    if (v7 >= 0 && v7 < STANDARD_DECODE_TABLE.length && (v8 = STANDARD_DECODE_TABLE[v7]) >= 0) {
                        param4.padCount = (param4.padCount + 1) % 4;
                        param4.modulus = (param4.modulus << 6) + v8;
                        if (param4.padCount == 0) {
                            v6[param4.currentLinePos++] = (byte)(param4.modulus >> 16 & 0xFF);
                            v6[param4.currentLinePos++] = (byte)(param4.modulus >> 8 & 0xFF);
                            v6[param4.currentLinePos++] = (byte)(param4.modulus & 0xFF);
                        }
                    }
                    ++v5;
                }
                if (v5 >= param3) break block11;
            } while ((v7 = param1[param2++]) != this.PAD);
            param4.eof = true;
        }
        if (!param4.eof) return;
        if (param4.padCount == 0) return;
        byte[] v5 = this.encodeToBuffer(this.lineSeparatorLength, param4);
        switch (param4.padCount) {
            case 2: {
                this.decodeChunk(15, param4);
                param4.modulus >>= 4;
                v5[param4.currentLinePos++] = (byte)(param4.modulus & 0xFF);
                return;
            }
            case 1: {
                this.reset();
                return;
            }
            default: {
                throw new IllegalStateException("Impossible modulus " + param4.padCount);
            }
            case 3:
        }
        this.decodeChunk(3, param4);
        param4.modulus >>= 2;
        v5[param4.currentLinePos++] = (byte)(param4.modulus >> 8 & 0xFF);
        v5[param4.currentLinePos++] = (byte)(param4.modulus & 0xFF);
    }

    @Override
   public final void encodeContext(byte[] param1, int param2, int param3, BaseNCodec.CodecContext param4) {
      if (!param4.eof) {
         if (param3 < 0) {
            param4.eof = true;
            if (0 == param4.padCount && this.lineLength == 0) {
               return;
            }

            var v5 = this.encodeToBuffer(this.chunkSize, param4);
            var v6 = param4.currentLinePos;
            switch (param4.padCount) {
               case 0:
                  break;
               case 1:
                  v5[param4.currentLinePos++] = this.encodeTable[param4.modulus >> 2 & 63];
                  v5[param4.currentLinePos++] = this.encodeTable[param4.modulus << 4 & 63];
                  if (this.encodeTable == STANDARD_ENCODE_TABLE) {
                     v5[param4.currentLinePos++] = this.PAD;
                     v5[param4.currentLinePos++] = this.PAD;
                  }
                  break;
               case 2:
                  v5[param4.currentLinePos++] = this.encodeTable[param4.modulus >> 10 & 63];
                  v5[param4.currentLinePos++] = this.encodeTable[param4.modulus >> 4 & 63];
                  v5[param4.currentLinePos++] = this.encodeTable[param4.modulus << 2 & 63];
                  if (this.encodeTable == STANDARD_ENCODE_TABLE) {
                     v5[param4.currentLinePos++] = this.PAD;
                  }
                  break;
               default:
                  throw new IllegalStateException("Impossible modulus " + param4.padCount);
            }

            param4.readPos = param4.readPos + (param4.currentLinePos - v6);
            if (this.lineLength > 0 && param4.readPos > 0) {
               System.arraycopy(this.urlSafeDecodeTable, 0, v5, param4.currentLinePos, this.urlSafeDecodeTable.length);
               param4.currentLinePos = param4.currentLinePos + this.urlSafeDecodeTable.length;
            }
         } else {
            for (int var8 = 0; var8 < param3; var8++) {
               var var9 = this.encodeToBuffer(this.chunkSize, param4);
               param4.padCount = (param4.padCount + 1) % 3;
               int v7 = param1[param2++];
               if (v7 < 0) {
                  v7 += 256;
               }

               param4.modulus = (param4.modulus << 8) + v7;
               if (0 == param4.padCount) {
                  var9[param4.currentLinePos++] = this.encodeTable[param4.modulus >> 18 & 63];
                  var9[param4.currentLinePos++] = this.encodeTable[param4.modulus >> 12 & 63];
                  var9[param4.currentLinePos++] = this.encodeTable[param4.modulus >> 6 & 63];
                  var9[param4.currentLinePos++] = this.encodeTable[param4.modulus & 63];
                  param4.readPos += 4;
                  if (this.lineLength > 0 && this.lineLength <= param4.readPos) {
                     System.arraycopy(this.urlSafeDecodeTable, 0, var9, param4.currentLinePos, this.urlSafeDecodeTable.length);
                     param4.currentLinePos = param4.currentLinePos + this.urlSafeDecodeTable.length;
                     param4.readPos = 0;
                  }
               }
            }
         }
      }
   }

    @Override
    public boolean isInAlphabet(byte param1) {
        return param1 >= 0 && param1 < this.decodeTable.length && this.decodeTable[param1] != -1;
    }

    private final void decodeChunk(int param1, BaseNCodec.CodecContext param2) {
        if (this.isStrictDecoding() && (param2.modulus & param1) != 0) {
            throw new IllegalArgumentException("Strict decoding: Last encoded character (before the paddings if any) is a valid base 64 alphabet but not a possible encoding. Expected the discarded bits from the character to be zero.");
        }
    }

    private final void reset() {
        if (this.isStrictDecoding()) {
            throw new IllegalArgumentException("Strict decoding: Last encoded character (before the paddings if any) is a valid base 64 alphabet but not a possible encoding. Decoding requires at least two trailing 6-bit characters to create bytes.");
        }
    }
}
