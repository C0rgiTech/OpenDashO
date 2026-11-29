package com.preemptive.dasho;

import com.preemptive.dasho.InvokeDynamicEntry;
import com.preemptive.dasho.VersionConstants;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.GeneratorAdapter;

public abstract class InjectionMethodGenerator
extends GeneratorAdapter
implements VersionConstants {
    private static final Object declaringClass = new Object();
    private static final Object returnValue = new Object();
    public int firstLocal;
    public String methodName;
    private final boolean staticMethod;
    private boolean hasReturnValue;
    private List<Object> localTypes;
    private Map<Label, List<Object>> labelMap;

    public InjectionMethodGenerator(int param1, MethodVisitor param2, int param3, String param4, String param5) {
        super(param1, param2, param3, param4, param5);
        this.firstLocal = param3;
        this.methodName = param5;
        this.staticMethod = "<init>".equals(param4);
    }

    public void endMethod() {
        super.endMethod();
        if (this.staticMethod) {
            this.localTypes = new ArrayList<Object>();
            this.labelMap = new HashMap<Label, List<Object>>();
        } else {
            this.onMethodEnter();
        }
    }

    public void visitLabel(Label param1) {
        List<Object> v2;
        super.visitLabel(param1);
        if (this.staticMethod && this.labelMap != null && (v2 = this.labelMap.get(param1)) != null) {
            this.localTypes = v2;
            this.hasReturnValue = false;
            this.labelMap.remove(param1);
        }
    }

   public void visitVarInsn(int param1) {
      if (this.staticMethod && !this.hasReturnValue) {
         switch (param1) {
            case 0:
            case 47:
            case 49:
            case 116:
            case 117:
            case 118:
            case 119:
            case 134:
            case 138:
            case 139:
            case 143:
            case 145:
            case 146:
            case 147:
            case 190:
               break;
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 11:
            case 12:
            case 13:
            case 133:
            case 135:
            case 140:
            case 141:
               this.setReturnValue(returnValue);
               break;
            case 9:
            case 10:
            case 14:
            case 15:
               this.setReturnValue(returnValue);
               this.setReturnValue(returnValue);
               break;
            case 16:
            case 17:
            case 18:
            case 19:
            case 20:
            case 21:
            case 22:
            case 23:
            case 24:
            case 25:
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
            case 54:
            case 55:
            case 56:
            case 57:
            case 58:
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
            case 132:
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
            case 169:
            case 170:
            case 171:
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
            case 192:
            case 193:
            default:
               throw new IllegalArgumentException(getTypeName(param1));
            case 46:
            case 48:
            case 50:
            case 51:
            case 52:
            case 53:
            case 87:
            case 96:
            case 98:
            case 100:
            case 102:
            case 104:
            case 106:
            case 108:
            case 110:
            case 112:
            case 114:
            case 120:
            case 121:
            case 122:
            case 123:
            case 124:
            case 125:
            case 126:
            case 128:
            case 130:
            case 136:
            case 137:
            case 142:
            case 144:
            case 149:
            case 150:
            case 194:
            case 195:
               this.getLastValue();
               break;
            case 79:
            case 81:
            case 83:
            case 84:
            case 85:
            case 86:
            case 148:
            case 151:
            case 152:
               this.getLastValue();
               this.getLastValue();
               this.getLastValue();
               break;
            case 80:
            case 82:
               this.getLastValue();
               this.getLastValue();
               this.getLastValue();
               this.getLastValue();
               break;
            case 88:
            case 97:
            case 99:
            case 101:
            case 103:
            case 105:
            case 107:
            case 109:
            case 111:
            case 113:
            case 115:
            case 127:
            case 129:
            case 131:
               this.getLastValue();
               this.getLastValue();
               break;
            case 89:
               this.setReturnValue(this.getReturnValue());
               break;
            case 90:
               int var7 = this.localTypes.size();
               this.localTypes.add(var7 - 2, this.localTypes.get(var7 - 1));
               break;
            case 91:
               int var6 = this.localTypes.size();
               this.localTypes.add(var6 - 3, this.localTypes.get(var6 - 1));
               break;
            case 92:
               int var5 = this.localTypes.size();
               this.localTypes.add(var5 - 2, this.localTypes.get(var5 - 1));
               this.localTypes.add(var5 - 2, this.localTypes.get(var5 - 1));
               break;
            case 93:
               int var4 = this.localTypes.size();
               this.localTypes.add(var4 - 3, this.localTypes.get(var4 - 1));
               this.localTypes.add(var4 - 3, this.localTypes.get(var4 - 1));
               break;
            case 94:
               int var3 = this.localTypes.size();
               this.localTypes.add(var3 - 4, this.localTypes.get(var3 - 1));
               this.localTypes.add(var3 - 4, this.localTypes.get(var3 - 1));
               break;
            case 95:
               int v2 = this.localTypes.size();
               this.localTypes.add(v2 - 2, this.localTypes.get(v2 - 1));
               this.localTypes.remove(v2);
               break;
            case 172:
            case 173:
            case 174:
            case 175:
            case 176:
               throw new IllegalArgumentException("Invalid return in constructor");
            case 177:
               this.storeTimerStart(param1);
               this.reset();
               break;
            case 191:
               this.getLastValue();
               this.storeTimerStart(param1);
               this.reset();
         }
      } else {
         switch (param1) {
            case 172:
            case 173:
            case 174:
            case 175:
            case 176:
            case 177:
            case 191:
               this.storeTimerStart(param1);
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
         }
      }

      super.visitVarInsn(param1);
   }

    private static /* synthetic */ String getTypeName(int param0) {
        return "Invalid opcode " + param0;
    }

    public void visitVarInsn(int param1, int param2) {
        super.visitVarInsn(param1, param2);
        if (!this.staticMethod) return;
        if (this.hasReturnValue) return;
        switch (param1) {
            case 21: 
            case 23: {
                this.setReturnValue(returnValue);
                return;
            }
            case 55: 
            case 57: {
                this.getLastValue();
                this.getLastValue();
                return;
            }
            case 54: 
            case 56: 
            case 58: {
                this.getLastValue();
                return;
            }
            case 22: 
            case 24: {
                this.setReturnValue(returnValue);
                this.setReturnValue(returnValue);
                return;
            }
            case 25: {
                this.setReturnValue(param2 == 0 ? declaringClass : returnValue);
                return;
            }
            case 169: {
                this.reset();
                return;
            }
        }
        throw new IllegalArgumentException(InjectionMethodGenerator.getInternalName(param1));
    }

    private static /* synthetic */ String getInternalName(int param0) {
        return "Invalid opcode " + param0;
    }

    public void invokeInterface(int param1, String param2, String param3, String param4) {
        super.invokeInterface(param1, param2, param3, param4);
        if (!this.staticMethod) return;
        if (this.hasReturnValue) return;
        char v5 = param4.charAt(0);
        boolean v6 = v5 == 'J' || v5 == 'D';
        switch (param1) {
            default: {
                throw new IllegalArgumentException(InjectionMethodGenerator.getDescriptor(param1));
            }
            case 181: {
                this.getLastValue();
                this.getLastValue();
                if (!v6) return;
                this.getLastValue();
                return;
            }
            case 178: {
                this.setReturnValue(returnValue);
                if (!v6) return;
                this.setReturnValue(returnValue);
                return;
            }
            case 179: {
                this.getLastValue();
                if (!v6) return;
                this.getLastValue();
                return;
            }
            case 180: 
        }
        if (!v6) return;
        this.setReturnValue(returnValue);
    }

    private static /* synthetic */ String getDescriptor(int param0) {
        return "Invalid opcode " + param0;
    }

    public void visitVariable(int param1, int param2) {
        super.visitVariable(param1, param2);
        if (this.staticMethod && !this.hasReturnValue && param1 != 188) {
            this.setReturnValue(returnValue);
        }
    }

    public void visitLdcInsn(Object param1) {
        super.visitLdcInsn(param1);
        if (this.staticMethod && !this.hasReturnValue) {
            this.setReturnValue(returnValue);
            if (param1 instanceof Double || param1 instanceof Long || param1 instanceof InvokeDynamicEntry && ((InvokeDynamicEntry)param1).getArity() == 2) {
                this.setReturnValue(returnValue);
            }
        }
    }

    public void visitMultiANewArrayInsn(String param1, int param2) {
        super.visitMultiANewArrayInsn(param1, param2);
        if (!this.staticMethod || this.hasReturnValue) return;
        int v3 = 0;
        while (true) {
            if (v3 >= param2) {
                this.setReturnValue(returnValue);
                return;
            }
            this.getLastValue();
            ++v3;
        }
    }

    public void visitTypeInsn(int param1, String param2) {
        super.visitTypeInsn(param1, param2);
        if (this.staticMethod && !this.hasReturnValue && param1 == 187) {
            this.setReturnValue(returnValue);
        }
    }

    public void visitMethodInsn(int param1, String param2, String param3, String param4, boolean param5) {
        if (this.api < 327680 && (param1 & 0x100) == 0) {
            super.visitMethodInsn(param1, param2, param3, param4, param5);
            return;
        }
        super.visitMethodInsn(param1, param2, param3, param4, param5);
        int v6 = param1 & 0xFFFFFEFF;
        this.setLocalName(v6, param3, param4);
    }

    private final void setLocalName(int param1, String param2, String param3) {
        if (!this.staticMethod) return;
        if (this.hasReturnValue) return;
        Type[] v4 = Type.getArgumentTypes(param3);
        int v5 = v4.length;
        int v6 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v6;
            }
            if (v6 >= v5) break;
            Type v7 = v4[v6];
            this.getLastValue();
            if (v7.BYTE_TYPE() != 2) continue;
            this.getLastValue();
        }
        switch (param1) {
            case 183: {
                Object v8 = this.getLastValue();
                if (v8 != declaringClass || this.hasReturnValue || !param2.equals("<init>")) break;
                this.hasReturnValue = true;
                this.onMethodEnter();
                break;
            }
            case 182: 
            case 185: {
                this.getLastValue();
                break;
            }
        }
        Type v9 = Type.getReturnType(param3);
        if (v9 == Type.VOID_TYPE) return;
        this.setReturnValue(returnValue);
        if (v9.BYTE_TYPE() != 2) return;
        this.setReturnValue(returnValue);
    }

    public void visitInvokeDynamicInsn(String param1, String param2, Handle param3, Object ... param4) {
        super.visitInvokeDynamicInsn(param1, param2, param3, param4);
        this.setLocalName(186, param1, param2);
    }

    public void visitJumpInsn(int param1, Label param2) {
        super.visitJumpInsn(param1, param2);
        if (!this.staticMethod) return;
        if (this.hasReturnValue) return;
        switch (param1) {
            case 168: {
                this.setReturnValue(returnValue);
                break;
            }
            case 153: 
            case 154: 
            case 155: 
            case 156: 
            case 157: 
            case 158: 
            case 198: 
            case 199: {
                this.getLastValue();
                break;
            }
            case 167: {
                this.reset();
                break;
            }
            case 159: 
            case 160: 
            case 161: 
            case 162: 
            case 163: 
            case 164: 
            case 165: 
            case 166: {
                this.getLastValue();
                this.getLastValue();
                break;
            }
        }
        this.visitLabel2(param2);
    }

    public void visitLookupSwitchInsn(Label param1, int[] param2, Label[] param3) {
        super.visitLookupSwitchInsn(param1, param2, param3);
        if (this.staticMethod && !this.hasReturnValue) {
            this.getLastValue();
            this.tryCatchBlock(param1, param3);
            this.reset();
        }
    }

    public void visitTableSwitchInsn(int param1, int param2, Label param3, Label ... param4) {
        super.visitTableSwitchInsn(param1, param2, param3, param4);
        if (this.staticMethod && !this.hasReturnValue) {
            this.getLastValue();
            this.tryCatchBlock(param3, param4);
            this.reset();
        }
    }

    public void visitTryCatchBlock(Label param1, Label param2, Label param3, String param4) {
        super.visitTryCatchBlock(param1, param2, param3, param4);
        if (this.staticMethod && !this.labelMap.containsKey(param3)) {
            ArrayList<Object> v5 = new ArrayList<Object>();
            v5.add(returnValue);
            this.labelMap.put(param3, v5);
        }
    }

    private final void tryCatchBlock(Label param1, Label[] param2) {
        this.visitLabel2(param1);
        for (Label v5 : param2) {
            this.visitLabel2(v5);
        }
    }

    private final void visitLabel2(Label param1) {
        if (this.labelMap.containsKey(param1)) {
            return;
        }
        this.labelMap.put(param1, new ArrayList<Object>(this.localTypes));
    }

    private final void reset() {
        this.hasReturnValue = true;
    }

    private final Object getLastValue() {
        List<Object> list = this.localTypes;
        return list.remove(list.size() - 1);
    }

    private final Object getReturnValue() {
        List<Object> list = this.localTypes;
        return list.get(list.size() - 1);
    }

    private final void setReturnValue(Object param1) {
        this.localTypes.add(param1);
    }

    public void onMethodEnter() {
    }

    public void storeTimerStart(int param1) {
    }
}

