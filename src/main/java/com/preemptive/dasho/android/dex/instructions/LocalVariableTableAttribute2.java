package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.collections.AbstractIndexedList;
import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.android.dex.ImmutableList;
import com.preemptive.dasho.support.logging.MessageException;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import java.util.List;

public class LocalVariableTableAttribute2
extends BaseInstruction
implements ArrayPayloadInstruction {
    public static final Opcode EMPTY_TABLE = Opcode.ARRAY_PAYLOAD;
    public final int entryCount;
    public final int entries;

    public LocalVariableTableAttribute2(@NonNull DexFileReader param1, int param2) {
        super(param1, EMPTY_TABLE, param2);
        int v3 = param1.getProtoIds().readUshort(param2 + 2);
        if (v3 == 0) {
            this.entryCount = 1;
            this.entries = 0;
            return;
        } else {
            this.entryCount = v3;
            this.entries = param1.getProtoIds().readSmallUint(param2 + 4);
            if ((long)this.entryCount * (long)this.entries <= Integer.MAX_VALUE) return;
            throw new MessageException("Invalid array-payload instruction: element width*count overflows", new Object[0]);
        }
    }

    @Override
    public int getElementWidth() {
        return this.entryCount;
    }

    @Override
    @NonNull
   public List<Number> getArrayElements() {
      final int v1 = this.offset + 8;

      abstract class LocalVariableTableAttribute2$NumericMask extends AbstractIndexedList<Number> {
         public LocalVariableTableAttribute2$NumericMask() {
         }

         @Override
         public int size() {
            return LocalVariableTableAttribute2.this.entries;
         }
      }

      if (this.entries == 0) {
         return ImmutableList.asList2();
      } else {
         switch (this.entryCount) {
            case 1:
               return new LocalVariableTableAttribute2$NumericMask() {
                  @NonNull
                  public Number getValue(int param1) {
                     return LocalVariableTableAttribute2.this.location.getProtoIds().readSByte(v1 + param1);
                  }
               };
            case 2:
               return new LocalVariableTableAttribute2$NumericMask() {
                  @NonNull
                  public Number getValue(int param1) {
                     return LocalVariableTableAttribute2.this.location.getProtoIds().readShort(v1 + (param1 << 1));
                  }
               };
            case 3:
            case 5:
            case 6:
            case 7:
            default:
               throw new MessageException("Invalid element width: %d", this.entryCount);
            case 4:
               return new LocalVariableTableAttribute2$NumericMask() {
                  @NonNull
                  public Number getValue(int param1) {
                     return LocalVariableTableAttribute2.this.location.getProtoIds().readInt(v1 + (param1 << 2));
                  }
               };
            case 8:
               return new LocalVariableTableAttribute2$NumericMask() {
                  @NonNull
                  public Number getValue(int param1) {
                     return LocalVariableTableAttribute2.this.location.getProtoIds().readLong(v1 + (param1 << 3));
                  }
               };
         }
      }
   }

    @Override
   public int getSize() {
      return 4 + (this.entryCount * this.entries + 1) / 2;
   }
}
