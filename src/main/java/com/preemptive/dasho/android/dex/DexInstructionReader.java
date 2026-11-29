package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.support.text.CharDecoder;
import com.preemptive.dasho.android.dex.DexBuffer2;
import com.preemptive.dasho.support.logging.MessageException;
import com.preemptive.dasho.annotations.NonNull;

public class DexInstructionReader<T extends DexBuffer2> {
    @NonNull
    public final T constants;
    private int position;

    public DexInstructionReader(@NonNull T param1, int param2) {
        this.constants = param1;
        this.position = param2;
    }

    public int readByte() {
        return this.position;
    }

    public void seek(int param1) {
        this.position = param1;
    }

    public int readUnsignedByte() {
        int v3;
        int v1 = ((DexBuffer2)this.constants).baseOffset + this.position;
        byte[] v2 = ((DexBuffer2)this.constants).buf;
        if ((v3 = v2[v1++] & 0xFF) <= 127) {
            v3 = v3 << 25 >> 25;
        } else {
            int v4 = v2[v1++] & 0xFF;
            v3 = v3 & 0x7F | (v4 & 0x7F) << 7;
            if (v4 <= 127) {
                v3 = v3 << 18 >> 18;
            } else {
                v4 = v2[v1++] & 0xFF;
                v3 |= (v4 & 0x7F) << 14;
                if (v4 <= 127) {
                    v3 = v3 << 11 >> 11;
                } else {
                    v4 = v2[v1++] & 0xFF;
                    v3 |= (v4 & 0x7F) << 21;
                    if (v4 <= 127) {
                        v3 = v3 << 4 >> 4;
                    } else {
                        if ((v4 = v2[v1++] & 0xFF) > 127) {
                            throw new MessageException("Invalid sleb128 integer encountered at offset 0x%x", this.position);
                        }
                        v3 |= v4 << 28;
                    }
                }
            }
        }
        this.position = v1 - ((DexBuffer2)this.constants).baseOffset;
        return v3;
    }

    public int readShort() {
        return this.readInt(false);
    }

    private final int readInt(boolean param1) {
        int v4;
        int v2 = ((DexBuffer2)this.constants).baseOffset + this.position;
        byte[] v3 = ((DexBuffer2)this.constants).buf;
        if ((v4 = v3[v2++] & 0xFF) > 127) {
            int v5 = v3[v2++] & 0xFF;
            v4 = v4 & 0x7F | (v5 & 0x7F) << 7;
            if (v5 > 127) {
                v5 = v3[v2++] & 0xFF;
                v4 |= (v5 & 0x7F) << 14;
                if (v5 > 127) {
                    v5 = v3[v2++] & 0xFF;
                    v4 |= (v5 & 0x7F) << 21;
                    if (v5 > 127) {
                        if ((v5 = v3[v2++]) < 0) {
                            throw new MessageException("Invalid uleb128 integer encountered at offset 0x%x", this.position);
                        }
                        if ((v5 & 0xF) > 7 && !param1) {
                            throw new MessageException("Encountered valid uleb128 that is out of range at offset 0x%x", this.position);
                        }
                        v4 |= v5 << 28;
                    }
                }
            }
        }
        this.position = v2 - ((DexBuffer2)this.constants).baseOffset;
        return v4;
    }

    public int readVarInt() {
        return this.readInt(true);
    }

    public int readVarLong() {
        int v3;
        int v1 = ((DexBuffer2)this.constants).baseOffset + this.position;
        byte[] v2 = ((DexBuffer2)this.constants).buf;
        if ((v3 = v2[v1++] & 0xFF) > 127) {
            int v4 = v2[v1++] & 0xFF;
            v3 = v3 & 0x7F | (v4 & 0x7F) << 7;
            if (v4 > 127) {
                v4 = v2[v1++] & 0xFF;
                v3 |= (v4 & 0x7F) << 14;
                if (v4 > 127) {
                    v4 = v2[v1++] & 0xFF;
                    v3 |= (v4 & 0x7F) << 21;
                    if (v4 > 127) {
                        if ((v4 = v2[v1++]) < 0) {
                            throw new MessageException("Invalid uleb128 integer encountered at offset 0x%x", this.position);
                        }
                        v3 |= v4 << 28;
                    }
                }
            }
        }
        this.position = v1 - ((DexBuffer2)this.constants).baseOffset;
        return v3;
    }

    public void reset() {
        byte v3;
        int v1 = ((DexBuffer2)this.constants).baseOffset + this.position;
        byte[] v2 = ((DexBuffer2)this.constants).buf;
        if ((v3 = v2[v1++]) < 0 && (v3 = v2[v1++]) < 0 && (v3 = v2[v1++]) < 0 && (v3 = v2[v1++]) < 0 && (v3 = v2[v1++]) < 0) {
            throw new MessageException("Invalid uleb128 integer encountered at offset 0x%x", this.position);
        }
        this.position = v1 - ((DexBuffer2)this.constants).baseOffset;
    }

    public int readLong() {
        return ((DexBuffer2)this.constants).readUshort(this.position);
    }

