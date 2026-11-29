package com.preemptive.dasho.android.dex;
import com.preemptive.dasho.support.collections.RangeMap;


import com.preemptive.dasho.android.AndroidApiLevelMapper;
import com.preemptive.dasho.support.collections.CollectionFactory;
import com.preemptive.dasho.annotations.NonNull;
import java.util.EnumMap;
import java.util.HashMap;
import javax.annotation.Nullable;

public class OpcodeMetadata {
    public final int minValue;
    public final int maxValue;
    @NonNull
    private final Opcode[] operands;
    @NonNull
    private final EnumMap<Opcode, Short> byOpcode;
    @NonNull
    private final HashMap<String, Opcode> indexMap;

    @NonNull
    public static OpcodeMetadata create(int param0) {
        return new OpcodeMetadata(param0, -1);
    }

    @NonNull
    public static OpcodeMetadata forOpcode(int param0) {
        return new OpcodeMetadata(-1, param0);
    }

    @NonNull
    public static OpcodeMetadata valueOfOpcode(int param0) {
        int v1 = AndroidApiLevelMapper.bucketToLevel(param0);
        if (v1 == -1) {
            throw new RuntimeException("Unsupported dex version " + param0);
        }
        return new OpcodeMetadata(v1, -1);
    }

    @NonNull
    public static OpcodeMetadata next() {
        return OpcodeMetadata.create(20);
    }

   private OpcodeMetadata(int param1, int param2) {
      if (param1 >= 21) {
         this.minValue = param1;
         this.maxValue = AndroidApiLevelMapper.bucketToThreshold(param1);
      } else if (param2 >= 0 && param2 < 39) {
         this.minValue = AndroidApiLevelMapper.classifyApiLevel(param2);
         this.maxValue = param2;
      } else {
         this.minValue = param1;
         this.maxValue = param2;
      }

      this.byOpcode = new EnumMap<>(Opcode.class);
      this.indexMap = CollectionFactory.newHashMap();
      this.operands = new Opcode[256];
      int v3;
      if (this.isEmpty()) {
         v3 = this.maxValue;
      } else {
         v3 = this.minValue;
      }

      for (Opcode v7 : Opcode.values()) {
         RangeMap v8;
         if (this.isEmpty()) {
            v8 = v7.secondUnitMap;
         } else {
            v8 = v7.firstUnitMap;
         }

         var v9 = (Short)v8.get(v3);
         if (v9 != null) {
            if (!v7.format.isPayload) {
               this.operands[v9] = v7;
            }

            this.byOpcode.put(v7, v9);
            this.indexMap.put(v7.opcodeName.toLowerCase(), v7);
         }
      }
   }

    @Nullable
    public Opcode operandCount(int param1) {
        switch (param1) {
            case 768: {
                return Opcode.ARRAY_PAYLOAD;
            }
            case 512: {
                return Opcode.SPARSE_SWITCH_PAYLOAD;
            }
            case 256: {
                return Opcode.PACKED_SWITCH_PAYLOAD;
            }
        }
        if (param1 < 0 || param1 >= this.operands.length) {
            return null;
        }
        return this.operands[param1];
    }

    @Nullable
    public Short indexOfOperand(@NonNull Opcode param1) {
        return this.byOpcode.get((Object)param1);
    }

    public boolean isEmpty() {
        if (this.maxValue == -1) return false;
        return true;
    }
}
