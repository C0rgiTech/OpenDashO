package com.preemptive.dasho.bytecode.instructions;

import com.preemptive.dasho.bytecode.attributes.CodeAttribute2;
import com.preemptive.dasho.bytecode.attributes.LineNumberTableAttribute;
import com.preemptive.dasho.bytecode.attributes.LocalVariableTableAttribute;
import com.preemptive.dasho.bytecode.attributes.LocalVariableTableAttribute3;
import com.preemptive.dasho.bytecode.attributes.ExceptionTableEntry;
import java.util.Iterator;

public final class InstructionWidener {
    public static void widenMethod(CodeAttribute2 param0) {
        byte[] v2;
        int v3;
        byte[] v1 = param0.getCode();
        int v4 = v1.length + (v3 = InstructionWidener.indexOf(v1, v2 = new byte[v1.length]));
        if (v4 > 65535) {
            throw new IllegalStateException("Widened method is too large: " + param0.getCode().length);
        }
        byte[] v5 = new byte[v4];
        InstructionWidener.replacePair(v1, v2);
        InstructionWidener.replaceTriple(v1, v5, v2);
        param0.setCode(v5);
        InstructionWidener.patchClassBytes(param0, v2);
        InstructionWidener.scanClassBytes(param0, v2);
    }

    private static void replaceTriple(byte[] param0, byte[] param1, byte[] param2) {
        int v3 = 0;
        int v4 = 0;
        while (v3 < param0.length) {
            if (param2[v3] != 0) {
                int v5 = InstructionWidener.alignIndex(param0, v3);
                switch (v5) {
                    case 18: {
                        assert (param2[v3] == 1);
                        ++v3;
                        param1[v4++] = 19;
                        param1[v4++] = 0;
                        param1[v4++] = param0[v3++];
                        break;
                    }
                    case 170: {
                        int v6 = 4 - v3 % 4;
                        param1[v4] = param0[v3];
                        v4 += v6 + param2[v3];
                        v3 += v6;
                        InstructionWidener.writeInt(param1, InstructionWidener.readInt(param0, v3), v4);
                        v3 += 4;
                        v4 += 4;
                        int v7 = InstructionWidener.readInt(param0, v3);
                        InstructionWidener.writeInt(param1, v7, v4);
                        v3 += 4;
                        v4 += 4;
                        int v8 = InstructionWidener.readInt(param0, v3);
                        InstructionWidener.writeInt(param1, v8, v4);
                        v3 += 4;
                        v4 += 4;
                        for (int v9 = 0; v9 <= v8 - v7; ++v9) {
                            InstructionWidener.writeInt(param1, InstructionWidener.readInt(param0, v3), v4);
                            v3 += 4;
                            v4 += 4;
                        }
                        break;
                    }
                    case 171: {
                        int v6 = 4 - v3 % 4;
                        param1[v4] = param0[v3];
                        v4 += v6 + param2[v3];
                        v3 += v6;
                        InstructionWidener.writeInt(param1, InstructionWidener.readInt(param0, v3), v4);
                        v3 += 4;
                        v4 += 4;
                        int v7 = InstructionWidener.readInt(param0, v3);
                        InstructionWidener.writeInt(param1, v7, v4);
                        v3 += 4;
                        v4 += 4;
                        for (int v9 = 0; v9 < v7; ++v9) {
                            InstructionWidener.writeInt(param1, InstructionWidener.readInt(param0, v3), v4);
                            v3 += 4;
                            v4 += 4;
                            InstructionWidener.writeInt(param1, InstructionWidener.readInt(param0, v3), v4);
                            v3 += 4;
                            v4 += 4;
                        }
                        break;
                    }
                    default: {
                        throw new RuntimeException("Failed sanity check in LDC widening. Patching instruction '" + OpcodeDescriptor.forOpcode(v5) + "' doesn't make sense.");
                    }
                }
            } else {
                param1[v4++] = param0[v3++];
            }
        }
    }

