package com.preemptive.dasho.support.io;

import com.preemptive.dasho.android.dex.BooleanValue;
import com.preemptive.dasho.android.dex.ByteCodeKey;
import com.preemptive.dasho.support.text.CharCodeKey;
import com.preemptive.dasho.bytecode.model.ClassTypeInfo2;
import com.preemptive.dasho.android.dex.DexReference;
import com.preemptive.dasho.android.dex.DiagnosticLocation;
import com.preemptive.dasho.android.dex.DiagnosticMessage2;
import com.preemptive.dasho.android.dex.DoubleValue;
import com.preemptive.dasho.bytecode.model.FieldRefHolder;
import com.preemptive.dasho.bytecode.model.FieldRefValue;
import com.preemptive.dasho.android.dex.FieldReference2;
import com.preemptive.dasho.android.dex.FloatCodeKey;
import com.preemptive.dasho.android.dex.IndexedTypeItem;
import com.preemptive.dasho.android.dex.IntCodeKey;
import com.preemptive.dasho.support.collections.ListValue;
import com.preemptive.dasho.android.dex.LongCodeKey;
import com.preemptive.dasho.android.dex.MethodHandleTypes;
import com.preemptive.dasho.android.dex.MethodHandleValue;
import com.preemptive.dasho.bytecode.model.MethodRefValue;
import com.preemptive.dasho.bytecode.model.NamedTypedItem;
import com.preemptive.dasho.support.collections.PriorityValue;
import com.preemptive.dasho.android.dex.PrototypeValue;
import com.preemptive.dasho.android.dex.QualifiedName;
import com.preemptive.dasho.android.dex.ShortCodeKey;
import com.preemptive.dasho.support.text.StringValue;
import com.preemptive.dasho.support.text.TextValue;
import java.io.IOException;
import java.io.Writer;
import java.util.Iterator;
import java.util.Set;

