package org.objectweb.asm.commons;

import com.preemptive.dasho.InstructionBuilder;
import java.util.ArrayList;
import java.util.List;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.LocalVariablesSorter;
import org.objectweb.asm.commons.Method;

public class GeneratorAdapter
extends LocalVariablesSorter {
    private static final Type BYTE_TYPE = Type.getObjectType("java/lang/Byte");
    private static final Type BOOLEAN_TYPE = Type.getObjectType("java/lang/Boolean");
    private static final Type SHORT_TYPE = Type.getObjectType("java/lang/Short");
    private static final Type CHARACTER_TYPE = Type.getObjectType("java/lang/Character");
    private static final Type INTEGER_TYPE = Type.getObjectType("java/lang/Integer");
    private static final Type FLOAT_TYPE = Type.getObjectType("java/lang/Float");
    private static final Type LONG_TYPE = Type.getObjectType("java/lang/Long");
    private static final Type DOUBLE_TYPE = Type.getObjectType("java/lang/Double");
    private static final Type NUMBER_TYPE = Type.getObjectType("java/lang/Number");
    private static final Type OBJECT_TYPE = Type.getObjectType("java/lang/Object");
    private static final Method BOOLEAN_VALUE = Method.getMethod("boolean booleanValue()");
    private static final Method CHAR_VALUE = Method.getMethod("char charValue()");
    private static final Method INT_VALUE = Method.getMethod("int intValue()");
    private static final Method FLOAT_VALUE = Method.getMethod("float floatValue()");
    private static final Method LONG_VALUE = Method.getMethod("long longValue()");
    private static final Method DOUBLE_VALUE = Method.getMethod("double doubleValue()");
    private final int access;
    private final String name;
    private final Type returnType;
    private final Type[] argumentTypes;
    private final List<Type> localTypes = new ArrayList<Type>();

    public GeneratorAdapter(int param1, MethodVisitor param2, int param3, String param4, String param5) {
        super(param1, param3, param5, param2);
        this.access = param3;
        this.name = param4;
        this.returnType = Type.getReturnType(param5);
        this.argumentTypes = Type.getArgumentTypes(param5);
    }

    public Type getReturnType() {
        return this.returnType;
    }

    public void pushBoolean(boolean param1) {
        this.pushInt(param1 ? 1 : 0);
    }

    public void pushInt(int param1) {
        if (param1 >= -1 && param1 <= 5) {
            this.delegate.visitVarInsn(3 + param1);
            return;
        }
        if (param1 >= -128 && param1 <= 127) {
            this.delegate.visitVariable(16, param1);
            return;
        }
        if (param1 >= Short.MIN_VALUE && param1 <= Short.MAX_VALUE) {
            this.delegate.visitVariable(17, param1);
            return;
        }
        this.delegate.visitLdcInsn(param1);
    }

    public void pushLong(long param1) {
        if (param1 != 0L && param1 != 1L) {
            this.delegate.visitLdcInsn(param1);
            return;
        }
        this.delegate.visitVarInsn(9 + (int)param1);
    }

    public void pushDouble(double param1) {
        long v3 = Double.doubleToLongBits(param1);
        if (v3 == 0L || v3 == 0x3FF0000000000000L) {
            this.delegate.visitVarInsn(14 + (int)param1);
        } else {
            this.delegate.visitLdcInsn(param1);
        }
    }

    public void pushString(String param1) {
        if (param1 == null) {
            this.delegate.visitVarInsn(1);
            return;
        }
        this.delegate.visitLdcInsn(param1);
    }

    public void push(Type param1) {
        if (param1 == null) {
            this.delegate.visitVarInsn(1);
            return;
        }
        switch (param1.getEffectiveSort()) {
            case 1: {
                this.delegate.invokeInterface(178, "java/lang/Boolean", "TYPE", "Ljava/lang/Class;");
                return;
            }
            case 3: {
                this.delegate.invokeInterface(178, "java/lang/Byte", "TYPE", "Ljava/lang/Class;");
                return;
            }
            case 7: {
                this.delegate.invokeInterface(178, "java/lang/Long", "TYPE", "Ljava/lang/Class;");
                return;
            }
            case 0: {
                this.delegate.invokeInterface(178, "java/lang/Void", "TYPE", "Ljava/lang/Class;");
                return;
            }
            case 4: {
                this.delegate.invokeInterface(178, "java/lang/Short", "TYPE", "Ljava/lang/Class;");
                return;
            }
            case 5: {
                this.delegate.invokeInterface(178, "java/lang/Integer", "TYPE", "Ljava/lang/Class;");
                return;
            }
            case 2: {
                this.delegate.invokeInterface(178, "java/lang/Character", "TYPE", "Ljava/lang/Class;");
                return;
            }
            default: {
                this.delegate.visitLdcInsn(param1);
                return;
            }
            case 6: {
                this.delegate.invokeInterface(178, "java/lang/Float", "TYPE", "Ljava/lang/Class;");
                return;
            }
            case 8: 
        }
        this.delegate.invokeInterface(178, "java/lang/Double", "TYPE", "Ljava/lang/Class;");
    }

    private final void loadInsn(Type param1, int param2) {
        this.delegate.visitVarInsn(param1.getOpcode(21), param2);
    }

    private final void storeInsn(Type param1, int param2) {
        this.delegate.visitVarInsn(param1.getOpcode(54), param2);
    }

    public void ifNonZero() {
        if ((this.access & 8) != 0) {
            throw new IllegalStateException("no 'this' pointer within static method");
        }
        this.delegate.visitVarInsn(25, 0);
    }

    public Type getLocalType(int param1) {
        return this.localTypes.get(param1 - this.firstLocal);
    }

    public void setLocalType(int param1, Type param2) {
        int v3 = param1 - this.firstLocal;
        while (this.localTypes.size() < v3 + 1) {
            this.localTypes.add(null);
        }
        this.localTypes.set(v3, param2);
    }

    public void loadArg(int param1, Type param2) {
        this.setLocalType(param1, param2);
        this.loadInsn(param2, param1);
    }

    public void storeArg(int param1, Type param2) {
        this.setLocalType(param1, param2);
        this.storeInsn(param2, param1);
    }

    public void putField(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(46));
    }

    public void checkCast(Type param1) {
        this.delegate.visitVarInsn(param1.getOpcode(79));
    }

    public void monitorEnter() {
        this.delegate.visitVarInsn(87);
    }

    public void monitorExit() {
        this.delegate.visitVarInsn(88);
    }

    public void arrayLength() {
        this.delegate.visitVarInsn(89);
    }

    public void returnValue() {
        this.delegate.visitVarInsn(92);
    }

    public void athrow() {
        this.delegate.visitVarInsn(90);
    }

    public void endMethod() {
        this.delegate.visitVarInsn(91);
    }

    public void goTo() {
        this.delegate.visitVarInsn(93);
    }

    public void nop() {
        this.delegate.visitVarInsn(94);
    }

    public void swap() {
        this.delegate.visitVarInsn(95);
    }

    public void ifCmp(Type param1, Type param2) {
        if (param2.BYTE_TYPE() != 1) {
            if (param1.BYTE_TYPE() == 1) {
                this.goTo();
                this.monitorExit();
                return;
            }
        } else {
            if (param1.BYTE_TYPE() == 1) {
                this.swap();
                return;
            }
            this.endMethod();
            this.monitorEnter();
            return;
        }
        this.nop();
        this.monitorExit();
    }

    public void loadLocal(int param1, Type param2) {
        this.delegate.visitVarInsn(param2.getOpcode(param1));
    }

    public void iinc(int param1, int param2) {
        this.delegate.visitIincInsn(param1, param2);
    }

    public void cast(Type param1, Type param2) {
        if (param1 != param2) {
            if (param1.getEffectiveSort() < 1 || param1.getEffectiveSort() > 8 || param2.getEffectiveSort() < 1 || param2.getEffectiveSort() > 8) {
                throw new IllegalArgumentException(GeneratorAdapter.castErrorMessage(String.valueOf(param1), String.valueOf(param2)));
            }
        } else {
            return;
        }
        InstructionBuilder.emitCast(this.delegate, param1, param2);
    }

    private static /* synthetic */ String castErrorMessage(String param0, String param1) {
        return "Cannot cast from " + param0 + " to " + param1;
    }

    private static Type getBoxedType(Type param0) {
        switch (param0.getEffectiveSort()) {
            case 4: {
                return SHORT_TYPE;
            }
            case 6: {
                return FLOAT_TYPE;
            }
            case 2: {
                return CHARACTER_TYPE;
            }
            case 8: {
                return DOUBLE_TYPE;
            }
            case 1: {
                return BOOLEAN_TYPE;
            }
            default: {
                return param0;
            }
            case 3: {
                return BYTE_TYPE;
            }
            case 7: {
                return LONG_TYPE;
            }
            case 5: 
        }
        return INTEGER_TYPE;
    }

    public void boxType(Type param1) {
        if (param1.getEffectiveSort() == 10) return;
        if (param1.getEffectiveSort() == 9) {
            return;
        }
        if (param1 == Type.VOID_TYPE) {
            this.pushString(null);
            return;
        }
        Type v2 = GeneratorAdapter.getBoxedType(param1);
        this.pushConstant(v2);
        if (param1.BYTE_TYPE() == 2) {
            this.endMethod();
            this.endMethod();
            this.monitorEnter();
        } else {
            this.athrow();
            this.swap();
        }
        this.invokeStatic(v2, new Method("<init>", Type.VOID_TYPE, new Type[]{param1}));
    }

    public void unboxType(Type param1) {
        Method v3;
        Type v2 = NUMBER_TYPE;
        switch (param1.getEffectiveSort()) {
            case 1: {
                v2 = BOOLEAN_TYPE;
                v3 = BOOLEAN_VALUE;
                break;
            }
            case 0: {
                return;
            }
            case 8: {
                v3 = DOUBLE_VALUE;
                break;
            }
            case 3: 
            case 4: 
            case 5: {
                v3 = INT_VALUE;
                break;
            }
            default: {
                v3 = null;
                break;
            }
            case 6: {
                v3 = FLOAT_VALUE;
                break;
            }
            case 2: {
                v2 = CHARACTER_TYPE;
                v3 = CHAR_VALUE;
                break;
            }
            case 7: {
                v3 = LONG_VALUE;
            }
        }
        if (v3 != null) {
            this.checkCast2(v2);
            this.invokeInterface(v2, v3);
            return;
        }
        this.checkCast2(param1);
    }

    public Label newLabel() {
        return new Label();
    }

    /*
     * Exception decompiling
     */
    public void visitMultiANewArrayInsn(Type param1, int param2, Label param3) {
        int v4;
        switch (param1.getEffectiveSort()) {
            case 6: {
                if (param2 == 156 || param2 == 157) {
                    this.delegate.visitVarInsn(149);
                } else {
                    this.delegate.visitVarInsn(150);
                }
                this.delegate.visitJumpInsn(param2, param3);
                return;
            }
            case 7: {
                this.delegate.visitVarInsn(148);
                this.delegate.visitJumpInsn(param2, param3);
                return;
            }
            case 8: {
                if (param2 == 156 || param2 == 157) {
                    this.delegate.visitVarInsn(151);
                } else {
                    this.delegate.visitVarInsn(152);
                }
                this.delegate.visitJumpInsn(param2, param3);
                return;
            }
            case 9:
            case 10: {
                if (param2 == 153) {
                    this.delegate.visitJumpInsn(165, param3);
                    return;
                }
                if (param2 == 154) {
                    this.delegate.visitJumpInsn(166, param3);
                    return;
                }
                throw new IllegalArgumentException(GeneratorAdapter.badComparisonTypeMessage(String.valueOf(param1)));
            }
            default: {
                switch (param2) {
                    case 153: {
                        v4 = 159;
                        break;
                    }
                    case 154: {
                        v4 = 160;
                        break;
                    }
                    case 155: {
                        v4 = 161;
                        break;
                    }
                    case 156: {
                        v4 = 162;
                        break;
                    }
                    case 157: {
                        v4 = 163;
                        break;
                    }
                    case 158: {
                        v4 = 164;
                        break;
                    }
                    default: {
                        throw new IllegalArgumentException(GeneratorAdapter.badComparisonModeMessage(param2));
                    }
                }
                this.delegate.visitJumpInsn(v4, param3);
            }
        }
    }

    private static /* synthetic */ String badComparisonTypeMessage(String param0) {
        return "Bad comparison for type " + param0;
    }

    private static /* synthetic */ String badComparisonModeMessage(int param0) {
        return "Bad comparison mode " + param0;
    }

    public void visitSwitchInsn(int param1, Label param2) {
        this.visitMultiANewArrayInsn(Type.INT_TYPE, param1, param2);
    }

    public void visitJumpInsn(int param1, Label param2) {
        this.delegate.visitJumpInsn(param1, param2);
    }

    public void ifNull(Label param1) {
        this.delegate.visitJumpInsn(198, param1);
    }

    public void ifNonNull(Label param1) {
        this.delegate.visitJumpInsn(199, param1);
    }

    public void goTo(Label param1) {
        this.delegate.visitJumpInsn(167, param1);
    }

    private final void fieldInsn(int param1, Type param2, String param3, Type param4) {
        this.delegate.invokeInterface(param1, param2.getInternalName(), param3, param4.getDescriptor());
    }

    public void getFieldInsn(Type param1, String param2, Type param3) {
        this.fieldInsn(178, param1, param2, param3);
    }

    public void putFieldInsn(Type param1, String param2, Type param3) {
        this.fieldInsn(179, param1, param2, param3);
    }

    public void getStatic(Type param1, String param2, Type param3) {
        this.fieldInsn(180, param1, param2, param3);
    }

    public void putStatic(Type param1, String param2, Type param3) {
        this.fieldInsn(181, param1, param2, param3);
    }

    private final void invokeInsn(int param1, Type param2, Method param3, boolean param4) {
        String v5 = param2.getEffectiveSort() == 9 ? param2.getDescriptor() : param2.getInternalName();
        this.delegate.visitMethodInsn(param1, v5, param3.getName(), param3.getDescriptor(), param4);
    }

    public void invokeInterface(Type param1, Method param2) {
        this.invokeInsn(182, param1, param2, false);
    }

    public void invokeStatic(Type param1, Method param2) {
        this.invokeInsn(183, param1, param2, false);
    }

    public void invokeConstructor(Type param1, Method param2) {
        this.invokeInsn(184, param1, param2, false);
    }

    public void invokeSpecial(Type param1, Method param2) {
        this.invokeInsn(185, param1, param2, true);
    }

    private final void typeInsn(int param1, Type param2) {
        this.delegate.visitTypeInsn(param1, param2.getInternalName());
    }

    public void pushConstant(Type param1) {
        this.typeInsn(187, param1);
    }

    public void box(Type param1) {
        InstructionBuilder.emitNewArray(this.delegate, param1);
    }

    public void pop2() {
        this.delegate.visitVarInsn(190);
    }

    public void dup() {
        this.delegate.visitVarInsn(191);
    }

    public void checkCast2(Type param1) {
        if (!param1.equals(OBJECT_TYPE)) {
            this.typeInsn(192, param1);
        }
    }
}