   private static void replacePair(byte[] param0, byte[] param1) {
      int v2 = 0;

      while (v2 < param0.length) {
         int v3 = alignIndex(param0, v2);
         switch (v3) {
            case 153:
            case 154:
            case 155:
            case 156:
            case 157:
            case 158:
            case 159:
            case 160:
            case 161:
            case 162:
            case 163:
            case 164:
            case 165:
            case 166:
            case 167:
            case 168:
            case 198:
            case 199:
               int var7 = readShort(param0, v2 + 1);
               var7 = findOpcode(param1, var7, v2, true);
               writeShort(param0, var7, v2 + 1);
               v2 += OpcodeDescriptor.forOpcode(v3).operandCount;
               break;
            case 169:
            case 172:
            case 173:
            case 174:
            case 175:
            case 176:
            case 177:
            case 178:
            case 179:
            case 180:
            case 181:
            case 182:
            case 183:
            case 184:
            case 185:
            case 186:
            case 187:
            case 188:
            case 189:
            case 190:
            case 191:
            case 192:
            case 193:
            case 194:
            case 195:
            case 197:
            default:
               int var6 = OpcodeDescriptor.forOpcode(v3).operandCount;
               v2 += var6 == 0 ? 1 : var6;
               break;
            case 170:
               v2 = findBytePair(param0, param1, v2);
               break;
            case 171:
               v2 = findPairFrom(param0, param1, v2);
               break;
            case 196:
               v2 = skipOperand(param0, v2);
               break;
            case 200:
            case 201:
               int v4 = readInt(param0, v2 + 1);
               v4 = findOpcode(param1, v4, v2, false);
               writeInt(param0, v4, v2 + 1);
               v2 += OpcodeDescriptor.forOpcode(v3).operandCount;
         }
      }
   }

    private static int findBytePair(byte[] param0, byte[] param1, int param2) {
        int v3 = param2;
        while (++param2 % 4 != 0) {
        }
        InstructionWidener.writeInt(param0, InstructionWidener.findOpcode(param1, InstructionWidener.readInt(param0, param2), v3, false), param2);
        int v4 = InstructionWidener.readInt(param0, param2 += 4);
        int v5 = InstructionWidener.readInt(param0, param2 += 4);
        param2 += 4;
        int v6 = 0;
        while (v6 <= v5 - v4) {
            InstructionWidener.writeInt(param0, InstructionWidener.findOpcode(param1, InstructionWidener.readInt(param0, param2), v3, false), param2);
            param2 += 4;
            ++v6;
        }
        return param2;
    }

    private static int findPairFrom(byte[] param0, byte[] param1, int param2) {
        int v3 = param2;
        while (++param2 % 4 != 0) {
        }
        InstructionWidener.writeInt(param0, InstructionWidener.findOpcode(param1, InstructionWidener.readInt(param0, param2), v3, false), param2);
        int v4 = InstructionWidener.readInt(param0, param2 += 4);
        param2 += 4;
        int v5 = 0;
        while (v5 < v4) {
            InstructionWidener.writeInt(param0, InstructionWidener.findOpcode(param1, InstructionWidener.readInt(param0, param2 += 4), v3, false), param2);
            param2 += 4;
            ++v5;
        }
        return param2;
    }

    private static int findOpcode(byte[] param0, int param1, int param2, boolean param3) {
        block4: {
            int v42;
            block6: {
                block5: {
                    block3: {
                        block2: {
                            if (param1 >= 0) break block2;
                            v42 = 0;
                            break block3;
                        }
                        if (param1 <= 0) break block4;
                        v42 = 0;
                        break block5;
                    }
                    for (int v5 = param2 + param1; v5 < param2; v42 += param0[v5], ++v5) {
                    }
                    break block6;
                }
                for (int v5 = param2; v5 < param2 + param1; v42 += param0[v5], ++v5) {
                }
                param1 += v42;
                break block4;
            }
            param1 -= v42;
        }
        if (!param3) return param1;
        if (Short.MAX_VALUE < param1) throw new IllegalStateException("Widened offset is out of range: " + param1);
        if (Short.MIN_VALUE <= param1) return param1;
        throw new IllegalStateException("Widened offset is out of range: " + param1);
    }

    private static void patchClassBytes(CodeAttribute2 param0, byte[] param1) {
        Iterator<ExceptionTableEntry> v2 = param0.getExceptionTable().iterator();
        while (v2.hasNext()) {
            ExceptionTableEntry v3 = v2.next();
            int v4 = v3.getClassIndex();
            int v5 = v3.getProtoIndex();
            int v6 = v3.getNameIndex();
            v3.setPosition(v4 + InstructionWidener.readUnsignedShort(param1, v4), v5 + InstructionWidener.readUnsignedShort(param1, v5), v6 + InstructionWidener.readUnsignedShort(param1, v6));
        }
        return;
    }

