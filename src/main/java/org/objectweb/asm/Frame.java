package org.objectweb.asm;

import org.objectweb.asm.ByteVector;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodWriter;
import org.objectweb.asm.Symbol;
import org.objectweb.asm.SymbolTable;
import org.objectweb.asm.Type;

public class Frame {
    public Label owner;
    private int[] inputLocals;
    private int[] inputStack;
    private int[] outputLocals;
    private int[] outputStack;
    private short outputStackStart;
    private short outputStackTop;
    private int initializationCount;
    private int[] initializations;

    public Frame(Label param1) {
        this.owner = param1;
    }

    public final void copyFrom(Frame param1) {
        this.inputLocals = param1.inputLocals;
        this.inputStack = param1.inputStack;
        this.outputStackStart = 0;
        this.outputLocals = param1.outputLocals;
        this.outputStack = param1.outputStack;
        this.outputStackTop = param1.outputStackTop;
        this.initializationCount = param1.initializationCount;
        this.initializations = param1.initializations;
    }

    public static int getAbstractTypeFromApiFormat(SymbolTable param0, Object param1) {
        if (param1 instanceof Integer) {
            return 0x400000 | (Integer)param1;
        }
        if (param1 instanceof String) {
            String v2 = Type.getObjectType((String)param1).getDescriptor();
            return Frame.getAbstractTypeFromDescriptor(param0, v2, 0);
        }
        Label v2 = (Label)param1;
        if ((v2.flags & 4) != 0) {
            return 0xC00000 | param0.addUninitializedType("", v2.bytecodeOffset);
        }
        return 0x1000000 | param0.addLabelType("", v2);
    }

    public static int getAbstractTypeFromInternalName(SymbolTable param0, String param1) {
        return 0x800000 | param0.addTypeConstant(param1);
    }

    /*
     * Exception decompiling
     */
    private static int getAbstractTypeFromDescriptor(SymbolTable param0, String param1, int param2) {
        int v3;
        switch (param1.charAt(param2)) {
            case 'B':
            case 'C':
            case 'I':
            case 'S':
            case 'Z': {
                return 0x400001;
            }
            case 'D': {
                return 0x400003;
            }
            case 'F': {
                return 0x400002;
            }
            case 'J': {
                return 0x400004;
            }
            case 'L': {
                String v4 = param1.substring(param2 + 1, param1.length() - 1);
                return 0x800000 | param0.addTypeConstant(v4);
            }
            case 'V': {
                return 0;
            }
            case '[': {
                int v4 = param2 + 1;
                while (param1.charAt(v4) == '[') {
                    ++v4;
                }
                switch (param1.charAt(v4)) {
                    case 'B': {
                        v3 = 0x40000A;
                        break;
                    }
                    case 'C': {
                        v3 = 0x40000B;
                        break;
                    }
                    case 'D': {
                        v3 = 0x400003;
                        break;
                    }
                    case 'F': {
                        v3 = 0x400002;
                        break;
                    }
                    case 'I': {
                        v3 = 0x400001;
                        break;
                    }
                    case 'J': {
                        v3 = 0x400004;
                        break;
                    }
                    case 'S': {
                        v3 = 0x40000C;
                        break;
                    }
                    case 'Z': {
                        v3 = 0x400009;
                        break;
                    }
                    case 'L': {
                        String v5 = param1.substring(v4 + 1, param1.length() - 1);
                        v3 = 0x800000 | param0.addTypeConstant(v5);
                        break;
                    }
                    default: {
                        throw new IllegalArgumentException(Frame.invalidDescriptorFragmentMessage(param1.substring(v4)));
                    }
                }
                return (v4 - param2) << 26 | v3;
            }
            default: {
                throw new IllegalArgumentException(Frame.invalidDescriptorMessage(param1.substring(param2)));
            }
        }
    }

    private static /* synthetic */ String invalidDescriptorFragmentMessage(String param0) {
        return "Invalid descriptor fragment: " + param0;
    }

    private static /* synthetic */ String invalidDescriptorMessage(String param0) {
        return "Invalid descriptor: " + param0;
    }

