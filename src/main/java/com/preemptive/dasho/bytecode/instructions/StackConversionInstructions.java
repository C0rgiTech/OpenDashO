package com.preemptive.dasho.bytecode.instructions;

import com.preemptive.dasho.bytecode.constantpool.ConstantFactory;
import com.preemptive.dasho.bytecode.constantpool.IntegerConstant;
import com.preemptive.dasho.support.collections.RangeRandomizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StackConversionInstructions {
    public static List<BytecodeInstruction> newObjectInstructions() {
        int v3;
        ArrayList<BytecodeInstruction> v0 = new ArrayList<BytecodeInstruction>();
        IntegerConstant v1 = ConstantFactory.createIntegerConstant(RangeRandomizer.nextInt(1, 43));
        IntegerConstant v2 = ConstantFactory.createIntegerConstant(RangeRandomizer.nextInt(1, 43));
        v0.add(BytecodeInstruction.create(19).withConstant(v1));
        v0.add(BytecodeInstruction.create(19).withConstant(v2));
        switch (RangeRandomizer.nextInt(0, 4)) {
            case 2: {
                v3 = 104;
                break;
            }
            default: {
                v3 = 96;
                break;
            }
            case 1: {
                v3 = 100;
                break;
            }
            case 3: {
                v3 = 108;
            }
        }
        v0.add(BytecodeInstruction.create(v3));
        v0.add(BytecodeInstruction.create(87));
        return v0;
    }

   public static List<BytecodeInstruction> forTypePair(String param0, String param1) {
      if (param1.equals("")) {
         return forDescriptor(param0, false);
      } else if (param0.equals("")) {
         return forDescriptor(param1, true);
      } else if (param0.startsWith(param1)) {
         return forDescriptor(param0.substring(param1.length()), false);
      } else if (param1.startsWith(param0)) {
         return forDescriptor(param1.substring(param0.length()), true);
      } else {
         while (!param0.isEmpty()) {
            var v2 = extractTypeToken(param0);
            var v3 = extractTypeToken(param1);
            if (!v2.equals(v3)) {
               break;
            }

            param0 = param0.substring(v2.length());
            param1 = param1.substring(v3.length());
         }

         var var4 = forDescriptor(param0, false);
         var4.addAll(forDescriptor(param1, true));
         return var4;
      }
   }

    private static String extractTypeToken(String param0) {
        if (param0.isEmpty()) {
            return "";
        }
        int v1 = 0;
        v1 = 1;
        char v2 = param0.charAt(0);
        while (v2 == '[') {
            v2 = param0.charAt(v1++);
        }
        if (v2 == 'L') {
            return param0.substring(0, param0.indexOf(59) + 1);
        }
        return param0.substring(0, v1);
    }

    private static List<BytecodeInstruction> forDescriptor(String param0, boolean param1) {
        ArrayList<BytecodeInstruction> v2 = new ArrayList<BytecodeInstruction>();
        int v3 = param0.length();
        char[] v4 = param0.toCharArray();
        int v5 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v5;
            }
            if (v5 >= v3) {
                if (param1) return v2;
                Collections.reverse(v2);
                return v2;
            }
            char v6 = v4[v5];
            if (v6 == ';') continue;
            if (v6 == '[') {
                int v7 = 1;
                while (v4[v5 + v7] == '[') {
                    ++v7;
                }
                char v8 = v4[v5 + v7];
                v5 += v7;
                if (v8 == 'L') {
                    v5 = param0.indexOf(59, v5);
                }
            }
            if (v6 == 'L') {
                v5 = param0.indexOf(59, v5);
            }
            if (param1) {
                StackConversionInstructions.emitConstInstruction(v2, v6);
                continue;
            }
            v2.add(BytecodeInstruction.create(StackConversionInstructions.getConstOpcode(v6)));
        }
    }

    private static int getConstOpcode(char param0) {
        switch (param0) {
            default: {
                return 87;
            }
            case 'D':
            case 'J':
        }
        return 88;
    }

    private static void emitConstInstruction(List<BytecodeInstruction> param0, char param1) {
        switch (param1) {
            case 'Z': {
                param0.add(BytecodeInstruction.create(3));
                return;
            }
            case 'B': {
                param0.add(BytecodeInstruction.create(16).withOperandByte(0));
                return;
            }
            default: {
                param0.add(BytecodeInstruction.create(1));
                return;
            }
            case 'D': {
                param0.add(BytecodeInstruction.create(15));
                return;
            }
            case 'S': {
                param0.add(BytecodeInstruction.create(17).withOperandByte(1));
                return;
            }
            case 'C':
            case 'I': {
                param0.add(BytecodeInstruction.create(4));
                return;
            }
            case 'F': {
                param0.add(BytecodeInstruction.create(12));
                return;
            }
            case 'J':
        }
        param0.add(BytecodeInstruction.create(9));
    }
}