public class DebugTextWriter
extends Writer {
    public final Writer out;

    public DebugTextWriter(Writer param1) {
        this.out = param1;
    }

    public void writeInvokeDynamicHandle(DiagnosticMessage2 param1) throws IOException {
        this.writeType(param1.getDeclaringClass());
        this.out.write("->");
        this.writeRaw(param1.getArtifactId());
        this.out.write(40);
        for (CharSequence charSequence : param1.getParameterTypes()) {
            this.writeType(charSequence);
        }
        this.out.write(41);
        this.writeType(param1.getSeverityName());
    }

    public void writeInvokeDynamicArgument(DiagnosticMessage2 param1) throws IOException {
        this.writeRaw(param1.getArtifactId());
        this.out.write(40);
        for (CharSequence charSequence : param1.getParameterTypes()) {
            this.writeType(charSequence);
        }
        this.out.write(41);
        this.writeType(param1.getSeverityName());
    }

    public void writeConstant(QualifiedName param1) throws IOException {
        this.out.write(40);
        for (CharSequence charSequence : param1.getQualifiers()) {
            this.writeType(charSequence);
        }
        this.out.write(41);
        this.writeType(param1.getName());
    }

    public void writeMethodHandle(FieldReference2 param1) throws IOException {
        this.writeType(param1.getDefiningClass());
        this.out.write("->");
        this.writeRaw(param1.getName());
        this.out.write(58);
        this.writeType(param1.getType());
    }

    public void writeFieldHandle(FieldReference2 param1) throws IOException {
        this.writeRaw(param1.getName());
        this.out.write(58);
        this.writeType(param1.getType());
    }

    public void writeLabel(IndexedTypeItem param1) throws IOException {
        this.out.write(MethodHandleTypes.getName(param1.getMethodHandleType()));
        this.out.write(64);
        DexReference v2 = param1.getMemberReference();
        if (v2 instanceof DiagnosticMessage2) {
            this.writeInvokeDynamicHandle((DiagnosticMessage2)v2);
        } else {
            this.writeMethodHandle((FieldReference2)v2);
        }
    }

    public void writeLocalVariable(DiagnosticLocation param1) throws IOException {
        this.writeRaw(param1.getCode());
        this.out.write(40);
        this.writeEscaped(param1.getDescriptor());
        this.out.write(", ");
        this.writeConstant(param1.getLocation());
        var v2 = param1.getEntryList().iterator();
        while (v2.hasNext()) {
            PriorityValue v3 = v2.next();
            this.out.write(", ");
            this.writeHandleKind(v3);
        }
        this.out.write(")@");
        if (param1.getSeverity().getMethodHandleType() != 4) {
            throw new IllegalArgumentException("The linker method handle for a call site must be of type invoke-static");
        }
        this.writeInvokeDynamicHandle((DiagnosticMessage2)param1.getSeverity().getMemberReference());
    }

   public void writeType(CharSequence param1) throws IOException {
      for (int v2 = 0; v2 < param1.length(); v2++) {
         int v3 = param1.charAt(v2);
         if (v3 == 'L') {
            this.writeDescriptor(param1.subSequence(v2, param1.length()));
            return;
         }

         if (v3 != '[') {
            if (v3 != 'Z' && v3 != 'B' && v3 != 'S' && v3 != 'C' && v3 != 'I' && v3 != 'J' && v3 != 'F' && v3 != 'D' && v3 != 'V') {
               throw new IllegalArgumentException(String.format("Invalid type string: %s", param1));
            }

            this.out.write(v3);
            if (v2 != param1.length() - 1) {
               throw new IllegalArgumentException(String.format("Invalid type string: %s", param1));
            }

            return;
         }

         this.out.write(v3);
      }

      throw new IllegalArgumentException(String.format("Invalid type string: %s", param1));
   }

   public void writeDescriptor(CharSequence param1) throws IOException {
      assert param1.charAt(0) == 'L';

      this.out.write(param1.charAt(0));
      int v2 = 1;

      int v3;
      for (v3 = 1; v3 < param1.length(); v3++) {
         int v4 = param1.charAt(v3);
         if (v4 == '/') {
            if (v3 == v2) {
               throw new IllegalArgumentException(String.format("Invalid type string: %s", param1));
            }

            this.writeRaw(param1.subSequence(v2, v3));
            this.out.write(param1.charAt(v3));
            v2 = v3 + 1;
         } else if (v4 == ';') {
            if (v3 == v2) {
               throw new IllegalArgumentException(String.format("Invalid type string: %s", param1));
            }

            this.writeRaw(param1.subSequence(v2, v3));
            this.out.write(param1.charAt(v3));
            break;
         }
      }

      if (v3 != param1.length() - 1 || param1.charAt(v3) != ';') {
         throw new IllegalArgumentException(String.format("Invalid type string: %s", param1));
      }
   }

    public void writeRaw(CharSequence param1) throws IOException {
        this.out.append(param1);
    }

   public void writeEscaped(CharSequence param1) throws IOException {
      this.out.write(34);
      var v2 = param1.toString();

      for (int v3 = 0; v3 < v2.length(); v3++) {
         int v4 = v2.charAt(v3);
         if (v4 >= ' ' && v4 < 127) {
            if (v4 == '\'' || v4 == '"' || v4 == '\\') {
               this.out.write(92);
            }

            this.out.write(v4);
         } else {
            if (v4 <= 127) {
               switch (v4) {
                  case '\t':
                     this.out.write("\\t");
                     continue;
                  case '\n':
                     this.out.write("\\n");
                     continue;
                  case '\u000b':
                  case '\f':
                  default:
                     break;
                  case '\r':
                     this.out.write("\\r");
                     continue;
               }
            }

            this.out.write("\\u");
            this.out.write(Character.forDigit(v4 >> '\f', 16));
            this.out.write(Character.forDigit(v4 >> '\b' & 15, 16));
            this.out.write(Character.forDigit(v4 >> 4 & 15, 16));
            this.out.write(Character.forDigit(v4 & 15, 16));
         }
      }

      this.out.write(34);
   }

    public void writeHandleKind(PriorityValue param1) throws IOException {
        switch (param1.getTypeId()) {
            case 25: {
                this.writeMethodHandle(((FieldRefValue)param1).getFieldReference());
                return;
            }
            case 27: {
                this.writeMethodHandle(((FieldRefHolder)param1).getFieldReference());
                return;
            }
            case 28: {
                this.writeArray((ListValue)param1);
                return;
            }
            case 31: {
                this.out.write(Boolean.toString(((BooleanValue)param1).getBoolean()));
                return;
            }
            case 16: {
                this.out.write(Float.toString(((FloatCodeKey)param1).getFloatCode()));
                return;
            }
            case 23: {
                this.writeEscaped(((TextValue)param1).getString());
                return;
            }
            case 6: {
                this.out.write(String.format("0x%x", ((LongCodeKey)param1).getLongCode()));
                return;
            }
            case 4: {
                this.out.write(String.format("0x%x", ((IntCodeKey)param1).getIntCode()));
                return;
            }
            case 3: {
                this.out.write(String.format("0x%x", ((CharCodeKey)param1).getCharCode()));
                return;
            }
            default: {
                throw new IllegalArgumentException("Unknown encoded value type");
            }
            case 24: {
                this.writeType(((StringValue)param1).getString());
                return;
            }
            case 26: {
                this.writeInvokeDynamicHandle(((MethodRefValue)param1).getMethodReference());
                return;
            }
            case 2: {
                this.out.write(String.format("0x%x", ((ShortCodeKey)param1).getShortCode()));
                return;
            }
            case 17: {
                this.out.write(Double.toString(((DoubleValue)param1).getDouble()));
                return;
            }
            case 29: {
                this.writeAnnotation((ClassTypeInfo2)param1);
                return;
            }
            case 21: {
                this.writeConstant(((PrototypeValue)param1).getPrototype());
                return;
            }
            case 0: {
                this.out.write(String.format("0x%x", ((ByteCodeKey)param1).getByteCode()));
                return;
            }
            case 22: {
                this.writeLabel(((MethodHandleValue)param1).getMethodHandle());
                return;
            }
            case 30:
        }
        this.out.write("null");
    }

    public void writeAnnotation(ClassTypeInfo2 param1) throws IOException {
        this.out.write("Annotation[");
        this.writeType(param1.getName());
        Set<? extends NamedTypedItem> v2 = param1.getMemberSet();
        Iterator<? extends NamedTypedItem> v3 = v2.iterator();
        while (true) {
            if (!v3.hasNext()) {
                this.out.write(93);
                return;
            }
            NamedTypedItem v4 = v3.next();
            this.out.write(", ");
            this.writeRaw(v4.getName());
            this.out.write(61);
            this.writeHandleKind(v4.getType());
        }
    }

    public void writeArray(ListValue param1) throws IOException {
        this.out.write("Array[");
        boolean v2 = true;
        Iterator<? extends PriorityValue> v3 = param1.getEntries().iterator();
        while (true) {
            if (!v3.hasNext()) {
                this.out.write(93);
                return;
            }
            PriorityValue v4 = v3.next();
            if (v2) {
                v2 = false;
            } else {
                this.out.write(", ");
            }
            this.writeHandleKind(v4);
        }
    }

    @Override
    public void write(int param1) throws IOException {
        this.out.write(param1);
    }

    @Override
    public void write(char[] param1) throws IOException {
        this.out.write(param1);
    }

    @Override
    public void write(char[] param1, int param2, int param3) throws IOException {
        this.out.write(param1, param2, param3);
    }

    @Override
    public void write(String param1) throws IOException {
        this.out.write(param1);
    }

    @Override
    public void write(String param1, int param2, int param3) throws IOException {
        this.out.write(param1, param2, param3);
    }

    @Override
    public Writer append(CharSequence param1) throws IOException {
        return this.out.append(param1);
    }

    @Override
    public Writer append(CharSequence param1, int param2, int param3) throws IOException {
        return this.out.append(param1, param2, param3);
    }

    @Override
    public Writer append(char param1) throws IOException {
        return this.out.append(param1);
    }

    @Override
    public void flush() throws IOException {
        this.out.flush();
    }

    @Override
    public void close() throws IOException {
        this.out.close();
    }
}