    public final void setInputFrameFromDescriptor(SymbolTable param1, int param2, String param3, int param4) {
        this.inputLocals = new int[param4];
        this.inputStack = new int[0];
        int v5 = 0;
        if ((param2 & 8) == 0) {
            if ((param2 & 0x40000) == 0) {
                v5 = 1;
                this.inputLocals[0] = 0x800000 | param1.addTypeConstant(param1.getClassName());
            } else {
                v5 = 1;
                this.inputLocals[0] = 0x400006;
            }
        }
        Type[] v6 = Type.getArgumentTypes(param3);
        int v7 = v6.length;
        int v8 = 0;
        while (true) {
            if (v8 >= v7) {
                while (true) {
                    if (v5 >= param4) {
                        return;
                    }
                    this.inputLocals[v5++] = 0x400000;
                }
            }
            Type v9 = v6[v8];
            int v10 = Frame.getAbstractTypeFromDescriptor(param1, v9.getDescriptor(), 0);
            this.inputLocals[v5++] = v10;
            if (v10 == 0x400004 || v10 == 0x400003) {
                this.inputLocals[v5++] = 0x400000;
            }
            ++v8;
        }
    }

   public final void setInputFrameFromApiFormat(SymbolTable param1, int param2, Object[] param3, int param4, Object[] param5) {
      int v6 = 0;

      for (int v7 = 0; v7 < param2; v7++) {
         this.inputLocals[v6++] = getAbstractTypeFromApiFormat(param1, param3[v7]);
         if (param3[v7] == null || param3[v7] == null) {
            this.inputLocals[v6++] = 4194304;
         }
      }

      while (v6 < this.inputLocals.length) {
         this.inputLocals[v6++] = 4194304;
      }

      int var10 = 0;

      for (int v8 = 0; v8 < param4; v8++) {
         if (param5[v8] == null || param5[v8] == null) {
            var10++;
         }
      }

      this.inputStack = new int[param4 + var10];
      int var11 = 0;

      for (int v9 = 0; v9 < param4; v9++) {
         this.inputStack[var11++] = getAbstractTypeFromApiFormat(param1, param5[v9]);
         if (param5[v9] == null || param5[v9] == null) {
            this.inputStack[var11++] = 4194304;
         }
      }

      this.outputStackTop = 0;
      this.initializationCount = 0;
   }

    public final int getInputStackSize() {
        return this.inputStack.length;
    }

    private final int getOutputLocalType(int param1) {
        if (this.outputLocals == null) return 0x1400000 | param1;
        if (param1 >= this.outputLocals.length) {
            return 0x1400000 | param1;
        }
        int v2 = this.outputLocals[param1];
        if (v2 != 0) return v2;
        this.outputLocals[param1] = 0x1400000 | param1;
        return this.outputLocals[param1];
    }

    private final void setOutputLocal(int param1, int param2) {
        int v3;
        if (this.outputLocals == null) {
            this.outputLocals = new int[10];
        }
        if (param1 >= (v3 = this.outputLocals.length)) {
            int[] v4 = new int[Math.max(param1 + 1, 2 * v3)];
            System.arraycopy(this.outputLocals, 0, v4, 0, v3);
            this.outputLocals = v4;
        }
        this.outputLocals[param1] = param2;
    }

    private final void pushOutputValue(int param1) {
        int v2;
        if (this.outputStack == null) {
            this.outputStack = new int[10];
        }
        if (this.outputStackTop >= (v2 = this.outputStack.length)) {
            int[] v3 = new int[Math.max(this.outputStackTop + 1, 2 * v2)];
            System.arraycopy(this.outputStack, 0, v3, 0, v2);
            this.outputStack = v3;
        }
        short s = this.outputStackTop;
        this.outputStackTop = (short)(s + 1);
        this.outputStack[s] = param1;
        short v3 = (short)(this.outputStackStart + this.outputStackTop);
        if (v3 <= this.owner.outputStackMax) return;
        this.owner.outputStackMax = v3;
    }

    private final void push(SymbolTable param1, String param2) {
        int v3 = param2.charAt(0) == '(' ? Type.CHAR_TYPE(param2) : 0;
        int v4 = Frame.getAbstractTypeFromDescriptor(param1, param2, v3);
        if (v4 == 0) return;
        this.pushOutputValue(v4);
        if (v4 != 0x400004) {
            if (v4 != 0x400003) return;
        }
        this.pushOutputValue(0x400000);
    }

