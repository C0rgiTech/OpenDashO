package org.yaml.snakeyaml.reader;

import com.preemptive.dasho.CharacterClass;
import com.preemptive.dasho.ParseErrorLocation;
import java.io.IOException;
import java.util.Arrays;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.reader.ReaderException;

public class Reader {
    private String name = "'reader'";
    private final java.io.Reader stream;
    private int[] buffer = new int[0];
    private int bufferLength = 0;
    private int pointer = 0;
    private boolean eof;
    private int index = 0;
    private int line = 0;
    private int column = 0;
    private char[] rawBuffer;

    public Reader(java.io.Reader param1) {
        this.stream = param1;
        this.eof = false;
        this.rawBuffer = new char[1025];
    }

    public static boolean isPrintable(int param0) {
        if (param0 >= 32) {
            if (param0 <= 126) return true;
        }
        if (param0 == 9) return true;
        if (param0 == 10) return true;
        if (param0 == 13) return true;
        if (param0 == 133) return true;
        if (param0 >= 160) {
            if (param0 <= 55295) return true;
        }
        if (param0 >= 57344) {
            if (param0 <= 65533) return true;
        }
        if (param0 < 65536) return false;
        if (param0 <= 0x10FFFF) return true;
        return false;
    }

    public ParseErrorLocation getMark() {
        return new ParseErrorLocation(this.name, this.index, this.line, this.column, this.buffer, this.pointer);
    }

    public void forward() {
        this.forwardBy(1);
    }

   public void forwardBy(int param1) {
      for (int v2 = 0; v2 < param1 && this.hasMore(); v2++) {
         int v3 = this.buffer[this.pointer++];
         this.index++;
         if (!CharacterClass.LETTER.isIdentifierStart(v3) && (v3 != 13 || !this.hasMore() || this.buffer[this.pointer] == 10)) {
            if (v3 != 65279) {
               this.column++;
            }
         } else {
            this.line++;
            this.column = 0;
         }
      }
   }

    public int peek() {
        if (!this.hasMore()) return 0;
        int n = this.buffer[this.pointer];
        return n;
    }

    public int peekAt(int param1) {
        if (!this.isAvailable(param1)) return 0;
        int n = this.buffer[this.pointer + param1];
        return n;
    }

    public String prefix(int param1) {
        if (param1 == 0) {
            return "";
        }
        if (!this.isAvailable(param1)) {
            return new String(this.buffer, this.pointer, Math.min(param1, this.bufferLength - this.pointer));
        }
        return new String(this.buffer, this.pointer, param1);
    }

    public String consumePrefix(int param1) {
        String v2 = this.prefix(param1);
        this.pointer += param1;
        this.index += param1;
        this.column += param1;
        return v2;
    }

    private final boolean hasMore() {
        return this.isAvailable(0);
    }

    private final boolean isAvailable(int param1) {
        if (!this.eof && this.pointer + param1 >= this.bufferLength) {
            this.updateBuffer();
        }
        return this.pointer + param1 < this.bufferLength;
    }

    private final void updateBuffer() {
        try {
            int v1 = this.stream.read(this.rawBuffer, 0, 1024);
            if (v1 <= 0) {
                this.eof = true;
                return;
            }
            int v2 = this.bufferLength - this.pointer;
            this.buffer = Arrays.copyOfRange(this.buffer, this.pointer, this.bufferLength + v1);
            if (Character.isHighSurrogate(this.rawBuffer[v1 - 1])) {
                if (this.stream.read(this.rawBuffer, v1, 1) != -1) {
                    ++v1;
                } else {
                    this.eof = true;
                }
            }
            int v3 = 32;
            int v4 = 0;
            while (true) {
                if (v4 >= v1) {
                    this.bufferLength = v2;
                    this.pointer = 0;
                    if (v3 == 32) return;
                    throw new ReaderException(this.name, v2 - 1, v3, "special characters are not allowed");
                }
                int v5 = Character.codePointAt(this.rawBuffer, v4);
                this.buffer[v2] = v5;
                if (!Reader.isPrintable(v5)) {
                    v3 = v5;
                    v4 = v1;
                } else {
                    v4 += Character.charCount(v5);
                }
                ++v2;
            }
        }
        catch (IOException v1) {
            throw new YAMLException(v1);
        }
    }

    public int getColumn() {
        return this.column;
    }

    public int getIndex() {
        return this.index;
    }

    public int getLine() {
        return this.line;
    }
}

