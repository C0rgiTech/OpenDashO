package com.preemptive.dasho;

import com.preemptive.dasho.DashORuntimeException2;
import com.preemptive.dasho.FileProcessingException;
import com.preemptive.dasho.HttpGeneratorStub;
import com.preemptive.dasho.HttpParserStub;
import com.preemptive.dasho.JsonElement;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.TypeAdapters;
import com.preemptive.dasho.UnitValue;
import java.io.EOFException;
import java.io.IOException;
import java.io.Writer;

public final class JsonSerializationSupport {
   public static JsonElement readObject(JsonReader param0) throws DashORuntimeException2 {
      boolean v1 = true;
      try {
         param0.peek();
         return TypeAdapters.JSON_ELEMENT_ADAPTER.read(param0);
      } catch (NumberFormatException exception) {
         throw new HttpParserStub(exception);
      } catch (FileProcessingException v22) {
         throw new HttpParserStub(v22);
      } catch (EOFException v22) {
         if (!v1) {
            throw new HttpParserStub(v22);
         }
         return UnitValue.INSTANCE;
      } catch (IOException v22) {
         throw new HttpGeneratorStub(v22);
      }
   }

    public static void writeObject(JsonElement param0, JsonWriter2 param1) throws IOException {
        TypeAdapters.JSON_ELEMENT_ADAPTER.write(param1, param0);
    }

    public static Writer createWriter(Appendable param0) {
        Writer writer;
        if (param0 instanceof Writer) {
            writer = (Writer)param0;
            return writer;
        }
        writer = new JsonWriter(param0);
        return writer;
    }

    private static final class JsonWriter
    extends Writer {
        private final Appendable out;
        private final CharSequenceView buffer = new CharSequenceView();

        public JsonWriter(Appendable param1) {
            this.out = param1;
        }

        @Override
        public void write(char[] param1, int param2, int param3) throws IOException {
            this.buffer.chars = param1;
            this.out.append(this.buffer, param2, param2 + param3);
        }

        @Override
        public void write(int param1) throws IOException {
            this.out.append((char)param1);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }

        public static class CharSequenceView
        implements CharSequence {
            public char[] chars;

            @Override
            public int length() {
                return this.chars.length;
            }

            @Override
            public char charAt(int param1) {
                return this.chars[param1];
            }

            @Override
            public CharSequence subSequence(int param1, int param2) {
                return new String(this.chars, param1, param2 - param1);
            }
        }
    }
}