    private final int pop() {
        if (this.outputStackTop > 0) {
            this.outputStackTop = (short)(this.outputStackTop - 1);
            return this.outputStack[this.outputStackTop];
        }
        this.outputStackStart = (short)(this.outputStackStart - 1);
        return 0x1800000 | -this.outputStackStart;
    }

    private final void popValues(int param1) {
        if (this.outputStackTop >= param1) {
            this.outputStackTop = (short)(this.outputStackTop - param1);
            return;
        }
        this.outputStackStart = (short)(this.outputStackStart - (param1 - this.outputStackTop));
        this.outputStackTop = 0;
    }

    private final void popByDescriptor(String param1) {
        char v2 = param1.charAt(0);
        if (v2 != '(') {
            if (v2 == 'J' || v2 == 'D') {
                this.popValues(2);
            } else {
                this.popValues(1);
            }
        } else {
            this.popValues((Type.getArgumentsAndReturnSizes(param1) >> 2) - 1);
        }
    }

    private final void addInitialization(int param1) {
        int v2;
        if (this.initializations == null) {
            this.initializations = new int[2];
        }
        if (this.initializationCount >= (v2 = this.initializations.length)) {
            int[] v3 = new int[Math.max(this.initializationCount + 1, 2 * v2)];
            System.arraycopy(this.initializations, 0, v3, 0, v2);
            this.initializations = v3;
        }
        this.initializations[this.initializationCount++] = param1;
    }

    private final int getInitializedType(SymbolTable param1, int param2) {
        if (param2 == 0x400006 || (param2 & 0xFFC00000) == 0xC00000 || (param2 & 0xFFC00000) == 0x1000000) {
            for (int v3 = 0; v3 < this.initializationCount; ++v3) {
                int v4 = this.initializations[v3];
                int v5 = v4 & 0xFC000000;
                int v6 = v4 & 0x3C00000;
                int v7 = v4 & 0xFFFFF;
                if (v6 == 0x1400000) {
                    v4 = v5 + this.inputLocals[v7];
                } else if (v6 == 0x1800000) {
                    v4 = v5 + this.inputStack[this.inputStack.length - v7];
                }
                if (param2 != v4) continue;
                if (param2 != 0x400006) {
                    return 0x800000 | param1.addTypeConstant(param1.getExtendedSymbol((int)(param2 & 0xFFFFF)).descriptor);
                }
                return 0x800000 | param1.addTypeConstant(param1.getClassName());
            }
        }
        return param2;
    }

