package com.preemptive.dasho.support.json;

import java.io.Closeable;
import java.io.Flushable;
import java.io.IOException;
import java.io.Writer;
import java.util.Arrays;

public class JsonWriter2
implements Closeable,
Flushable {
    private static final String[] pathNames = new String[128];
    private static final String[] pathValues;
    private final Writer out;
    private int[] stack = new int[32];
    private int stackSize = 0;
    private String indent;
    private String separator;
    private boolean htmlSafe;
    private boolean serializeNulls;
    private String deferredName;
    private boolean lenient;

    public JsonWriter2(Writer param1) {
        this.pushStack(6);
        this.separator = ":";
        this.lenient = true;
        if (param1 == null) {
            throw new NullPointerException("out == null");
        }
        this.out = param1;
    }

    public final void setIndent(String param1) {
        if (param1.length() == 0) {
            this.indent = null;
            this.separator = ":";
            return;
        }
        this.indent = param1;
        this.separator = ": ";
    }

    public final void setLenient(boolean param1) {
        this.htmlSafe = param1;
    }

    public boolean isLenient() {
        return this.htmlSafe;
    }

    public final void setHtmlSafe(boolean param1) {
        this.serializeNulls = param1;
    }

    public final boolean isHtmlSafe() {
        return this.serializeNulls;
    }

    public final void setSerializeNulls(boolean param1) {
        this.lenient = param1;
    }

    public final boolean getSerializeNulls() {
        return this.lenient;
    }

    public JsonWriter2 beginArray() throws IOException {
        this.close2();
        return this.openScope(1, '[');
    }

    public JsonWriter2 endArray() throws IOException {
        return this.closeScope(1, 2, ']');
    }

    public JsonWriter2 beginObject() throws IOException {
        this.close2();
        return this.openScope(3, '{');
    }

    public JsonWriter2 endObject() throws IOException {
        return this.closeScope(3, 5, '}');
    }

    private final JsonWriter2 openScope(int param1, char param2) throws IOException {
        this.beforeName();
        this.pushStack(param1);
        this.out.write(param2);
        return this;
    }

    private final JsonWriter2 closeScope(int param1, int param2, char param3) throws IOException {
        int v4 = this.peekStack();
        if (v4 != param2 && v4 != param1) {
            throw new IllegalStateException("Nesting problem.");
        }
        if (this.deferredName != null) {
            throw new IllegalStateException("Dangling name: " + this.deferredName);
        }
        --this.stackSize;
        if (v4 == param2) {
            this.newline();
        }
        this.out.write(param3);
        return this;
    }

    private final void pushStack(int param1) {
        if (this.stackSize == this.stack.length) {
            this.stack = Arrays.copyOf(this.stack, this.stackSize << 1);
        }
        this.stack[this.stackSize++] = param1;
    }

    private final int peekStack() {
        if (this.stackSize == 0) {
            throw new IllegalStateException("JsonWriter is closed.");
        }
        return this.stack[this.stackSize - 1];
    }

    private final void replaceTopStack(int param1) {
        this.stack[this.stackSize - 1] = param1;
    }

    public JsonWriter2 name(String param1) throws IOException {
        if (param1 == null) {
            throw new NullPointerException("name == null");
        }
        if (this.deferredName != null) {
            throw new IllegalStateException();
        }
        if (this.stackSize == 0) {
            throw new IllegalStateException("JsonWriter is closed.");
        }
        this.deferredName = param1;
        return this;
    }

    private final void close2() throws IOException {
        if (this.deferredName != null) {
            this.beforeValue();
            this.writeEscapedString(this.deferredName);
            this.deferredName = null;
        }
    }

    public JsonWriter2 valueString(String param1) throws IOException {
        if (param1 == null) {
            return this.nullValue();
        }
        this.close2();
        this.beforeName();
        this.writeEscapedString(param1);
        return this;
    }

    public JsonWriter2 nullValue() throws IOException {
        block3: {
            block2: {
                if (this.deferredName == null) break block2;
                if (!this.lenient) break block3;
                this.close2();
            }
            this.beforeName();
            this.out.write("null");
            return this;
        }
        this.deferredName = null;
        return this;
    }

    public JsonWriter2 valueBoolean(boolean param1) throws IOException {
        this.close2();
        this.beforeName();
        this.out.write(param1 ? "true" : "false");
        return this;
    }

    public JsonWriter2 valueBooleanObject(Boolean param1) throws IOException {
        if (param1 == null) {
            return this.nullValue();
        }
        this.close2();
        this.beforeName();
        this.out.write(param1 != false ? "true" : "false");
        return this;
    }

    public JsonWriter2 valueLong(long param1) throws IOException {
        this.close2();
        this.beforeName();
        this.out.write(Long.toString(param1));
        return this;
    }

    public JsonWriter2 valueNumber(Number param1) throws IOException {
        block5: {
            String v2;
            block4: {
                if (param1 == null) {
                    return this.nullValue();
                }
                this.close2();
                v2 = param1.toString();
                if (this.htmlSafe) break block4;
                if (v2.equals("-Infinity")) throw new IllegalArgumentException("Numeric values must be finite, but was " + param1);
                if (v2.equals("Infinity")) throw new IllegalArgumentException("Numeric values must be finite, but was " + param1);
                if (v2.equals("NaN")) break block5;
            }
            this.beforeName();
            this.out.append(v2);
            return this;
        }
        throw new IllegalArgumentException("Numeric values must be finite, but was " + param1);
    }

    @Override
    public void flush() throws IOException {
        if (this.stackSize == 0) {
            throw new IllegalStateException("JsonWriter is closed.");
        }
        this.out.flush();
    }

    @Override
    public void close() throws IOException {
        this.out.close();
        int v1 = this.stackSize;
        if (v1 > 1 || v1 == 1 && this.stack[v1 - 1] != 7) {
            throw new IOException("Incomplete document");
        }
        this.stackSize = 0;
    }

   private final void writeEscapedString(String param1) throws IOException {
      var v2 = this.serializeNulls ? pathValues : pathNames;
      this.out.write(34);
      int v3 = 0;
      int v4 = param1.length();

      for (int v5 = 0; v5 < v4; v5++) {
         int v6 = param1.charAt(v5);
         String v7;
         if (v6 < 128) {
            v7 = v2[v6];
            if (v7 == null) {
               continue;
            }
         } else if (v6 == 8232) {
            v7 = "\\u2028";
         } else {
            if (v6 != 8233) {
               continue;
            }

            v7 = "\\u2029";
         }

         if (v3 < v5) {
            this.out.write(param1, v3, v5 - v3);
         }

         this.out.write(v7);
         v3 = v5 + 1;
      }

      if (v3 < v4) {
         this.out.write(param1, v3, v4 - v3);
      }

      this.out.write(34);
   }

    private final void newline() throws IOException {
        if (this.indent == null) {
            return;
        }
        this.out.write(10);
        int v1 = 1;
        int v2 = this.stackSize;
        while (v1 < v2) {
            this.out.write(this.indent);
            ++v1;
        }
        return;
    }

    private final void beforeValue() throws IOException {
        int v1 = this.peekStack();
        if (v1 == 5) {
            this.out.write(44);
        } else if (v1 != 3) {
            throw new IllegalStateException("Nesting problem.");
        }
        this.newline();
        this.replaceTopStack(4);
    }

    private final void beforeName() throws IOException {
        int n = 0;
        block7: do {
            switch (n == 0 ? this.peekStack() : n) {
                case 2: {
                    this.out.append(',');
                    this.newline();
                    return;
                }
                case 7: {
                    n = 6;
                    if (this.htmlSafe) continue block7;
                    throw new IllegalStateException("JSON must have only one top-level value.");
                }
                default: {
                    throw new IllegalStateException("Nesting problem.");
                }
                case 1: {
                    this.replaceTopStack(2);
                    this.newline();
                    return;
                }
                case 6: {
                    this.replaceTopStack(7);
                    return;
                }
                case 4:
            }
            break;
        } while (true);
        this.out.append(this.separator);
        this.replaceTopStack(5);
    }

    static {
        int v0 = 0;
        while (true) {
            if (v0 > 31) {
                JsonWriter2.pathNames[34] = "\\\"";
                JsonWriter2.pathNames[92] = "\\\\";
                JsonWriter2.pathNames[9] = "\\t";
                JsonWriter2.pathNames[8] = "\\b";
                JsonWriter2.pathNames[10] = "\\n";
                JsonWriter2.pathNames[13] = "\\r";
                JsonWriter2.pathNames[12] = "\\f";
                pathValues = (String[])pathNames.clone();
                JsonWriter2.pathValues[60] = "\\u003c";
                JsonWriter2.pathValues[62] = "\\u003e";
                JsonWriter2.pathValues[38] = "\\u0026";
                JsonWriter2.pathValues[61] = "\\u003d";
                JsonWriter2.pathValues[39] = "\\u0027";
                break;
            }
            JsonWriter2.pathNames[v0] = String.format("\\u%04x", v0);
            ++v0;
        }
    }
}
