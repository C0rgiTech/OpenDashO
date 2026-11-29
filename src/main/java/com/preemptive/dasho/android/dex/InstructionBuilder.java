package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.bytecode.asm.InvokeDynamicEntry;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;

public class InstructionBuilder
extends MethodVisitor {
    public static final Type OBJECT_TYPE = Type.getType("Ljava/lang/Object;");

    public InstructionBuilder() {
        super(0);
    }

    public void visitVarInsn(int param1) {
        switch (param1) {
            case 89: {
                this.dup();
                return;
            }
            case 86: {
                this.astore(Type.SHORT_TYPE);
                return;
            }
            case 140: {
                this.cast(Type.FLOAT_TYPE, Type.LONG_TYPE);
                return;
            }
            case 116: {
                this.neg(Type.INT_TYPE);
                return;
            }
            case 11:
            case 12:
            case 13: {
                this.fconst(param1 - 11);
                return;
            }
            case 152: {
                this.cmpg(Type.DOUBLE_TYPE);
                return;
            }
            case 172: {
                this.areturn(Type.INT_TYPE);
                return;
            }
            case 98: {
                this.add(Type.FLOAT_TYPE);
                return;
            }
            case 176: {
                this.areturn(OBJECT_TYPE);
                return;
            }
            case 88: {
                this.pop2();
                return;
            }
            case 49: {
                this.aload(Type.DOUBLE_TYPE);
                return;
            }
            case 131: {
                this.xor(Type.LONG_TYPE);
                return;
            }
            case 139: {
                this.cast(Type.FLOAT_TYPE, Type.INT_TYPE);
                return;
            }
            case 92: {
                this.dup2();
                return;
            }
            case 80: {
                this.astore(Type.LONG_TYPE);
                return;
            }
            case 130: {
                this.xor(Type.INT_TYPE);
                return;
            }
            case 79: {
                this.astore(Type.INT_TYPE);
                return;
            }
            case 194: {
                this.monitorenter();
                return;
            }
            case 48: {
                this.aload(Type.FLOAT_TYPE);
                return;
            }
            case 95: {
                this.swap();
                return;
            }
            case 191: {
                this.athrow();
                return;
            }
            case 109: {
                this.div(Type.LONG_TYPE);
                return;
            }
            case 177: {
                this.areturn(Type.VOID_TYPE);
                return;
            }
            case 129: {
                this.applyVoid(Type.LONG_TYPE);
                return;
            }
            case 94: {
                this.dup2X2();
                return;
            }
            case 173: {
                this.areturn(Type.LONG_TYPE);
                return;
            }
            case 52: {
                this.aload(Type.CHAR_TYPE);
                return;
            }
            case 147: {
                this.cast(Type.INT_TYPE, Type.SHORT_TYPE);
                return;
            }
            case 143: {
                this.cast(Type.DOUBLE_TYPE, Type.LONG_TYPE);
                return;
            }
            case 195: {
                this.monitorexit();
                return;
            }
            case 113: {
                this.rem(Type.LONG_TYPE);
                return;
            }
            case 1: {
                this.push(null);
                return;
            }
            case 91: {
                this.dupX2();
                return;
            }
            case 107: {
                this.mul(Type.DOUBLE_TYPE);
                return;
            }
            case 134: {
                this.cast(Type.INT_TYPE, Type.FLOAT_TYPE);
                return;
            }
            case 105: {
                this.mul(Type.LONG_TYPE);
                return;
            }
            case 97: {
                this.add(Type.LONG_TYPE);
                return;
            }
            case 112: {
                this.rem(Type.INT_TYPE);
                return;
            }
            case 117: {
                this.neg(Type.LONG_TYPE);
                return;
            }
            case 53: {
                this.aload(Type.SHORT_TYPE);
                return;
            }
            case 146: {
                this.cast(Type.INT_TYPE, Type.CHAR_TYPE);
                return;
            }
            case 82: {
                this.astore(Type.DOUBLE_TYPE);
                return;
            }
            case 122: {
                this.shr(Type.INT_TYPE);
                return;
            }
            case 128: {
                this.applyVoid(Type.INT_TYPE);
                return;
            }
            case 120: {
                this.shl(Type.INT_TYPE);
                return;
            }
            case 111: {
                this.div(Type.DOUBLE_TYPE);
                return;
            }
            case 133: {
                this.cast(Type.INT_TYPE, Type.LONG_TYPE);
                return;
            }
            case 9:
            case 10: {
                this.lconst(param1 - 9);
                return;
            }
            case 148: {
                this.lcmp();
                return;
            }
            case 125: {
                this.ushr(Type.LONG_TYPE);
                return;
            }
            case 119: {
                this.neg(Type.DOUBLE_TYPE);
                return;
            }
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8: {
                this.iconst(param1 - 3);
                return;
            }
            case 14:
            case 15: {
                this.dconst(param1 - 14);
                return;
            }
            case 141: {
                this.cast(Type.FLOAT_TYPE, Type.DOUBLE_TYPE);
                return;
            }
            case 114: {
                this.rem(Type.FLOAT_TYPE);
                return;
            }
            case 47: {
                this.aload(Type.LONG_TYPE);
                return;
            }
            case 118: {
                this.neg(Type.FLOAT_TYPE);
                return;
            }
            case 81: {
                this.astore(Type.FLOAT_TYPE);
                return;
            }
            case 87: {
                this.pop();
                return;
            }
            case 174: {
                this.areturn(Type.FLOAT_TYPE);
                return;
            }
            case 145: {
                this.cast(Type.INT_TYPE, Type.BYTE_TYPE);
                return;
            }
            case 106: {
                this.mul(Type.FLOAT_TYPE);
                return;
            }
            case 84: {
                this.astore(Type.BYTE_TYPE);
                return;
            }
            case 102: {
                this.sub(Type.FLOAT_TYPE);
                return;
            }
            case 175: {
                this.areturn(Type.DOUBLE_TYPE);
                return;
            }
            case 100: {
                this.sub(Type.INT_TYPE);
                return;
            }
            case 149: {
                this.cmpl(Type.FLOAT_TYPE);
                return;
            }
            case 101: {
                this.sub(Type.LONG_TYPE);
                return;
            }
            case 144: {
                this.cast(Type.DOUBLE_TYPE, Type.FLOAT_TYPE);
                return;
            }
            case 190: {
                this.arraylength();
                return;
            }
            case 123: {
                this.shr(Type.LONG_TYPE);
                return;
            }
            case 151: {
                this.cmpl(Type.DOUBLE_TYPE);
                return;
            }
            case 51: {
                this.aload(Type.BYTE_TYPE);
                return;
            }
            case 0: {
                this.nop();
                return;
            }
            case 135: {
                this.cast(Type.INT_TYPE, Type.DOUBLE_TYPE);
                return;
            }
            case 99: {
                this.add(Type.DOUBLE_TYPE);
                return;
            }
            case 96: {
                this.add(Type.INT_TYPE);
                return;
            }
            default: {
                throw new IllegalArgumentException();
            }
            case 50: {
                this.aload(OBJECT_TYPE);
                return;
            }
            case 103: {
                this.sub(Type.DOUBLE_TYPE);
                return;
            }
            case 115: {
                this.rem(Type.DOUBLE_TYPE);
                return;
            }
            case 126: {
                this.and(Type.INT_TYPE);
                return;
            }
            case 46: {
                this.aload(Type.INT_TYPE);
                return;
            }
            case 136: {
                this.cast(Type.LONG_TYPE, Type.INT_TYPE);
                return;
            }
            case 121: {
                this.shl(Type.LONG_TYPE);
                return;
            }
            case 93: {
                this.dup2X1();
                return;
            }
            case 85: {
                this.astore(Type.CHAR_TYPE);
                return;
            }
            case 150: {
                this.cmpg(Type.FLOAT_TYPE);
                return;
            }
            case 104: {
                this.mul(Type.INT_TYPE);
                return;
            }
            case 137: {
                this.cast(Type.LONG_TYPE, Type.FLOAT_TYPE);
                return;
            }
            case 127: {
                this.and(Type.LONG_TYPE);
                return;
            }
            case 90: {
                this.dupX1();
                return;
            }
            case 108: {
                this.div(Type.INT_TYPE);
                return;
            }
            case 138: {
                this.cast(Type.LONG_TYPE, Type.DOUBLE_TYPE);
                return;
            }
            case 124: {
                this.ushr(Type.INT_TYPE);
                return;
            }
            case 110: {
                this.div(Type.FLOAT_TYPE);
                return;
            }
            case 142: {
                this.cast(Type.DOUBLE_TYPE, Type.INT_TYPE);
                return;
            }
            case 83:
        }
        this.astore(OBJECT_TYPE);
    }

    /*
     * Exception decompiling
     */
    public void visitVariable(int param1, int param2) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         *
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [2[CASE]], but top level block is 5[SWITCH]
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.processEndingBlocks(Op04StructuredStatement.java:435)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:484)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        switch (param1) {
            case 16: {
                this.iconst(param2);
                return;
            }
            case 188: {
                switch (param2) {
                    case 4: {
                        this.newarray(Type.BOOLEAN_TYPE);
                        return;
                    }
                    case 5: {
                        this.newarray(Type.CHAR_TYPE);
                        return;
                    }
                    case 6: {
                        this.newarray(Type.FLOAT_TYPE);
                        return;
                    }
                    case 7: {
                        this.newarray(Type.DOUBLE_TYPE);
                        return;
                    }
                    case 8: {
                        this.newarray(Type.BYTE_TYPE);
                        return;
                    }
                    case 9: {
                        this.newarray(Type.SHORT_TYPE);
                        return;
                    }
                    case 10: {
                        this.newarray(Type.INT_TYPE);
                        return;
                    }
                    case 11: {
                        this.newarray(Type.LONG_TYPE);
                        return;
                    }
                    default: {
                        throw new IllegalArgumentException();
                    }
                }
            }
            case 17: {
                this.iconst(param2);
                return;
            }
        }
        throw new IllegalArgumentException();
    }

    public void visitVarInsn(int param1, int param2) {
        switch (param1) {
            case 25: {
                this.load(param2, OBJECT_TYPE);
                return;
            }
            case 23: {
                this.load(param2, Type.FLOAT_TYPE);
                return;
            }
            case 56: {
                this.store(param2, Type.FLOAT_TYPE);
                return;
            }
            case 57: {
                this.store(param2, Type.DOUBLE_TYPE);
                return;
            }
            case 58: {
                this.store(param2, OBJECT_TYPE);
                return;
            }
            case 24: {
                this.load(param2, Type.DOUBLE_TYPE);
                return;
            }
            case 21: {
                this.load(param2, Type.INT_TYPE);
                return;
            }
            case 54: {
                this.store(param2, Type.INT_TYPE);
                return;
            }
            case 55: {
                this.store(param2, Type.LONG_TYPE);
                return;
            }
            default: {
                throw new IllegalArgumentException();
            }
            case 22: {
                this.load(param2, Type.LONG_TYPE);
                return;
            }
            case 169:
        }
        this.ret(param2);
    }

    public void visitTypeInsn(int param1, String param2) {
        Type v3 = Type.getObjectType(param2);
        switch (param1) {
            case 193: {
                this.instanceOf(v3);
                return;
            }
            case 189: {
                this.newarray(v3);
                return;
            }
            default: {
                throw new IllegalArgumentException();
            }
            case 187: {
                this.newObject(v3);
                return;
            }
            case 192:
        }
        this.checkcast(v3);
    }

    public void invokeInterface(int param1, String param2, String param3, String param4) {
        switch (param1) {
            case 181: {
                this.putfield(param2, param3, param4);
                return;
            }
            case 179: {
                this.putstatic(param2, param3, param4);
                return;
            }
            default: {
                throw new IllegalArgumentException();
            }
            case 178: {
                this.getstatic(param2, param3, param4);
                return;
            }
            case 180:
        }
        this.getfield(param2, param3, param4);
    }

    public void visitMethodInsn(int param1, String param2, String param3, String param4, boolean param5) {
        if (this.api < 327680 && (param1 & 0x100) == 0) {
            super.visitMethodInsn(param1, param2, param3, param4, param5);
            return;
        }
        int v6 = param1 & 0xFFFFFEFF;
        switch (v6) {
            default: {
                throw new IllegalArgumentException();
            }
            case 184: {
                this.invokestaticInterface(param2, param3, param4, param5);
                return;
            }
            case 183: {
                this.invokespecialInterface(param2, param3, param4, param5);
                return;
            }
            case 185: {
                this.invokeinterface(param2, param3, param4);
                return;
            }
            case 182:
        }
        this.invokevirtualInterface(param2, param3, param4, param5);
    }

    public void visitInvokeDynamicInsn(String param1, String param2, Handle param3, Object ... param4) {
        if (this.api < 327680) {
            throw new UnsupportedOperationException("This feature requires ASM5");
        }
        this.invokedynamic(param1, param2, param3, param4);
    }

    public void visitJumpInsn(int param1, Label param2) {
        switch (param1) {
            case 161: {
                this.ificmplt(param2);
                return;
            }
            case 160: {
                this.ificmpne(param2);
                return;
            }
            case 162: {
                this.ificmpge(param2);
                return;
            }
            case 167: {
                this.goTo(param2);
                return;
            }
            case 158: {
                this.ifle(param2);
                return;
            }
            default: {
                throw new IllegalArgumentException();
            }
            case 155: {
                this.iflt(param2);
                return;
            }
            case 165: {
                this.ifacmpeq(param2);
                return;
            }
            case 164: {
                this.ificmple(param2);
                return;
            }
            case 154: {
                this.ifne(param2);
                return;
            }
            case 153: {
                this.ifeq(param2);
                return;
            }
            case 157: {
                this.ifgt(param2);
                return;
            }
            case 166: {
                this.ifacmpne(param2);
                return;
            }
            case 168: {
                this.jsr(param2);
                return;
            }
            case 198: {
                this.ifnull(param2);
                return;
            }
            case 163: {
                this.ificmpgt(param2);
                return;
            }
            case 159: {
                this.ificmpeq(param2);
                return;
            }
            case 199: {
                this.ifnonnull(param2);
                return;
            }
            case 156:
        }
        this.ifge(param2);
    }

    public void visitLabel(Label param1) {
        this.mark(param1);
    }

    public void visitLdcInsn(Object param1) {
        if (this.api < 327680) {
            if (param1 instanceof Handle) throw new UnsupportedOperationException("This feature requires ASM5");
            if (param1 instanceof Type && ((Type)param1).getEffectiveSort() == 11) {
                throw new UnsupportedOperationException("This feature requires ASM5");
            }
        }
        if (this.api < 458752 && param1 instanceof InvokeDynamicEntry) {
            throw new UnsupportedOperationException("This feature requires ASM7");
        }
        if (param1 instanceof Integer) {
            this.iconst((Integer)param1);
            return;
        }
        if (param1 instanceof Byte) {
            this.iconst(((Byte)param1).intValue());
            return;
        }
        if (param1 instanceof Character) {
            this.iconst(((Character)param1).charValue());
            return;
        }
        if (param1 instanceof Short) {
            this.iconst(((Short)param1).intValue());
            return;
        }
        if (param1 instanceof Boolean) {
        } else {
            if (param1 instanceof Float) {
                this.fconst(((Float)param1).floatValue());
                return;
            }
            if (param1 instanceof Long) {
                this.lconst((Long)param1);
                return;
            }
            if (param1 instanceof Double) {
                this.dconst((Double)param1);
                return;
            }
            if (param1 instanceof String) {
                this.push(param1);
                return;
            }
            if (param1 instanceof Type) {
                this.ldc((Type)param1);
                return;
            }
            if (!(param1 instanceof Handle)) {
                if (!(param1 instanceof InvokeDynamicEntry)) throw new IllegalArgumentException();
                this.ldcConstantDynamic((InvokeDynamicEntry)param1);
                return;
            }
            this.ldcHandle((Handle)param1);
            return;
        }
        this.iconst(((Boolean)param1).booleanValue() ? 1 : 0);
    }

    public void visitIincInsn(int param1, int param2) {
        this.iinc(param1, param2);
    }

    public void visitTableSwitchInsn(int param1, int param2, Label param3, Label ... param4) {
        this.tableswitch(param1, param2, param3, param4);
    }

    public void visitLookupSwitchInsn(Label param1, int[] param2, Label[] param3) {
        this.lookupswitch(param1, param2, param3);
    }

    public void visitMultiANewArrayInsn(String param1, int param2) {
        this.multianewarray(param1, param2);
    }

    public void nop() {
        this.delegate.visitVarInsn(0);
    }

    public void push(Object param1) {
        block1: {
            if (param1 != null) break block1;
            this.delegate.visitVarInsn(1);
            return;
        }
        this.delegate.visitLdcInsn(param1);
    }

    public void iconst(int param1) {
        if (param1 >= -1 && param1 <= 5) {
            this.delegate.visitVarInsn(3 + param1);
            return;
        }
        if (param1 >= -128 && param1 <= 127) {
            this.delegate.visitVariable(16, param1);
            return;
        }
        if (param1 < Short.MIN_VALUE || param1 > Short.MAX_VALUE) {
            this.delegate.visitLdcInsn(param1);
            return;
        }
        this.delegate.visitVariable(17, param1);
    }

    public void lconst(long param1) {
        if (param1 != 0L && param1 != 1L) {
            this.delegate.visitLdcInsn(param1);
        } else {
            this.delegate.visitVarInsn(9 + (int)param1);
        }
    }

    public void fconst(float param1) {
        block1: {
            int v2 = Float.floatToIntBits(param1);
            if ((long)v2 != 0L && v2 != 1065353216 && v2 != 0x40000000) break block1;
            this.delegate.visitVarInsn(11 + (int)param1);
            return;
        }
        this.delegate.visitLdcInsn(Float.valueOf(param1));
    }

    public void dconst(double param1) {
        long v3 = Double.doubleToLongBits(param1);
        if (v3 == 0L || v3 == 0x3FF0000000000000L) {
            this.delegate.visitVarInsn(14 + (int)param1);
        } else {
            this.delegate.visitLdcInsn(param1);
        }
    }

    public void ldc(Type param1) {
        this.delegate.visitLdcInsn(param1);
    }

    public void ldcHandle(Handle param1) {
        this.delegate.visitLdcInsn(param1);
    }

    public void ldcConstantDynamic(InvokeDynamicEntry param1) {
        this.delegate.visitLdcInsn(param1);
    }

    public void load(int param1, Type param2) {
        this.delegate.visitVarInsn(param2.getOpcode(21), param1);
    }

    public void aload(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(46));
    }

    public void store(int param1, Type param2) {
        this.delegate.visitVarInsn(param2.getOpcode(54), param1);
    }

    public void astore(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(79));
    }

    public void pop() {
        this.delegate.visitVarInsn(87);
    }

    public void pop2() {
        this.delegate.visitVarInsn(88);
    }

    public void dup() {
        this.delegate.visitVarInsn(89);
    }

    public void dup2() {
        this.delegate.visitVarInsn(92);
    }

    public void dupX1() {
        this.delegate.visitVarInsn(90);
    }

    public void dupX2() {
        this.delegate.visitVarInsn(91);
    }

    public void dup2X1() {
        this.delegate.visitVarInsn(93);
    }

    public void dup2X2() {
        this.delegate.visitVarInsn(94);
    }

    public void swap() {
        this.delegate.visitVarInsn(95);
    }

    public void add(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(96));
    }

    public void sub(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(100));
    }

    public void mul(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(104));
    }

    public void div(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(108));
    }

    public void rem(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(112));
    }

    public void neg(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(116));
    }

    public void shl(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(120));
    }

    public void shr(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(122));
    }

    public void ushr(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(124));
    }

    public void and(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(126));
    }

    public void applyVoid(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(128));
    }

    public void xor(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(130));
    }

    public void iinc(int param1, int param2) {
        this.delegate.visitIincInsn(param1, param2);
    }

    public void cast(Type param1, Type param2) {
        InstructionBuilder.emitCast(this.delegate, param1, param2);
    }

    public static void emitCast(MethodVisitor param0, Type param1, Type param2) {
        block16: {
            if (param1 == param2) return;
            if (param1 == Type.DOUBLE_TYPE) {
                if (param2 == Type.FLOAT_TYPE) {
                    param0.visitVarInsn(144);
                    return;
                }
                if (param2 != Type.LONG_TYPE) {
                    param0.visitVarInsn(142);
                    InstructionBuilder.emitCast(param0, Type.INT_TYPE, param2);
                    return;
                }
                param0.visitVarInsn(143);
                return;
            }
            if (param1 == Type.FLOAT_TYPE) {
                if (param2 == Type.DOUBLE_TYPE) {
                    param0.visitVarInsn(141);
                    return;
                }
                if (param2 == Type.LONG_TYPE) {
                    param0.visitVarInsn(140);
                    return;
                }
            } else if (param1 == Type.LONG_TYPE) {
                if (param2 == Type.DOUBLE_TYPE) {
                    param0.visitVarInsn(138);
                    return;
                }
                break block16;
            } else {
                if (param2 == Type.BYTE_TYPE) {
                    param0.visitVarInsn(145);
                    return;
                }
                if (param2 == Type.CHAR_TYPE) {
                    param0.visitVarInsn(146);
                    return;
                }
                if (param2 == Type.DOUBLE_TYPE) {
                    param0.visitVarInsn(135);
                    return;
                }
                if (param2 == Type.FLOAT_TYPE) {
                    param0.visitVarInsn(134);
                    return;
                }
                if (param2 == Type.LONG_TYPE) {
                    param0.visitVarInsn(133);
                    return;
                }
                if (param2 != Type.SHORT_TYPE) return;
                param0.visitVarInsn(147);
                return;
            }
            param0.visitVarInsn(139);
            InstructionBuilder.emitCast(param0, Type.INT_TYPE, param2);
            return;
        }
        if (param2 != Type.FLOAT_TYPE) {
            param0.visitVarInsn(136);
            InstructionBuilder.emitCast(param0, Type.INT_TYPE, param2);
            return;
        }
        param0.visitVarInsn(137);
    }

    public void lcmp() {
        this.delegate.visitVarInsn(148);
    }

    public void cmpl(Type param1) {
        this.delegate.visitVarInsn(param1 == Type.FLOAT_TYPE ? 149 : 151);
    }

    public void cmpg(Type param1) {
        this.delegate.visitVarInsn(param1 == Type.FLOAT_TYPE ? 150 : 152);
    }

    public void ifeq(Label param1) {
        this.delegate.visitJumpInsn(153, param1);
    }

    public void ifne(Label param1) {
        this.delegate.visitJumpInsn(154, param1);
    }

    public void iflt(Label param1) {
        this.delegate.visitJumpInsn(155, param1);
    }

    public void ifge(Label param1) {
        this.delegate.visitJumpInsn(156, param1);
    }

    public void ifgt(Label param1) {
        this.delegate.visitJumpInsn(157, param1);
    }

    public void ifle(Label param1) {
        this.delegate.visitJumpInsn(158, param1);
    }

    public void ificmpeq(Label param1) {
        this.delegate.visitJumpInsn(159, param1);
    }

    public void ificmpne(Label param1) {
        this.delegate.visitJumpInsn(160, param1);
    }

    public void ificmplt(Label param1) {
        this.delegate.visitJumpInsn(161, param1);
    }

    public void ificmpge(Label param1) {
        this.delegate.visitJumpInsn(162, param1);
    }

    public void ificmpgt(Label param1) {
        this.delegate.visitJumpInsn(163, param1);
    }

    public void ificmple(Label param1) {
        this.delegate.visitJumpInsn(164, param1);
    }

    public void ifacmpeq(Label param1) {
        this.delegate.visitJumpInsn(165, param1);
    }

    public void ifacmpne(Label param1) {
        this.delegate.visitJumpInsn(166, param1);
    }

    public void goTo(Label param1) {
        this.delegate.visitJumpInsn(167, param1);
    }

    public void jsr(Label param1) {
        this.delegate.visitJumpInsn(168, param1);
    }

    public void ret(int param1) {
        this.delegate.visitVarInsn(169, param1);
    }

    public void tableswitch(int param1, int param2, Label param3, Label ... param4) {
        this.delegate.visitTableSwitchInsn(param1, param2, param3, param4);
    }

    public void lookupswitch(Label param1, int[] param2, Label[] param3) {
        this.delegate.visitLookupSwitchInsn(param1, param2, param3);
    }

    public void areturn(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(172));
    }

    public void getstatic(String param1, String param2, String param3) {
        this.delegate.invokeInterface(178, param1, param2, param3);
    }

    public void putstatic(String param1, String param2, String param3) {
        this.delegate.invokeInterface(179, param1, param2, param3);
    }

    public void getfield(String param1, String param2, String param3) {
        this.delegate.invokeInterface(180, param1, param2, param3);
    }

    public void putfield(String param1, String param2, String param3) {
        this.delegate.invokeInterface(181, param1, param2, param3);
    }

    @Deprecated
    public void invokevirtual(String param1, String param2, String param3) {
        if (this.api >= 327680) {
            this.invokevirtualInterface(param1, param2, param3, false);
            return;
        }
        this.delegate.visitMethodInsn(182, param1, param2, param3);
    }

    public void invokevirtualInterface(String param1, String param2, String param3, boolean param4) {
        if (this.api < 327680) {
            if (param4) {
                throw new UnsupportedOperationException("INVOKEVIRTUAL on interfaces require ASM 5");
            }
            this.invokevirtual(param1, param2, param3);
            return;
        }
        this.delegate.visitMethodInsn(182, param1, param2, param3, param4);
    }

    @Deprecated
    public void invokespecial(String param1, String param2, String param3) {
        if (this.api >= 327680) {
            this.invokespecialInterface(param1, param2, param3, false);
            return;
        }
        this.delegate.visitMethodInsn(183, param1, param2, param3, false);
    }

    public void invokespecialInterface(String param1, String param2, String param3, boolean param4) {
        if (this.api < 327680) {
            if (param4) {
                throw new UnsupportedOperationException("INVOKESPECIAL on interfaces require ASM 5");
            }
            this.invokespecial(param1, param2, param3);
            return;
        }
        this.delegate.visitMethodInsn(183, param1, param2, param3, param4);
    }

    @Deprecated
    public void invokestatic(String param1, String param2, String param3) {
        if (this.api >= 327680) {
            this.invokestaticInterface(param1, param2, param3, false);
            return;
        }
        this.delegate.visitMethodInsn(184, param1, param2, param3, false);
    }

    public void invokestaticInterface(String param1, String param2, String param3, boolean param4) {
        if (this.api < 327680) {
            if (param4) {
                throw new UnsupportedOperationException("INVOKESTATIC on interfaces require ASM 5");
            }
        } else {
            this.delegate.visitMethodInsn(184, param1, param2, param3, param4);
            return;
        }
        this.invokestatic(param1, param2, param3);
    }

    public void invokeinterface(String param1, String param2, String param3) {
        this.delegate.visitMethodInsn(185, param1, param2, param3, true);
    }

    public void invokedynamic(String param1, String param2, Handle param3, Object[] param4) {
        this.delegate.visitInvokeDynamicInsn(param1, param2, param3, param4);
    }

    public void newObject(Type param1) {
        this.delegate.visitTypeInsn(187, param1.getInternalName());
    }

    public void newarray(Type param1) {
        InstructionBuilder.emitNewArray(this.delegate, param1);
    }

    public static void emitNewArray(MethodVisitor param0, Type param1) {
        int v2;
        switch (param1.getEffectiveSort()) {
            default: {
                param0.visitTypeInsn(189, param1.getInternalName());
                return;
            }
            case 3: {
                v2 = 8;
                break;
            }
            case 6: {
                v2 = 6;
                break;
            }
            case 7: {
                v2 = 11;
                break;
            }
            case 5: {
                v2 = 10;
                break;
            }
            case 1: {
                v2 = 4;
                break;
            }
            case 4: {
                v2 = 9;
                break;
            }
            case 8: {
                v2 = 7;
                break;
            }
            case 2: {
                v2 = 5;
            }
        }
        param0.visitVariable(188, v2);
    }

    public void arraylength() {
        this.delegate.visitVarInsn(190);
    }

    public void athrow() {
        this.delegate.visitVarInsn(191);
    }

    public void checkcast(Type param1) {
        this.delegate.visitTypeInsn(192, param1.getInternalName());
    }

    public void instanceOf(Type param1) {
        this.delegate.visitTypeInsn(193, param1.getInternalName());
    }

    public void monitorenter() {
        this.delegate.visitVarInsn(194);
    }

    public void monitorexit() {
        this.delegate.visitVarInsn(195);
    }

    public void multianewarray(String param1, int param2) {
        this.delegate.visitMultiANewArrayInsn(param1, param2);
    }

    public void ifnull(Label param1) {
        this.delegate.visitJumpInsn(198, param1);
    }

    public void ifnonnull(Label param1) {
        this.delegate.visitJumpInsn(199, param1);
    }

    public void mark(Label param1) {
        this.delegate.visitLabel(param1);
    }
}