    /*
     * Exception decompiling
     */
public void execute(int param1, int param2, Symbol param3, SymbolTable param4) {
    switch (param1) {
        case 0:
        case 116:
        case 117:
        case 118:
        case 119:
        case 145:
        case 146:
        case 147:
        case 167:
        case 177:
            break;
        case 1:
            this.pushOutputValue(4194309);
            break;
        case 2:
        case 3:
        case 4:
        case 5:
        case 6:
        case 7:
        case 8:
        case 16:
        case 17:
        case 21:
            this.pushOutputValue(4194305);
            break;
        case 9:
        case 10:
        case 22:
            this.pushOutputValue(4194308);
            this.pushOutputValue(4194304);
            break;
        case 11:
        case 12:
        case 13:
        case 23:
            this.pushOutputValue(4194306);
            break;
        case 14:
        case 15:
        case 24:
            this.pushOutputValue(4194307);
            this.pushOutputValue(4194304);
            break;
        case 18:
            switch (param3.tag) {
                case 3:
                    this.pushOutputValue(4194305);
                    return;
                case 4:
                    this.pushOutputValue(4194306);
                    return;
                case 5:
                    this.pushOutputValue(4194308);
                    this.pushOutputValue(4194304);
                    return;
                case 6:
                    this.pushOutputValue(4194307);
                    this.pushOutputValue(4194304);
                    return;
                case 7:
                    this.pushOutputValue(8388608 | param4.addTypeConstant("java/lang/Class"));
                    return;
                case 8:
                    this.pushOutputValue(8388608 | param4.addTypeConstant("java/lang/String"));
                    return;
                case 9:
                case 10:
                case 11:
                case 12:
                case 13:
                case 14:
                default:
                    throw new AssertionError();
                case 15:
                    this.pushOutputValue(8388608 | param4.addTypeConstant("java/lang/invoke/MethodHandle"));
                    return;
                case 16:
                    this.pushOutputValue(8388608 | param4.addTypeConstant("java/lang/invoke/MethodType"));
                    return;
                case 17:
                    this.push(param4, param3.descriptor);
                    return;
            }
        case 19:
        case 20:
        case 26:
        case 27:
        case 28:
        case 29:
        case 30:
        case 31:
        case 32:
        case 33:
        case 34:
        case 35:
        case 36:
        case 37:
        case 38:
        case 39:
        case 40:
        case 41:
        case 42:
        case 43:
        case 44:
        case 45:
        case 59:
        case 60:
        case 61:
        case 62:
        case 63:
        case 64:
        case 65:
        case 66:
        case 67:
        case 68:
        case 69:
        case 70:
        case 71:
        case 72:
        case 73:
        case 74:
        case 75:
        case 76:
        case 77:
        case 78:
        case 196:
        default:
            throw new IllegalArgumentException();
        case 25:
            this.pushOutputValue(this.getOutputLocalType(param2));
            break;
        case 46:
        case 51:
        case 52:
        case 53:
        case 96:
        case 100:
        case 104:
        case 108:
        case 112:
        case 120:
        case 122:
        case 124:
        case 126:
        case 128:
        case 130:
        case 136:
        case 142:
        case 149:
        case 150:
            this.popValues(2);
            this.pushOutputValue(4194305);
            break;
        case 47:
        case 143:
            this.popValues(2);
            this.pushOutputValue(4194308);
            this.pushOutputValue(4194304);
            break;
        case 48:
        case 98:
        case 102:
        case 106:
        case 110:
        case 114:
        case 137:
        case 144:
            this.popValues(2);
            this.pushOutputValue(4194306);
            break;
        case 49:
        case 138:
            this.popValues(2);
            this.pushOutputValue(4194307);
            this.pushOutputValue(4194304);
            break;
        case 50:
            this.popValues(1);
            int var20 = this.pop();
            this.pushOutputValue(var20 == 4194309 ? var20 : -67108864 + var20);
            break;
        case 54:
        case 56:
        case 58:
            int var19 = this.pop();
            this.setOutputLocal(param2, var19);
            if (param2 > 0) {
                int var22 = this.getOutputLocalType(param2 - 1);
                if (var22 != 4194308 && var22 != 4194307) {
                    if ((var22 & 62914560) == 20971520 || (var22 & 62914560) == 25165824) {
                        this.setOutputLocal(param2 - 1, var22 | 1048576);
                    }
                } else {
                    this.setOutputLocal(param2 - 1, 4194304);
                }
            }
            break;
        case 55:
        case 57:
            this.popValues(1);
            int var18 = this.pop();
            this.setOutputLocal(param2, var18);
            this.setOutputLocal(param2 + 1, 4194304);
            if (param2 > 0) {
                int var21 = this.getOutputLocalType(param2 - 1);
                if (var21 != 4194308 && var21 != 4194307) {
                    if ((var21 & 62914560) == 20971520 || (var21 & 62914560) == 25165824) {
                        this.setOutputLocal(param2 - 1, var21 | 1048576);
                    }
                } else {
                    this.setOutputLocal(param2 - 1, 4194304);
                }
            }
            break;
        case 79:
        case 81:
        case 83:
        case 84:
        case 85:
        case 86:
            this.popValues(3);
            break;
        case 80:
        case 82:
            this.popValues(4);
            break;
        case 87:
        case 153:
        case 154:
        case 155:
        case 156:
        case 157:
        case 158:
        case 170:
        case 171:
        case 172:
        case 174:
        case 176:
        case 191:
        case 194:
        case 195:
        case 198:
        case 199:
            this.popValues(1);
            break;
        case 88:
        case 159:
        case 160:
        case 161:
        case 162:
        case 163:
        case 164:
        case 165:
        case 166:
        case 173:
        case 175:
            this.popValues(2);
            break;
        case 89:
            int var17 = this.pop();
            this.pushOutputValue(var17);
            this.pushOutputValue(var17);
            break;
        case 90:
            int var16 = this.pop();
            int var27 = this.pop();
            this.pushOutputValue(var16);
            this.pushOutputValue(var27);
            this.pushOutputValue(var16);
            break;
        case 91:
            int var15 = this.pop();
            int var26 = this.pop();
            int var29 = this.pop();
            this.pushOutputValue(var15);
            this.pushOutputValue(var29);
            this.pushOutputValue(var26);
            this.pushOutputValue(var15);
            break;
        case 92:
            int var14 = this.pop();
            int var25 = this.pop();
            this.pushOutputValue(var25);
            this.pushOutputValue(var14);
            this.pushOutputValue(var25);
            this.pushOutputValue(var14);
            break;
        case 93:
            int var13 = this.pop();
            int var24 = this.pop();
            int var28 = this.pop();
            this.pushOutputValue(var24);
            this.pushOutputValue(var13);
            this.pushOutputValue(var28);
            this.pushOutputValue(var24);
            this.pushOutputValue(var13);
            break;
        case 94:
            int var12 = this.pop();
            int var23 = this.pop();
            int v8 = this.pop();
            int v9 = this.pop();
            this.pushOutputValue(var23);
            this.pushOutputValue(var12);
            this.pushOutputValue(v9);
            this.pushOutputValue(v8);
            this.pushOutputValue(var23);
            this.pushOutputValue(var12);
            break;
        case 95:
            int var11 = this.pop();
            int v7 = this.pop();
            this.pushOutputValue(var11);
            this.pushOutputValue(v7);
            break;
        case 97:
        case 101:
        case 105:
        case 109:
        case 113:
        case 127:
        case 129:
        case 131:
            this.popValues(4);
            this.pushOutputValue(4194308);
            this.pushOutputValue(4194304);
            break;
        case 99:
        case 103:
        case 107:
        case 111:
        case 115:
            this.popValues(4);
            this.pushOutputValue(4194307);
            this.pushOutputValue(4194304);
            break;
        case 121:
        case 123:
        case 125:
            this.popValues(3);
            this.pushOutputValue(4194308);
            this.pushOutputValue(4194304);
            break;
        case 132:
            this.setOutputLocal(param2, 4194305);
            break;
        case 133:
        case 140:
            this.popValues(1);
            this.pushOutputValue(4194308);
            this.pushOutputValue(4194304);
            break;
        case 134:
            this.popValues(1);
            this.pushOutputValue(4194306);
            break;
        case 135:
        case 141:
            this.popValues(1);
            this.pushOutputValue(4194307);
            this.pushOutputValue(4194304);
            break;
        case 139:
        case 190:
        case 193:
            this.popValues(1);
            this.pushOutputValue(4194305);
            break;
        case 148:
        case 151:
        case 152:
            this.popValues(4);
            this.pushOutputValue(4194305);
            break;
        case 168:
        case 169:
            throw new IllegalArgumentException("JSR/RET are not supported with computeFrames option");
        case 178:
            this.push(param4, param3.descriptor);
            break;
        case 179:
            this.popByDescriptor(param3.descriptor);
            break;
        case 180:
            this.popValues(1);
            this.push(param4, param3.descriptor);
            break;
        case 181:
            this.popByDescriptor(param3.descriptor);
            this.pop();
            break;
        case 182:
        case 183:
        case 184:
        case 185:
            this.popByDescriptor(param3.descriptor);
            if (param1 != 184) {
                int v5 = this.pop();
                if (param1 == 183 && param3.name.charAt(0) == '<') {
                    this.addInitialization(v5);
                }
            }

            this.push(param4, param3.descriptor);
            break;
        case 186:
            this.popByDescriptor(param3.descriptor);
            this.push(param4, param3.descriptor);
            break;
        case 187:
            this.pushOutputValue(12582912 | param4.addUninitializedType(param3.descriptor, param2));
            break;
        case 188:
            this.pop();
            switch (param2) {
                case 4:
                    this.pushOutputValue(71303177);
                    return;
                case 5:
                    this.pushOutputValue(71303179);
                    return;
                case 6:
                    this.pushOutputValue(71303170);
                    return;
                case 7:
                    this.pushOutputValue(71303171);
                    return;
                case 8:
                    this.pushOutputValue(71303178);
                    return;
                case 9:
                    this.pushOutputValue(71303180);
                    return;
                case 10:
                    this.pushOutputValue(71303169);
                    return;
                case 11:
                    this.pushOutputValue(71303172);
                    return;
                default:
                    throw new IllegalArgumentException();
            }
        case 189:
            String v6 = param3.descriptor;
            this.pop();
            if (v6.charAt(0) == '[') {
                this.push(param4, bracketPrefixedName(v6));
            } else {
                this.pushOutputValue(75497472 | param4.addTypeConstant(v6));
            }
            break;
        case 192:
            String v10 = param3.descriptor;
            this.pop();
            if (v10.charAt(0) == '[') {
                this.push(param4, v10);
            } else {
                this.pushOutputValue(8388608 | param4.addTypeConstant(v10));
            }
            break;
        case 197:
            this.popValues(param2);
            this.push(param4, param3.descriptor);
    }
    }