   private static void scanClassBytes(CodeAttribute2 param0, byte[] param1) {
      for (Object v3 : param0.getAttributes()) {
         if (v3 instanceof LocalVariableTableAttribute3) {
            for (LocalVariableTableAttribute3.LocalVariableEntry var12 : (LocalVariableTableAttribute3)v3) {
               int var14 = var12.getStartPc();
               int var15 = var12.getLength();
               int var16 = readUnsignedShort(param1, var14);
               var12.setRange(var14 + var16, var15 + readUnsignedShort(param1, var14 + var15) - var16);
            }
         } else if (v3 instanceof LocalVariableTableAttribute) {
            for (LocalVariableTableAttribute.LocalVariable var11 : (LocalVariableTableAttribute)v3) {
               int var13 = var11.getStartPc();
               int v7 = var11.getLength();
               int v8 = readUnsignedShort(param1, var13);
               var11.setRange(var13 + v8, v7 + readUnsignedShort(param1, var13 + v7) - v8);
            }
         } else if (v3 instanceof LineNumberTableAttribute) {
            for (LineNumberTableAttribute.LineNumberEntry v5 : (LineNumberTableAttribute)v3) {
               int v6 = v5.getStartPc();
               v5.setStartPc(v6 + readUnsignedShort(param1, v6));
            }
         }
      }
   }

   private static int indexOf(byte[] param0, byte[] param1) {
      int v2 = 0;
      int v3 = 0;

      while (v3 < param0.length) {
         int v4 = v3;
         int v5 = alignIndex(param0, v3);
         switch (v5) {
            case 18:
               param1[v3] = 1;
            default:
               int v6 = OpcodeDescriptor.forOpcode(v5).operandCount;
               v3 += v6 == 0 ? 1 : v6;
               break;
            case 170:
               v3 = lastIndexOf(param0, param1, v3);
               break;
            case 171:
               v3 = indexOfFrom(param0, param1, v3);
               break;
            case 196:
               v3 = skipOperand(param0, v3);
         }

         v2 += param1[v4];
      }

      return v2;
   }

    private static int indexOfFrom(byte[] param0, byte[] param1, int param2) {
        int v3 = InstructionWidener.readUnsignedShort(param1, param2);
        int v4 = 4 - param2 % 4;
        int v5 = 4 - (param2 + v3) % 4;
        param1[param2] = (byte)(v5 - v4);
        while (++param2 % 4 != 0) {
        }
        int v6 = InstructionWidener.readInt(param0, param2 += 4);
        return (param2 += 4) + (v6 << 3);
    }

    private static int lastIndexOf(byte[] param0, byte[] param1, int param2) {
        int v3 = InstructionWidener.readUnsignedShort(param1, param2);
        int v4 = 4 - param2 % 4;
        int v5 = 4 - (param2 + v3) % 4;
        param1[param2] = (byte)(v5 - v4);
        while (++param2 % 4 != 0) {
        }
        int v6 = InstructionWidener.readInt(param0, param2 += 4);
        int v7 = InstructionWidener.readInt(param0, param2 += 4);
        return (param2 += 4) + (v7 - v6 + 1 << 2);
    }

    private static int skipOperand(byte[] param0, int param1) {
        int v2;
        param1 = (v2 = InstructionWidener.alignIndex(param0, ++param1)) == 132 ? (param1 += 5) : (param1 += 3);
        return param1;
    }

    private static int alignIndex(byte[] param0, int param1) {
        int n;
        int v2 = param0[param1];
        if (v2 < 0) {
            n = v2 + 256;
            return n;
        }
        n = v2;
        return n;
    }

    private static int readUnsignedShort(byte[] param0, int param1) {
        int v2 = 0;
        int v3 = 0;
        while (v3 < param1) {
            v2 += param0[v3];
            ++v3;
        }
        return v2;
    }

    private static int readShort(byte[] param0, int param1) {
        return (short)((param0[param1] & 0xFF) << 8 | param0[param1 + 1] & 0xFF);
    }

    private static void writeShort(byte[] param0, int param1, int param2) {
        param0[param2] = (byte)(param1 >> 8 & 0xFF);
        param0[param2 + 1] = (byte)(param1 & 0xFF);
    }

    private static int readInt(byte[] param0, int param1) {
        return (param0[param1] & 0xFF) << 24 | (param0[param1 + 1] & 0xFF) << 16 | (param0[param1 + 2] & 0xFF) << 8 | param0[param1 + 3] & 0xFF;
    }

    private static void writeInt(byte[] param0, int param1, int param2) {
        param0[param2] = (byte)(param1 >> 24 & 0xFF);
        param0[param2 + 1] = (byte)(param1 >> 16 & 0xFF);
        param0[param2 + 2] = (byte)(param1 >> 8 & 0xFF);
        param0[param2 + 3] = (byte)(param1 & 0xFF);
    }
}
