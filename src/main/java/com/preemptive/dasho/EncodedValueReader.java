package com.preemptive.dasho;

import com.preemptive.dasho.BooleanValue2;
import com.preemptive.dasho.ByteConstant;
import com.preemptive.dasho.CharConstant;
import com.preemptive.dasho.ClassDefinition;
import com.preemptive.dasho.DefaultPriority;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.DoubleConstant;
import com.preemptive.dasho.FieldNameRef;
import com.preemptive.dasho.FloatConstant2;
import com.preemptive.dasho.IndexedTypeExpression;
import com.preemptive.dasho.IntConstant;
import com.preemptive.dasho.LongConstant2;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.MethodNameRef;
import com.preemptive.dasho.MethodRefExpression;
import com.preemptive.dasho.MethodRefNode;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.ParameterizedNameExpression;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.QualifiedNameExpression;
import com.preemptive.dasho.RepeatedEntryMessage;
import com.preemptive.dasho.ShortConstant;

public abstract class EncodedValueReader {
    @NonNull
   public static PriorityValue readEncodedValue(@NonNull DexFileReader param0, @NonNull DexInstructionReader param1) {
      int v2 = param1.readByte();

      try {
         var v3 = param1.readStringIndex();
         int v4 = v3 & 31;
         int v5 = v3 >>> 5;
         switch (v4) {
            case 0:
               Preconditions2.checkValueArg(v5, 0);
               return new ByteConstant((byte)param1.getPosition());
            case 1:
            case 5:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
            case 12:
            case 13:
            case 14:
            case 15:
            case 18:
            case 19:
            case 20:
            default:
               throw new MessageException("Invalid encoded_value type: 0x%x", v4);
            case 2:
               Preconditions2.checkValueArg(v5, 1);
               return new ShortConstant((short)param1.readIntAt(v5 + 1));
            case 3:
               Preconditions2.checkValueArg(v5, 1);
               return new CharConstant((char)param1.readUnsignedShortAt(v5 + 1));
            case 4:
               Preconditions2.checkValueArg(v5, 3);
               return new IntConstant(param1.readIntAt(v5 + 1));
            case 6:
               Preconditions2.checkValueArg(v5, 7);
               return new LongConstant2(param1.readWideAt(v5 + 1));
            case 16:
               Preconditions2.checkValueArg(v5, 3);
               return new FloatConstant2(Float.intBitsToFloat(param1.readIndexAt(v5 + 1)));
            case 17:
               Preconditions2.checkValueArg(v5, 7);
               return new DoubleConstant(Double.longBitsToDouble(param1.readLongAt(v5 + 1)));
            case 21:
               Preconditions2.checkValueArg(v5, 3);
               return new QualifiedNameExpression(param0, param1, v5);
            case 22:
               Preconditions2.checkValueArg(v5, 3);
               return new IndexedTypeExpression(param0, param1, v5);
            case 23:
               Preconditions2.checkValueArg(v5, 3);
               return new MethodNameRef(param0, param1, v5);
            case 24:
               Preconditions2.checkValueArg(v5, 3);
               return new FieldNameRef(param0, param1, v5);
            case 25:
               Preconditions2.checkValueArg(v5, 3);
               return new MethodRefExpression(param0, param1, v5);
            case 26:
               Preconditions2.checkValueArg(v5, 3);
               return new ParameterizedNameExpression(param0, param1, v5);
            case 27:
               Preconditions2.checkValueArg(v5, 3);
               return new MethodRefNode(param0, param1, v5);
            case 28:
               Preconditions2.checkValueArg(v5, 0);
               return new RepeatedEntryMessage(param0, param1);
            case 29:
               Preconditions2.checkValueArg(v5, 0);
               return new ClassDefinition(param0, param1);
            case 30:
               Preconditions2.checkValueArg(v5, 0);
               return DefaultPriority.INSTANCE;
            case 31:
               Preconditions2.checkValueArg(v5, 1);
               return BooleanValue2.createutx(v5 == 1);
         }
      } catch (Exception var6) {
         throw MessageException.wrap(var6, "Error while reading encoded value at offset 0x%x", v2);
      }
   }

    public static void skipEncodedValue(@NonNull DexInstructionReader param0) {
        int v1 = param0.readByte();
        try {
            int v2 = param0.readStringIndex();
            int v3 = v2 & 0x1F;
            switch (v3) {
                case 30: 
                case 31: {
                    return;
                }
                case 28: {
                    RepeatedEntryMessage.skipEntries(param0);
                    return;
                }
                case 0: {
                    param0.skipHeader();
                    return;
                }
                case 29: {
                    ClassDefinition.read(param0);
                    return;
                }
                case 2: 
                case 3: 
                case 4: 
                case 6: 
                case 16: 
                case 17: 
                case 21: 
                case 22: 
                case 23: 
                case 24: 
                case 25: 
                case 26: 
                case 27: {
                    int v4 = v2 >>> 5;
                    param0.setPosition(v4 + 1);
                    return;
                }
            }
            throw new MessageException("Invalid encoded_value type: 0x%x", v3);
        }
        catch (Exception v2) {
            throw MessageException.wrap(v2, "Error while skipping encoded value at offset 0x%x", v1);
        }
    }
}