    private static /* synthetic */ String bracketPrefixedName(String param0) {
        return "[" + param0;
    }

    private final int resolveLocalOrStackEntry(int param1, int param2) {
        int v3 = param1 & 0xFC000000;
        int v4 = param1 & 0x3C00000;
        if (v4 == 0x1400000) {
            int v5 = v3 + this.inputLocals[param1 & 0xFFFFF];
            if ((param1 & 0x100000) == 0) return v5;
            if (v5 == 0x400004) return 0x400000;
            if (v5 != 0x400003) return v5;
            return 0x400000;
        }
        if (v4 != 0x1800000) return param1;
        int v5 = v3 + this.inputStack[param2 - (param1 & 0xFFFFF)];
        if ((param1 & 0x100000) == 0) return v5;
        if (v5 == 0x400004) return 0x400000;
        if (v5 != 0x400003) return v5;
        return 0x400000;
    }

   public final boolean merge(SymbolTable param1, Frame param2, int param3) {
      boolean v4 = false;
      int v5 = this.inputLocals.length;
      int v6 = this.inputStack.length;
      if (param2.inputLocals == null) {
         param2.inputLocals = new int[v5];
         v4 = true;
      }

      for (int v7 = 0; v7 < v5; v7++) {
         int v9;
         if (this.outputLocals != null && v7 < this.outputLocals.length) {
            int v8 = this.outputLocals[v7];
            if (v8 == 0) {
               v9 = this.inputLocals[v7];
            } else {
               v9 = this.resolveLocalOrStackEntry(v8, v6);
            }
         } else {
            v9 = this.inputLocals[v7];
         }

         if (this.initializations != null) {
            v9 = this.getInitializedType(param1, v9);
         }

         v4 |= mergeType(param1, v9, param2.inputLocals, v7);
      }

      if (param3 <= 0) {
         int var12 = this.inputStack.length + this.outputStackStart;
         if (param2.inputStack == null) {
            param2.inputStack = new int[var12 + this.outputStackTop];
            v4 = true;
         }

         for (int var15 = 0; var15 < var12; var15++) {
            int var13 = this.inputStack[var15];
            if (this.initializations != null) {
               var13 = this.getInitializedType(param1, var13);
            }

            v4 |= mergeType(param1, var13, param2.inputStack, var15);
         }

         for (int var16 = 0; var16 < this.outputStackTop; var16++) {
            int var14 = this.outputStack[var16];
            int v10 = this.resolveLocalOrStackEntry(var14, v6);
            if (this.initializations != null) {
               v10 = this.getInitializedType(param1, v10);
            }

            v4 |= mergeType(param1, v10, param2.inputStack, var12 + var16);
         }

         return v4;
      } else {
         for (int var11 = 0; var11 < v5; var11++) {
            v4 |= mergeType(param1, this.inputLocals[var11], param2.inputLocals, var11);
         }

         if (param2.inputStack == null) {
            param2.inputStack = new int[1];
            v4 = true;
         }

         return v4 | mergeType(param1, param3, param2.inputStack, 0);
      }
   }