    public int readUnsignedShort() {
        return ((DexBuffer2)this.constants).readByte(this.position);
    }

    public int readStringIndex() {
        int v1 = this.position;
        int v2 = ((DexBuffer2)this.constants).readByte(this.position);
        this.position = v1 + 1;
        return v2;
    }

    public int getPosition() {
        int v1 = this.position;
        int v2 = ((DexBuffer2)this.constants).readSByte(this.position);
        this.position = v1 + 1;
        return v2;
    }

    public void skipHeader() {
        ++this.position;
    }

    public void setPosition(int param1) {
        this.position += param1;
    }

    public int readIntAt(int param1) {
        int v4;
        int v2 = ((DexBuffer2)this.constants).baseOffset + this.position;
        byte[] v3 = ((DexBuffer2)this.constants).buf;
        switch (param1) {
            case 2: {
                v4 = v3[v2] & 0xFF | v3[v2 + 1] << 8;
                break;
            }
            default: {
                throw new MessageException("Invalid size %d for sized int at offset 0x%x", param1, this.position);
            }
            case 3: {
                v4 = v3[v2] & 0xFF | (v3[v2 + 1] & 0xFF) << 8 | v3[v2 + 2] << 16;
                break;
            }
            case 1: {
                v4 = v3[v2];
                break;
            }
            case 4: {
                v4 = v3[v2] & 0xFF | (v3[v2 + 1] & 0xFF) << 8 | (v3[v2 + 2] & 0xFF) << 16 | v3[v2 + 3] << 24;
            }
        }
        this.position = v2 + param1 - ((DexBuffer2)this.constants).baseOffset;
        return v4;
    }

