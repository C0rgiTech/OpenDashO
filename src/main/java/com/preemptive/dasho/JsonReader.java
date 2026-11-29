package com.preemptive.dasho;

import com.preemptive.dasho.FileProcessingException;
import com.preemptive.dasho.JsonReaderHelper;
import com.preemptive.dasho.JsonToken;
import com.preemptive.dasho.JsonTreeReader;
import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.io.Reader;
import java.util.Arrays;

public class JsonReader
implements Closeable {
    private final Reader readerField;
    private boolean lenient = false;
    private final char[] buffer = new char[1024];
    private int pos = 0;
    private int limit = 0;
    private int lineNumber = 0;
    private int lineStart = 0;
    public int peeked = 0;
    private long peekedLong;
    private int peekedNumberType;
    private String peekedString;
    private int[] stack = new int[32];
    private int stackSize = 0;
    private String[] pathNames;
    private int[] pathIndices;

    public JsonReader(Reader param1) {
        this.stack[this.stackSize++] = 6;
        this.pathNames = new String[32];
        this.pathIndices = new int[32];
        if (param1 == null) {
            throw new NullPointerException("in == null");
        }
        this.readerField = param1;
    }

    public final void setLenient(boolean param1) {
        this.lenient = param1;
    }

    public final boolean isLenient() {
        return this.lenient;
    }

    public void beginArray() throws IOException {
        int v1 = this.peeked;
        if (v1 == 0) {
            v1 = this.doPeek();
        }
        if (v1 == 3) {
            this.push(1);
            this.pathIndices[this.stackSize - 1] = 0;
            this.peeked = 0;
            return;
        }
        throw new IllegalStateException("Expected BEGIN_ARRAY but was " + (Object)((Object)this.peek()) + this.getLocationString());
    }

    public void endArray() throws IOException {
        int v1 = this.peeked;
        if (v1 == 0) {
            v1 = this.doPeek();
        }
        if (v1 == 4) {
            --this.stackSize;
            int n = this.stackSize - 1;
            this.pathIndices[n] = this.pathIndices[n] + 1;
            this.peeked = 0;
            return;
        }
        throw new IllegalStateException("Expected END_ARRAY but was " + (Object)((Object)this.peek()) + this.getLocationString());
    }

    public void beginObject() throws IOException {
        int v1 = this.peeked;
        if (v1 == 0) {
            v1 = this.doPeek();
        }
        if (v1 != 1) {
            throw new IllegalStateException("Expected BEGIN_OBJECT but was " + (Object)((Object)this.peek()) + this.getLocationString());
        }
        this.push(3);
        this.peeked = 0;
    }

    public void endObject() throws IOException {
        int v1 = this.peeked;
        if (v1 == 0) {
            v1 = this.doPeek();
        }
        if (v1 == 2) {
            --this.stackSize;
            this.pathNames[this.stackSize] = null;
            int n = this.stackSize - 1;
            this.pathIndices[n] = this.pathIndices[n] + 1;
            this.peeked = 0;
            return;
        }
        throw new IllegalStateException("Expected END_OBJECT but was " + (Object)((Object)this.peek()) + this.getLocationString());
    }

    public boolean hasNext() throws IOException {
        int v1 = this.peeked;
        if (v1 == 0) {
            v1 = this.doPeek();
        }
        return v1 != 2 && v1 != 4;
    }

    public JsonToken peek() throws IOException {
        int v1 = this.peeked;
        if (v1 == 0) {
            v1 = this.doPeek();
        }
        switch (v1) {
            case 17: {
                return JsonToken.END_DOCUMENT;
            }
            case 5: 
            case 6: {
                return JsonToken.BOOLEAN;
            }
            case 1: {
                return JsonToken.BEGIN_OBJECT;
            }
            default: {
                throw new AssertionError();
            }
            case 2: {
                return JsonToken.END_OBJECT;
            }
            case 7: {
                return JsonToken.NULL;
            }
            case 4: {
                return JsonToken.END_ARRAY;
            }
            case 12: 
            case 13: 
            case 14: {
                return JsonToken.NAME;
            }
            case 15: 
            case 16: {
                return JsonToken.NUMBER;
            }
            case 3: {
                return JsonToken.BEGIN_ARRAY;
            }
            case 8: 
            case 9: 
            case 10: 
            case 11: 
        }
        return JsonToken.STRING;
    }

    /*
     * Exception decompiling
     */
    public final int doPeek() throws IOException {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Extractable last case doesn't follow previous, and can't clone.
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op3rewriters.SwitchReplacer.examineSwitchContiguity(SwitchReplacer.java:611)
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
        int v1 = this.stack[this.stackSize - 1];
        if (v1 == 1) {
            this.stack[this.stackSize - 1] = 2;
        }
        else if (v1 == 2) {
            int v9 = this.nextNonWhitespace(true);
            switch (v9) {
                case 44: {
                    break;
                }
                case 59: {
                    this.checkLenient();
                    break;
                }
                case 93: {
                    return this.peeked = 4;
                }
                default: {
                    throw this.syntaxError("Unterminated array");
                }
            }
        }
        else {
            if (v1 == 3 || v1 == 5) {
                this.stack[this.stackSize - 1] = 4;
                if (v1 == 5) {
                    int v7 = this.nextNonWhitespace(true);
                    switch (v7) {
                        case 44: {
                            break;
                        }
                        case 59: {
                            this.checkLenient();
                            break;
                        }
                        case 125: {
                            return this.peeked = 2;
                        }
                        default: {
                            throw this.syntaxError("Unterminated object");
                        }
                    }
                }
                int v8 = this.nextNonWhitespace(true);
                switch (v8) {
                    case 34: {
                        return this.peeked = 13;
                    }
                    case 39: {
                        this.checkLenient();
                        return this.peeked = 12;
                    }
                    case 125: {
                        if (v1 != 5) {
                            return this.peeked = 2;
                        }
                        throw this.syntaxError("Expected name");
                    }
                    default: {
                        this.checkLenient();
                        this.pos--;
                        if (this.isLiteral((char)v8)) {
                            return this.peeked = 14;
                        }
                        throw this.syntaxError("Expected name");
                    }
                }
            }
            if (v1 == 4) {
                this.stack[this.stackSize - 1] = 5;
                int v2 = this.nextNonWhitespace(true);
                switch (v2) {
                    case 58: {
                        break;
                    }
                    case 61: {
                        this.checkLenient();
                        if ((this.pos < this.limit || this.fillBuffer(1)) && this.buffer[this.pos] == '>') {
                            this.pos++;
                        }
                        break;
                    }
                    default: {
                        throw this.syntaxError("Expected ':'");
                    }
                }
            }
            else if (v1 == 6) {
                if (this.lenient) {
                    this.consumeNonExecutePrefix();
                }
                this.stack[this.stackSize - 1] = 7;
            }
            else if (v1 == 7) {
                int v6 = this.nextNonWhitespace(false);
                if (v6 == -1) {
                    return this.peeked = 17;
                }
                this.checkLenient();
                this.pos--;
            }
            else if (v1 == 8) {
                throw new IllegalStateException("JsonReader is closed");
            }
        }
        int v10 = this.nextNonWhitespace(true);
        switch (v10) {
            case 34: {
                return this.peeked = 9;
            }
            case 39: {
                this.checkLenient();
                return this.peeked = 8;
            }
            case 91: {
                return this.peeked = 3;
            }
            case 93: {
                if (v1 == 1) {
                    return this.peeked = 4;
                }
            }
            case 44: 
            case 59: {
                if (v1 != 1 && v1 != 2) {
                    throw this.syntaxError("Unexpected value");
                }
                this.checkLenient();
                this.pos--;
                return this.peeked = 7;
            }
            case 123: {
                return this.peeked = 1;
            }
            default: {
                this.pos--;
                int v3 = this.peekKeyword();
                if (v3 != 0) {
                    return v3;
                }
                v3 = this.peekNumber();
                if (v3 != 0) {
                    return v3;
                }
                if (!this.isLiteral(this.buffer[this.pos])) {
                    throw this.syntaxError("Expected value");
                }
                this.checkLenient();
                return this.peeked = 10;
            }
        }
    }

   private final int peekKeyword() throws IOException {
      int v1 = this.buffer[this.pos];
      String v2;
      String v3;
      byte v4;
      if (v1 == 't' || v1 == 'T') {
         v2 = "true";
         v3 = "TRUE";
         v4 = 5;
      } else if (v1 != 'f' && v1 != 'F') {
         if (v1 != 'n' && v1 != 'N') {
            return 0;
         }

         v2 = "null";
         v3 = "NULL";
         v4 = 7;
      } else {
         v2 = "false";
         v3 = "FALSE";
         v4 = 6;
      }

      int v5 = v2.length();

      for (int v6 = 1; v6 < v5; v6++) {
         if (this.pos + v6 >= this.limit && !this.fillBuffer(v6 + 1)) {
            return 0;
         }

         v1 = this.buffer[this.pos + v6];
         if (v1 != v2.charAt(v6) && v1 != v3.charAt(v6)) {
            return 0;
         }
      }

      if ((this.pos + v5 < this.limit || this.fillBuffer(v5 + 1)) && this.isLiteral(this.buffer[this.pos + v5])) {
         return 0;
      } else {
         this.pos += v5;
         this.peeked = v4;
         return v4;
      }
   }

   private final int peekNumber() throws IOException {
      var v1 = this.buffer;
      int v2 = this.pos;
      int v3 = this.limit;
      long v4 = 0L;
      boolean v6 = false;
      boolean v7 = true;
      int v8 = 0;
      int v9 = 0;

      label140:
      while (true) {
         if (v2 + v9 == v3) {
            if (v9 == v1.length) {
               return 0;
            }

            if (!this.fillBuffer(v9 + 1)) {
               break;
            }

            v2 = this.pos;
            v3 = this.limit;
         }

         char v10 = v1[v2 + v9];
         switch (v10) {
            case '+':
               if (v8 != 5) {
                  return 0;
               }

               v8 = 6;
               break;
            case '-':
               if (v8 == 0) {
                  v6 = true;
                  v8 = 1;
               } else {
                  if (v8 != 5) {
                     return 0;
                  }

                  v8 = 6;
               }
               break;
            case '.':
               if (v8 != 2) {
                  return 0;
               }

               v8 = 3;
               break;
            case 'E':
            case 'e':
               if (v8 != 2 && v8 != 4) {
                  return 0;
               }

               v8 = 5;
               break;
            default:
               if (v10 < '0' || v10 > '9') {
                  if (this.isLiteral(v10)) {
                     return 0;
                  }
                  break label140;
               }

               if (v8 == 1 || v8 == 0) {
                  v4 = -(v10 - '0');
                  v8 = 2;
               } else if (v8 == 2) {
                  if (v4 == 0L) {
                     return 0;
                  }

                  long v11 = v4 * 10L - (v10 - '0');
                  v7 &= v4 > -922337203685477580L || v4 == -922337203685477580L && v11 < v4;
                  v4 = v11;
               } else if (v8 == 3) {
                  v8 = 4;
               } else if (v8 == 5 || v8 == 6) {
                  v8 = 7;
               }
         }

         v9++;
      }

      if (v8 != 2 || !v7 || v4 == Long.MIN_VALUE && !v6 || v4 == 0L && v6) {
         if (v8 != 2 && v8 != 4 && v8 != 7) {
            return 0;
         } else {
            this.peekedNumberType = v9;
            this.peeked = 16;
            return 16;
         }
      } else {
         this.peekedLong = v6 ? v4 : -v4;
         this.pos += v9;
         return this.peeked = 15;
      }
   }

    private final boolean isLiteral(char param1) throws IOException {
        switch (param1) {
            default: {
                return true;
            }
            case '#': 
            case '/': 
            case ';': 
            case '=': 
            case '\\': {
                this.checkLenient();
            }
            case '\t': 
            case '\n': 
            case '\f': 
            case '\r': 
            case ' ': 
            case ',': 
            case ':': 
            case '[': 
            case ']': 
            case '{': 
            case '}': 
        }
        return false;
    }

    public String nextName() throws IOException {
        String v2;
        int v1 = this.peeked;
        if (v1 == 0) {
            v1 = this.doPeek();
        }
        if (v1 == 14) {
            v2 = this.nextUnquotedValue();
        } else if (v1 == 12) {
            v2 = this.nextQuotedValue('\'');
        } else {
            if (v1 != 13) {
                throw new IllegalStateException("Expected a name but was " + (Object)((Object)this.peek()) + this.getLocationString());
            }
            v2 = this.nextQuotedValue('\"');
        }
        this.peeked = 0;
        this.pathNames[this.stackSize - 1] = v2;
        return v2;
    }

    public String nextString() throws IOException {
        String v2;
        int v1 = this.peeked;
        if (v1 == 0) {
            v1 = this.doPeek();
        }
        if (v1 == 10) {
            v2 = this.nextUnquotedValue();
        } else if (v1 == 8) {
            v2 = this.nextQuotedValue('\'');
        } else if (v1 == 9) {
            v2 = this.nextQuotedValue('\"');
        } else if (v1 == 11) {
            v2 = this.peekedString;
            this.peekedString = null;
        } else if (v1 == 15) {
            v2 = Long.toString(this.peekedLong);
        } else {
            if (v1 != 16) {
                throw new IllegalStateException("Expected a string but was " + (Object)((Object)this.peek()) + this.getLocationString());
            }
            v2 = new String(this.buffer, this.pos, this.peekedNumberType);
            this.pos += this.peekedNumberType;
        }
        this.peeked = 0;
        int n = this.stackSize - 1;
        this.pathIndices[n] = this.pathIndices[n] + 1;
        return v2;
    }

    public boolean nextBoolean() throws IOException {
        int v1 = this.peeked;
        if (v1 == 0) {
            v1 = this.doPeek();
        }
        if (v1 == 5) {
            this.peeked = 0;
            int n = this.stackSize - 1;
            this.pathIndices[n] = this.pathIndices[n] + 1;
            return true;
        }
        if (v1 == 6) {
            this.peeked = 0;
            int n = this.stackSize - 1;
            this.pathIndices[n] = this.pathIndices[n] + 1;
            return false;
        }
        throw new IllegalStateException("Expected a boolean but was " + (Object)((Object)this.peek()) + this.getLocationString());
    }

    public void nextNull() throws IOException {
        int v1 = this.peeked;
        if (v1 == 0) {
            v1 = this.doPeek();
        }
        if (v1 != 7) {
            throw new IllegalStateException("Expected null but was " + (Object)((Object)this.peek()) + this.getLocationString());
        }
        this.peeked = 0;
        int n = this.stackSize - 1;
        this.pathIndices[n] = this.pathIndices[n] + 1;
    }

    public double nextDouble() throws IOException {
        int v1 = this.peeked;
        if (v1 == 0) {
            v1 = this.doPeek();
        }
        if (v1 == 15) {
            this.peeked = 0;
            int n = this.stackSize - 1;
            this.pathIndices[n] = this.pathIndices[n] + 1;
            return this.peekedLong;
        }
        if (v1 == 16) {
            this.peekedString = new String(this.buffer, this.pos, this.peekedNumberType);
            this.pos += this.peekedNumberType;
        } else if (v1 == 8 || v1 == 9) {
            this.peekedString = this.nextQuotedValue(v1 == 8 ? (char)'\'' : '\"');
        } else if (v1 == 10) {
            this.peekedString = this.nextUnquotedValue();
        } else if (v1 != 11) {
            throw new IllegalStateException("Expected a double but was " + (Object)((Object)this.peek()) + this.getLocationString());
        }
        this.peeked = 11;
        double v2 = Double.parseDouble(this.peekedString);
        if (!this.lenient) {
            if (Double.isNaN(v2)) throw new FileProcessingException("JSON forbids NaN and infinities: " + v2 + this.getLocationString());
            if (Double.isInfinite(v2)) {
                throw new FileProcessingException("JSON forbids NaN and infinities: " + v2 + this.getLocationString());
            }
        }
        this.peekedString = null;
        this.peeked = 0;
        int n = this.stackSize - 1;
        this.pathIndices[n] = this.pathIndices[n] + 1;
        return v2;
    }

    public long nextLong() throws IOException {
        int v1 = this.peeked;
        if (v1 == 0) {
            v1 = this.doPeek();
        }
        if (v1 == 15) {
            this.peeked = 0;
            int n = this.stackSize - 1;
            this.pathIndices[n] = this.pathIndices[n] + 1;
            return this.peekedLong;
        }
        if (v1 == 16) {
            this.peekedString = new String(this.buffer, this.pos, this.peekedNumberType);
            this.pos += this.peekedNumberType;
        } else {
            if (v1 != 8 && v1 != 9) {
                if (v1 != 10) throw new IllegalStateException("Expected a long but was " + (Object)((Object)this.peek()) + this.getLocationString());
            }
            this.peekedString = v1 == 10 ? this.nextUnquotedValue() : this.nextQuotedValue(v1 == 8 ? (char)'\'' : '\"');
            try {
                long v2 = Long.parseLong(this.peekedString);
                this.peeked = 0;
                int n = this.stackSize - 1;
                this.pathIndices[n] = this.pathIndices[n] + 1;
                return v2;
            }
            catch (NumberFormatException numberFormatException) {}
        }
        this.peeked = 11;
        double v2 = Double.parseDouble(this.peekedString);
        long v4 = (long)v2;
        if ((double)v4 != v2) {
            throw new NumberFormatException("Expected a long but was " + this.peekedString + this.getLocationString());
        }
        this.peekedString = null;
        this.peeked = 0;
        int n = this.stackSize - 1;
        this.pathIndices[n] = this.pathIndices[n] + 1;
        return v4;
    }

   private final String nextQuotedValue(char param1) throws IOException {
      var v2 = this.buffer;
      StringBuilder v3 = null;

      do {
         int v4 = this.pos;
         int v5 = this.limit;
         int v6 = v4;

         while (v4 < v5) {
            int v7 = v2[v4++];
            if (v7 == param1) {
               this.pos = v4;
               int var11 = v4 - v6 - 1;
               if (v3 == null) {
                  return new String(v2, v6, var11);
               }

               v3.append(v2, v6, var11);
               return v3.toString();
            }

            if (v7 == '\\') {
               this.pos = v4;
               int v8 = v4 - v6 - 1;
               if (v3 == null) {
                  int v9 = v8 + 1 << 1;
                  v3 = new StringBuilder(Math.max(v9, 16));
               }

               v3.append(v2, v6, v8);
               v3.append(this.readEscapeCharacter());
               v4 = this.pos;
               v5 = this.limit;
               v6 = v4;
            } else if (v7 == '\n') {
               this.lineNumber++;
               this.lineStart = v4;
            }
         }

         if (v3 == null) {
            int var10 = v4 - v6 << 1;
            v3 = new StringBuilder(Math.max(var10, 16));
         }

         v3.append(v2, v6, v4 - v6);
         this.pos = v4;
      } while (this.fillBuffer(1));

      throw this.syntaxError("Unterminated string");
   }

   private final String nextUnquotedValue() throws IOException {
      StringBuilder v1 = null;
      int v2 = 0;

      label33:
      while (true) {
         if (this.pos + v2 < this.limit) {
            switch (this.buffer[this.pos + v2]) {
               case '\t':
               case '\n':
               case '\f':
               case '\r':
               case ' ':
               case ',':
               case ':':
               case '[':
               case ']':
               case '{':
               case '}':
                  break label33;
               case '#':
               case '/':
               case ';':
               case '=':
               case '\\':
                  this.checkLenient();
                  break label33;
               default:
                  v2++;
            }
         } else if (v2 < this.buffer.length) {
            if (this.fillBuffer(v2 + 1)) {
               continue;
            }
            break;
         } else {
            if (v1 == null) {
               v1 = new StringBuilder(Math.max(v2, 16));
            }

            v1.append(this.buffer, this.pos, v2);
            this.pos += v2;
            v2 = 0;
            if (!this.fillBuffer(1)) {
               break;
            }
         }
      }

      var v3 = null == v1 ? new String(this.buffer, this.pos, v2) : v1.append(this.buffer, this.pos, v2).toString();
      this.pos += v2;
      return v3;
   }

    private final void skipQuotedValue(char param1) throws IOException {
        char[] v2 = this.buffer;
        block0: while (true) {
            int v3 = this.pos;
            int v4 = this.limit;
            while (true) {
                char v5;
                if (v3 < v4) {
                    if ((v5 = v2[v3++]) == param1) {
                        this.pos = v3;
                        return;
                    }
                } else {
                    this.pos = v3;
                    if (this.fillBuffer(1)) continue block0;
                    throw this.syntaxError("Unterminated string");
                }
                if (v5 == '\\') {
                    this.pos = v3;
                    this.readEscapeCharacter();
                    v3 = this.pos;
                    v4 = this.limit;
                    continue;
                }
                if (v5 != '\n') continue;
                ++this.lineNumber;
                this.lineStart = v3;
            }
        }
    }

    private final void skipUnquotedValue() throws IOException {
        do {
            int v1 = 0;
            block5: while (this.pos + v1 < this.limit) {
                switch (this.buffer[this.pos + v1]) {
                    default: {
                        ++v1;
                        continue block5;
                    }
                    case '\t': 
                    case '\n': 
                    case '\f': 
                    case '\r': 
                    case ' ': 
                    case ',': 
                    case ':': 
                    case '[': 
                    case ']': 
                    case '{': 
                    case '}': {
                        break;
                    }
                    case '#': 
                    case '/': 
                    case ';': 
                    case '=': 
                    case '\\': {
                        this.checkLenient();
                    }
                }
                this.pos += v1;
                return;
            }
            this.pos += v1;
        } while (this.fillBuffer(1));
    }

    public int nextInt() throws IOException {
        int v1 = this.peeked;
        if (v1 == 0) {
            v1 = this.doPeek();
        }
        if (v1 == 15) {
            int v2 = (int)this.peekedLong;
            if (this.peekedLong == (long)v2) {
                this.peeked = 0;
                int n = this.stackSize - 1;
                this.pathIndices[n] = this.pathIndices[n] + 1;
                return v2;
            }
            throw new NumberFormatException("Expected an int but was " + this.peekedLong + this.getLocationString());
        }
        if (v1 == 16) {
            this.peekedString = new String(this.buffer, this.pos, this.peekedNumberType);
            this.pos += this.peekedNumberType;
        } else {
            if (v1 != 8 && v1 != 9) {
                if (v1 != 10) throw new IllegalStateException("Expected an int but was " + (Object)((Object)this.peek()) + this.getLocationString());
            }
            this.peekedString = v1 == 10 ? this.nextUnquotedValue() : this.nextQuotedValue(v1 == 8 ? (char)'\'' : '\"');
            try {
                int v2 = Integer.parseInt(this.peekedString);
                this.peeked = 0;
                int n = this.stackSize - 1;
                this.pathIndices[n] = this.pathIndices[n] + 1;
                return v2;
            }
            catch (NumberFormatException numberFormatException) {}
        }
        this.peeked = 11;
        double v3 = Double.parseDouble(this.peekedString);
        int v2 = (int)v3;
        if ((double)v2 != v3) {
            throw new NumberFormatException("Expected an int but was " + this.peekedString + this.getLocationString());
        }
        this.peekedString = null;
        this.peeked = 0;
        int n = this.stackSize - 1;
        this.pathIndices[n] = this.pathIndices[n] + 1;
        return v2;
    }

    @Override
    public void close() throws IOException {
        this.peeked = 0;
        this.stack[0] = 8;
        this.stackSize = 1;
        this.readerField.close();
    }

    public void skipValue() throws IOException {
        int v1 = 0;
        boolean bl = true;
        while (true) {
            block11: {
                int v2;
                block10: {
                    block9: {
                        if (!bl || (bl = false) || !true) {
                            this.peeked = 0;
                            if (v1 == 0) {
                                int n = this.stackSize - 1;
                                this.pathIndices[n] = this.pathIndices[n] + 1;
                                this.pathNames[this.stackSize - 1] = "null";
                                return;
                            }
                        }
                        v2 = this.peeked;
                        if (v2 == 0) {
                            v2 = this.doPeek();
                        }
                        if (v2 == 3) {
                            this.push(1);
                            ++v1;
                            continue;
                        }
                        if (v2 == 1) {
                            this.push(3);
                            ++v1;
                            continue;
                        }
                        if (v2 == 4) {
                            --this.stackSize;
                            v1 += -1;
                            continue;
                        }
                        if (v2 == 2) {
                            --this.stackSize;
                            v1 += -1;
                            continue;
                        }
                        if (v2 == 14 || v2 == 10) break block9;
                        if (v2 != 8 && v2 != 12) break block10;
                        break block11;
                    }
                    this.skipUnquotedValue();
                    continue;
                }
                if (v2 != 9 && v2 != 13) {
                    if (v2 != 16) continue;
                    this.pos += this.peekedNumberType;
                    continue;
                }
                this.skipQuotedValue('\"');
                continue;
            }
            this.skipQuotedValue('\'');
        }
    }

    private final void push(int param1) {
        if (this.stackSize == this.stack.length) {
            int v2 = this.stackSize << 1;
            this.stack = Arrays.copyOf(this.stack, v2);
            this.pathIndices = Arrays.copyOf(this.pathIndices, v2);
            this.pathNames = Arrays.copyOf(this.pathNames, v2);
        }
        this.stack[this.stackSize++] = param1;
    }

    private final boolean fillBuffer(int param1) throws IOException {
        char[] v2 = this.buffer;
        this.lineStart -= this.pos;
        if (this.limit != this.pos) {
            this.limit -= this.pos;
            System.arraycopy(v2, this.pos, v2, 0, this.limit);
        } else {
            this.limit = 0;
        }
        this.pos = 0;
        do {
            int v3;
            if ((v3 = this.readerField.read(v2, this.limit, v2.length - this.limit)) == -1) {
                return false;
            }
            this.limit += v3;
            if (this.lineNumber != 0 || this.lineStart != 0 || this.limit <= 0 || v2[0] != '\ufeff') continue;
            ++this.pos;
            ++this.lineStart;
            ++param1;
        } while (this.limit < param1);
        return true;
    }

   private final int nextNonWhitespace(boolean param1) throws IOException {
      var v2 = this.buffer;
      int v3 = this.pos;
      int v4 = this.limit;

      while (true) {
         if (v3 == v4) {
            this.pos = v3;
            if (!this.fillBuffer(1)) {
               if (param1) {
                  throw new EOFException("End of input" + this.getLocationString());
               }

               return -1;
            }

            v3 = this.pos;
            v4 = this.limit;
         }

         int v5 = v2[v3++];
         if (v5 == '\n') {
            this.lineNumber++;
            this.lineStart = v3;
         } else if (v5 != ' ' && v5 != '\r' && v5 != '\t') {
            if (v5 == '/') {
               this.pos = v3;
               if (v3 == v4) {
                  this.pos--;
                  boolean v6 = this.fillBuffer(2);
                  this.pos++;
                  if (!v6) {
                     return v5;
                  }
               }

               this.checkLenient();
               int var7 = v2[this.pos];
               switch (var7) {
                  case '*':
                     this.pos++;
                     if (!this.matchesKeyword("*/")) {
                        throw this.syntaxError("Unterminated comment");
                     }

                     v3 = this.pos + 2;
                     v4 = this.limit;
                     break;
                  case '/':
                     this.pos++;
                     this.skipToEndOfLine();
                     v3 = this.pos;
                     v4 = this.limit;
                     break;
                  default:
                     return v5;
               }
            } else {
               if (v5 != '#') {
                  this.pos = v3;
                  return v5;
               }

               this.pos = v3;
               this.checkLenient();
               this.skipToEndOfLine();
               v3 = this.pos;
               v4 = this.limit;
            }
         }
      }
   }

    private final void checkLenient() throws IOException {
        if (!this.lenient) {
            throw this.syntaxError("Use JsonReader.setLenient(true) to accept malformed JSON");
        }
    }

    private final void skipToEndOfLine() throws IOException {
        while (this.pos < this.limit || this.fillBuffer(1)) {
            char v1;
            if ((v1 = this.buffer[this.pos++]) == '\n') {
                ++this.lineNumber;
                this.lineStart = this.pos;
                break;
            }
            if (v1 != '\r') continue;
        }
    }

   private final boolean matchesKeyword(String param1) throws IOException {
      int v2 = param1.length();

      while (this.pos + v2 <= this.limit || this.fillBuffer(v2)) {
         if (this.buffer[this.pos] == '\n') {
            this.lineNumber++;
            this.lineStart = this.pos + 1;
         } else {
            int v3 = 0;

            while (true) {
               if (v3 >= v2) {
                  return true;
               }

               if (this.buffer[this.pos + v3] != param1.charAt(v3)) {
                  break;
               }

               v3++;
            }
         }

         this.pos++;
      }

      return false;
   }

    public String toString() {
        return this.getClass().getSimpleName() + this.getLocationString();
    }

    public String getLocationString() {
        int v1 = this.lineNumber + 1;
        int v2 = this.pos - this.lineStart + 1;
        return " at line " + v1 + " column " + v2 + " path " + this.getPath();
    }

    public String getPath() {
        StringBuilder v1 = new StringBuilder().append('$');
        int v2 = 0;
        int v3 = this.stackSize;
        while (v2 < v3) {
            switch (this.stack[v2]) {
                case 3: 
                case 4: 
                case 5: {
                    v1.append('.');
                    if (this.pathNames[v2] == null) break;
                    v1.append(this.pathNames[v2]);
                    break;
                }
                case 1: 
                case 2: {
                    v1.append('[').append(this.pathIndices[v2]).append(']');
                    break;
                }
            }
            ++v2;
        }
        return v1.toString();
    }

    private final char readEscapeCharacter() throws IOException {
        if (this.pos == this.limit && !this.fillBuffer(1)) {
            throw this.syntaxError("Unterminated escape sequence");
        }
        char v1 = this.buffer[this.pos++];
        switch (v1) {
            case 'n': {
                return '\n';
            }
            case '\"': 
            case '\'': 
            case '/': 
            case '\\': {
                return v1;
            }
            case 'f': {
                return '\f';
            }
            case 'b': {
                return '\b';
            }
            case '\n': {
                ++this.lineNumber;
                this.lineStart = this.pos;
                return v1;
            }
            case 'r': {
                return '\r';
            }
            case 't': {
                return '\t';
            }
            default: {
                throw this.syntaxError("Invalid escape sequence");
            }
            case 'u': 
        }
        if (this.pos + 4 > this.limit && !this.fillBuffer(4)) {
            throw this.syntaxError("Unterminated escape sequence");
        }
        char v2 = '\u0000';
        int v3 = this.pos;
        int v4 = v3 + 4;
        while (true) {
            if (v3 >= v4) {
                this.pos += 4;
                return v2;
            }
            char v5 = this.buffer[v3];
            v2 = (char)(v2 << 4);
            if (v5 >= '0' && v5 <= '9') {
                v2 = (char)(v2 + (v5 - 48));
            } else if (v5 >= 'a' && v5 <= 'f') {
                v2 = (char)(v2 + (v5 - 97 + 10));
            } else {
                if (v5 < 'A') throw new NumberFormatException("\\u" + new String(this.buffer, this.pos, 4));
                if (v5 > 'F') throw new NumberFormatException("\\u" + new String(this.buffer, this.pos, 4));
                v2 = (char)(v2 + (v5 - 65 + 10));
            }
            ++v3;
        }
    }

    private final IOException syntaxError(String param1) throws IOException {
        throw new FileProcessingException(param1 + this.getLocationString());
    }

    private final void consumeNonExecutePrefix() throws IOException {
        this.nextNonWhitespace(true);
        --this.pos;
        int v1 = this.pos;
        if (v1 + 5 > this.limit && !this.fillBuffer(5)) {
            return;
        }
        char[] v2 = this.buffer;
        if (v2[v1] != ')') return;
        if (v2[v1 + 1] != ']') return;
        if (v2[v1 + 2] != '}') return;
        if (v2[v1 + 3] != '\'') return;
        if (v2[v1 + 4] == '\n') {
            this.pos += 5;
            return;
        }
    }

    static {
        JsonReaderHelper.INSTANCE = new JsonReaderHelper(){

            @Override
            public void promoteNameToValue(JsonReader param1) throws IOException {
                if (param1 instanceof JsonTreeReader) {
                    ((JsonTreeReader)param1).promoteNameToValue();
                    return;
                }
                int v2 = param1.peeked;
                if (v2 == 0) {
                    v2 = param1.doPeek();
                }
                if (v2 == 13) {
                    param1.peeked = 9;
                    return;
                }
                if (v2 != 12) {
                    if (v2 != 14) throw new IllegalStateException("Expected a name but was " + (Object)((Object)param1.peek()) + param1.getLocationString());
                    param1.peeked = 10;
                    return;
                }
                param1.peeked = 8;
            }
        };
    }
}