   private static boolean mergeType(SymbolTable param0, int param1, int[] param2, int param3) {
      int v4 = param2[param3];
      if (v4 == param1) {
         return false;
      } else {
         int v5 = param1;
         if ((param1 & 67108863) == 4194309) {
            if (v4 == 4194309) {
               return false;
            }

            v5 = 4194309;
         }

         if (v4 == 0) {
            param2[param3] = v5;
            return true;
         } else {
            int v6;
            if ((v4 & -67108864) == 0 && (v4 & 62914560) != 8388608) {
               if (v4 == 4194309) {
                  v6 = (v5 & -67108864) == 0 && (v5 & 62914560) != 8388608 ? 4194304 : v5;
               } else {
                  v6 = 4194304;
               }
            } else {
               if (v5 == 4194309) {
                  return false;
               }

               if ((v5 & -4194304) == (v4 & -4194304)) {
                  if ((v4 & 62914560) == 8388608) {
                     v6 = v5 & -67108864 | 8388608 | param0.addMergedType(v5 & 1048575, v4 & 1048575);
                  } else {
                     int v7 = -67108864 + (v5 & -67108864);
                     v6 = v7 | 8388608 | param0.addTypeConstant("java/lang/Object");
                  }
               } else if ((v5 & -67108864) == 0 && (v5 & 62914560) != 8388608) {
                  v6 = 4194304;
               } else {
                  int var9 = v5 & -67108864;
                  if (var9 != 0 && (v5 & 62914560) != 8388608) {
                     var9 += -67108864;
                  }

                  int v8 = v4 & -67108864;
                  if (v8 != 0 && (v4 & 62914560) != 8388608) {
                     v8 += -67108864;
                  }

                  v6 = Math.min(var9, v8) | 8388608 | param0.addTypeConstant("java/lang/Object");
               }
            }

            if (v6 != v4) {
               param2[param3] = v6;
               return true;
            } else {
               return false;
            }
         }
      }
   }