    /*
     * Exception decompiling
     */
    public int readUnsignedShortAt(int param1) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         *
         * org.benf.cfr.reader.util.ConfusedCFRException: First case is not immediately after switch.
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op3rewriters.SwitchReplacer.examineSwitchContiguity(SwitchReplacer.java:442)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op3rewriters.SwitchReplacer.replaceRawSwitches(SwitchReplacer.java:94)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:517)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        int v4 = 0;
        int v2 = ((DexBuffer2)this.constants).baseOffset + this.position;
        byte[] v3 = ((DexBuffer2)this.constants).buf;
        switch (param1) {
            case 1: {
                v4 |= v3[v2] & 0xFF;
                break;
            }
            case 2: {
                v4 |= (v3[v2 + 1] & 0xFF) << 8;
                v4 |= v3[v2] & 0xFF;
                break;
            }
            case 3: {
                v4 |= (v3[v2 + 2] & 0xFF) << 16;
                v4 |= (v3[v2 + 1] & 0xFF) << 8;
                v4 |= v3[v2] & 0xFF;
                break;
            }
            case 4: {
                int v5 = v3[v2 + 3];
                if (v5 < 0) {
                    throw new MessageException("Encountered valid sized uint that is out of range at offset 0x%x", this.position);
                }
                v4 |= v5 << 24;
                v4 |= (v3[v2 + 2] & 0xFF) << 16;
                v4 |= (v3[v2 + 1] & 0xFF) << 8;
                v4 |= v3[v2] & 0xFF;
                break;
            }
            default: {
                throw new MessageException("Invalid size %d for sized uint at offset 0x%x", param1, this.position);
            }
        }
        this.position = v2 + param1 - ((DexBuffer2)this.constants).baseOffset;
        return v4;
    }

    public int readIndexAt(int param1) {
        int v4;
        int v2 = ((DexBuffer2)this.constants).baseOffset + this.position;
        byte[] v3 = ((DexBuffer2)this.constants).buf;
        switch (param1) {
            case 3: {
                v4 = (v3[v2] & 0xFF) << 8 | (v3[v2 + 1] & 0xFF) << 16 | v3[v2 + 2] << 24;
                break;
            }
            case 1: {
                v4 = v3[v2] << 24;
                break;
            }
            default: {
                throw new MessageException("Invalid size %d for sized, right extended int at offset 0x%x", param1, this.position);
            }
            case 4: {
                v4 = v3[v2] & 0xFF | (v3[v2 + 1] & 0xFF) << 8 | (v3[v2 + 2] & 0xFF) << 16 | v3[v2 + 3] << 24;
                break;
            }
            case 2: {
                v4 = (v3[v2] & 0xFF) << 16 | v3[v2 + 1] << 24;
            }
        }
        this.position = v2 + param1 - ((DexBuffer2)this.constants).baseOffset;
        return v4;
    }

    public long readLongAt(int param1) {
        long v4;
        int v2 = ((DexBuffer2)this.constants).baseOffset + this.position;
        byte[] v3 = ((DexBuffer2)this.constants).buf;
        switch (param1) {
            case 4: {
                v4 = ((long)v3[v2] & 0xFFL) << 32 | ((long)v3[v2 + 1] & 0xFFL) << 40 | ((long)v3[v2 + 2] & 0xFFL) << 48 | (long)v3[v2 + 3] << 56;
                break;
            }
            case 8: {
                v4 = (long)(v3[v2] & 0xFF | (v3[v2 + 1] & 0xFF) << 8 | (v3[v2 + 2] & 0xFF) << 16) | ((long)v3[v2 + 3] & 0xFFL) << 24 | ((long)v3[v2 + 4] & 0xFFL) << 32 | ((long)v3[v2 + 5] & 0xFFL) << 40 | ((long)v3[v2 + 6] & 0xFFL) << 48 | (long)v3[v2 + 7] << 56;
                break;
            }
            case 7: {
                v4 = (long)((v3[v2] & 0xFF) << 8 | (v3[v2 + 1] & 0xFF) << 16) | ((long)v3[v2 + 2] & 0xFFL) << 24 | ((long)v3[v2 + 3] & 0xFFL) << 32 | ((long)v3[v2 + 4] & 0xFFL) << 40 | ((long)v3[v2 + 5] & 0xFFL) << 48 | (long)v3[v2 + 6] << 56;
                break;
            }
            case 5: {
                v4 = ((long)v3[v2] & 0xFFL) << 24 | ((long)v3[v2 + 1] & 0xFFL) << 32 | ((long)v3[v2 + 2] & 0xFFL) << 40 | ((long)v3[v2 + 3] & 0xFFL) << 48 | (long)v3[v2 + 4] << 56;
                break;
            }
            default: {
                throw new MessageException("Invalid size %d for sized, right extended long at offset 0x%x", param1, this.position);
            }
            case 6: {
                v4 = (long)((v3[v2] & 0xFF) << 16) | ((long)v3[v2 + 1] & 0xFFL) << 24 | ((long)v3[v2 + 2] & 0xFFL) << 32 | ((long)v3[v2 + 3] & 0xFFL) << 40 | ((long)v3[v2 + 4] & 0xFFL) << 48 | (long)v3[v2 + 5] << 56;
                break;
            }
            case 3: {
                v4 = ((long)v3[v2] & 0xFFL) << 40 | ((long)v3[v2 + 1] & 0xFFL) << 48 | (long)v3[v2 + 2] << 56;
                break;
            }
            case 1: {
                v4 = (long)v3[v2] << 56;
                break;
            }
            case 2: {
                v4 = ((long)v3[v2] & 0xFFL) << 48 | (long)v3[v2 + 1] << 56;
            }
        }
        this.position = v2 + param1 - ((DexBuffer2)this.constants).baseOffset;
        return v4;
    }

   public long readWideAt(int param1) {
      int v2 = this.constants.baseOffset + this.position;
      var v3 = this.constants.buf;
      long v4;
      switch (param1) {
         case 1:
            v4 = v3[v2];
            break;
         case 2:
            v4 = v3[v2] & 255 | v3[v2 + 1] << 8;
            break;
         case 3:
            v4 = v3[v2] & 255 | (v3[v2 + 1] & 255) << 8 | v3[v2 + 2] << 16;
            break;
         case 4:
            v4 = v3[v2] & 255 | (v3[v2 + 1] & 255) << 8 | (v3[v2 + 2] & 255) << 16 | (long)v3[v2 + 3] << 24;
            break;
         case 5:
            v4 = v3[v2] & 255 | (v3[v2 + 1] & 255) << 8 | (v3[v2 + 2] & 255) << 16 | (v3[v2 + 3] & 255L) << 24 | (long)v3[v2 + 4] << 32;
            break;
         case 6:
            v4 = v3[v2] & 255 | (v3[v2 + 1] & 255) << 8 | (v3[v2 + 2] & 255) << 16
               | (v3[v2 + 3] & 255L) << 24
               | (v3[v2 + 4] & 255L) << 32
               | (long)v3[v2 + 5] << 40;
            break;
         case 7:
            v4 = v3[v2] & 255 | (v3[v2 + 1] & 255) << 8 | (v3[v2 + 2] & 255) << 16
               | (v3[v2 + 3] & 255L) << 24
               | (v3[v2 + 4] & 255L) << 32
               | (v3[v2 + 5] & 255L) << 40
               | (long)v3[v2 + 6] << 48;
            break;
         case 8:
            v4 = v3[v2] & 255 | (v3[v2 + 1] & 255) << 8 | (v3[v2 + 2] & 255) << 16
               | (v3[v2 + 3] & 255L) << 24
               | (v3[v2 + 4] & 255L) << 32
               | (v3[v2 + 5] & 255L) << 40
               | (v3[v2 + 6] & 255L) << 48
               | (long)v3[v2 + 7] << 56;
            break;
         default:
            throw new MessageException("Invalid size %d for sized long at offset 0x%x", param1, this.position);
      }

      this.position = v2 + param1 - this.constants.baseOffset;
      return v4;
   }

    public String readStringAt(int param1) {
        int[] v2 = new int[1];
        String v3 = CharDecoder.decode(((DexBuffer2)this.constants).buf, ((DexBuffer2)this.constants).baseOffset + this.position, param1, v2);
        this.position += 0;
        return v3;
    }
}
