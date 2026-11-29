package com.preemptive.dasho.support.io;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.EnumSet;

@Deprecated
public class LineSplitInputStream
extends BufferedInputStream {
    public boolean splitLines;
    public boolean includeLineEnding;
    private EnumSet<LineEnding> lineEndings = EnumSet.noneOf(LineEnding.class);

    public EnumSet<LineEnding> getLineEndings() {
        return this.lineEndings;
    }

    public LineSplitInputStream(InputStream param1) {
        super(param1);
    }

    public String getLineEnding() throws IOException {
        int v22 = 0;
        block9: {
            block8: {
                int v1 = 0;
                this.mark(this.buf.length);
                boolean bl = true;
                do {
                    if (!bl || (bl = false) || !true) {
                        if (v1 == 13) {
                            v22 = this.pos;
                            if (this.splitLines && this.pos < this.count) {
                                if (this.buf[this.pos] != 10) break block8;
                                this.lineEndings.add(LineEnding.CRLF);
                                ++this.pos;
                                break block9;
                            }
                            this.includeLineEnding = true;
                            break block9;
                        }
                        if (v1 == 10) {
                            if (!this.includeLineEnding) {
                                this.markpos = -1;
                                this.lineEndings.add(LineEnding.eField2);
                                return new String(this.buf, v22, this.pos - v22 - 1, StandardCharsets.UTF_8);
                            }
                            this.includeLineEnding = false;
                            this.splitLines = true;
                            ++this.markpos;
                            this.lineEndings.add(LineEnding.CRLF);
                        }
                    }
                    v1 = super.read();
                    if (this.markpos < 0) {
                        throw new IOException("Buffer size exceeded: no line terminator");
                    }
                    if (!this.includeLineEnding || v1 == 10) continue;
                    this.lineEndings.add(LineEnding.eField);
                } while (v1 != -1);
                this.markpos = -1;
                if (this.pos <= v22) {
                    return null;
                }
                this.lineEndings.add(LineEnding.EOF);
                return new String(this.buf, v22, this.pos - v22, StandardCharsets.UTF_8);
            }
            this.lineEndings.add(LineEnding.eField);
        }
        int v3 = this.markpos;
        this.markpos = -1;
        return new String(this.buf, v3, v22 - v3 - 1, StandardCharsets.UTF_8);
    }

    @Override
    public synchronized int read() throws IOException {
        int v1 = super.read();
        if (this.includeLineEnding) {
            this.includeLineEnding = false;
            if (this.splitLines && v1 == 10) {
                v1 = super.read();
            }
        }
        return v1;
    }

    @Override
    public synchronized int read(byte[] param1, int param2, int param3) throws IOException {
        int v4;
        block5: {
            block4: {
                if (!this.includeLineEnding || param3 <= 0) break block4;
                this.includeLineEnding = false;
                if (!this.splitLines) break block4;
                v4 = super.read();
                if (v4 == -1) {
                    return -1;
                }
                if (v4 != 10) break block5;
            }
            return super.read(param1, param2, param3);
        }
        param1[param2] = (byte)(0xFF & v4);
        return 1 + super.read(param1, param2 + 1, param3 - 1);
    }

    public static enum LineEnding {
        CRLF,
        eField2,
        eField,
        EOF;

    }
}