   public final void accept(MethodWriter param1) {
      var v2 = this.inputLocals;
      int v3 = 0;
      int v4 = 0;
      int v5 = 0;

      while (v5 < v2.length) {
         var v6 = v2[v5];
         v5 += v6 != 4194308 && v6 != 4194307 ? 1 : 2;
         if (v6 == 4194304) {
            v4++;
         } else {
            v3 += v4 + 1;
            v4 = 0;
         }
      }

      var var13 = this.inputStack;
      int v7 = 0;

      for (int var10 = 0; var10 < var13.length; v7++) {
         int v8 = var13[var10];
         var10 += v8 != 4194308 && v8 != 4194307 ? 1 : 2;
      }

      int var14 = param1.startFrame(this.owner.bytecodeOffset, v3, v7);
      v5 = 0;

      while (true) {
         int var10000 = v3;
         v3 += -1;
         if (var10000 <= 0) {
            v5 = 0;

            while (true) {
               var10000 = v7;
               v7 += -1;
               if (var10000 <= 0) {
                  param1.endFrame();
                  return;
               }

               int var15 = var13[v5];
               v5 += var15 != 4194308 && var15 != 4194307 ? 1 : 2;
               param1.setFrameType(var14++, var15);
            }
         }

         int v9 = v2[v5];
         v5 += v9 != 4194308 && v9 != 4194307 ? 1 : 2;
         param1.setFrameType(var14++, v9);
      }
   }

   public static void putVerificationType(SymbolTable param0, int param1, ByteVector param2) {
      int v3 = (param1 & -67108864) >> 26;
      if (v3 == 0) {
         int v4 = param1 & 1048575;
         switch (param1 & 62914560) {
            case 4194304:
               param2.putByte(v4);
               break;
            case 8388608:
               param2.putByte(7).putShort(param0.addClassConstant(param0.getExtendedSymbol(v4).descriptor).index);
               break;
            case 12582912:
               param2.putByte(8).putShort((int)param0.getExtendedSymbol(v4).data);
               break;
            case 16777216:
               param2.putByte(8);
               param0.getLabelForSymbol(v4).put(param2);
               break;
            default:
               throw new AssertionError();
         }
      } else {
         StringBuilder var5 = new StringBuilder();

         while (true) {
            int var10000 = v3;
            v3 += -1;
            if (var10000 <= 0) {
               if ((param1 & 62914560) == 8388608) {
                  var5.append('L').append(param0.getExtendedSymbol(param1 & 1048575).descriptor).append(';');
               } else {
                  switch (param1 & 1048575) {
                     case 1:
                        var5.append('I');
                        break;
                     case 2:
                        var5.append('F');
                        break;
                     case 3:
                        var5.append('D');
                        break;
                     case 4:
                        var5.append('J');
                        break;
                     case 5:
                     case 6:
                     case 7:
                     case 8:
                     default:
                        throw new AssertionError();
                     case 9:
                        var5.append('Z');
                        break;
                     case 10:
                        var5.append('B');
                        break;
                     case 11:
                        var5.append('C');
                        break;
                     case 12:
                        var5.append('S');
                  }
               }

               param2.putByte(7).putShort(param0.addClassConstant(var5.toString()).index);
               break;
            }

            var5.append('[');
         }
      }
   }
}

