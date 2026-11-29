package com.preemptive.dasho.bytecode.asm;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.project.rules.FeatureSettings;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.text.HtmlTextUtils;
import com.preemptive.dasho.support.logging.LogDispatcher;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.concurrent.NameCallback;
import com.preemptive.dasho.project.rules.NamedCheckable;
import com.preemptive.dasho.bytecode.model.ParsedClass;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.project.rules.PropertyResolver;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.project.rules.SupertypeAware;
import com.preemptive.dasho.bytecode.model.TypeSignatureFormatter;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Stack;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.GeneratorAdapter;
import org.objectweb.asm.commons.Method;

public final class InstrumentationGeneratorAdapter
extends GeneratorAdapter
implements NamedCheckable,
NameCallback {
    private final HashMap<String, MemberSignature> localMap = new HashMap();
    private final LogPrintStream log;
    private final ClassVisitor classVisitor;
    private final FeatureSettings context;
    private final PropertyResolver protectionInfo;
    private final int access;
    private final boolean staticMethod;
    private final String methodName;
    private final String methodDescriptor;
    private final SupertypeAware classInfo;
    private final Type ownerType;
    public final Stack<OperandStackAnalyzer> stackFrames = new Stack();
    private int maxStack;
    private int maxLocals;
    public OperandStackAnalyzer stackFrame;
    private int localCount;
    private final ProjectConfig property;
    private Type fieldType;
    private final String fullMethodName;

    public InstrumentationGeneratorAdapter(LogPrintStream param1, ProjectConfig param2, SupertypeAware param3, ClassVisitor param4, MethodVisitor param5, int param6, String param7, String param8, FeatureSettings param9, PropertyResolver param10) {
        super(589824, param5, param6, param7, param8);
        this.log = param1;
        this.classVisitor = param4;
        this.property = param2;
        this.classInfo = param3;
        this.methodName = param7;
        this.methodDescriptor = TypeSignatureFormatter.getParameterTypes(param8);
        String v11 = new ClassName(param3.getName2()).getInternalName();
        this.fullMethodName = v11 + "." + param7 + param8;
        this.ownerType = Type.getType("L" + v11 + ";");
        this.access = param6;
        this.staticMethod = Modifier.isStatic(param6);
        this.context = new FeatureSettings(param9);
        this.protectionInfo = param10;
        this.stackFrame = new OperandStackAnalyzer();
        this.stackFrames.add(this.stackFrame);
    }

    @Override
    public void visitMaxs() {
        super.visitMaxs();
        int v1 = this.stackFrame.getMaxStackSize();
        if (this.log.isEnabled()) {
            this.log.println("** " + this.methodName + " : visitMaxs(" + this.maxStack + ", " + this.maxLocals + "); maxStackDepth=" + v1);
        }
        super.visitMaxs(Math.max(this.maxStack, v1), Math.max(this.maxLocals, this.localCount));
    }

    @Override
    public void visitLabel(Label param1) {
        super.visitLabel(param1);
    }

    @Override
    public void visitTryCatchBlock(Label param1, Label param2, Label param3, String param4) {
        super.visitTryCatchBlock(param1, param2, param3, param4);
    }

    @Override
    public void visitVarInsn(int param1) {
        DashOError dashOError;
        try {
            super.visitVarInsn(param1);
            return;
        }
        catch (ArrayIndexOutOfBoundsException v2) {
            dashOError = new DashOError("Error reading " + this.classInfo.getName2() + "." + this.methodName + "(" + this.methodDescriptor + "). This method may have been already protected by DashO.", v2);
        }
        throw dashOError;
    }

    public int getLocalIndex(int param1) {
        return this.stackFrame.analyzeOpcode(param1);
    }

    public void releaseLocalIndex(int param1) {
        this.stackFrame.setStackSize(param1);
    }

    public Type getFieldType() {
        return this.fieldType;
    }

    public void setFieldType(Type param1) {
        this.fieldType = param1;
    }

    public final void mark(Label param1) {
        super.visitLabel(param1);
    }

    public final void catchException(Label param1, Label param2, Label param3, String param4) {
        super.visitTryCatchBlock(param1, param2, param3, param4);
    }

    @Override
    public void visitMaxs(int param1, int param2) {
        this.maxStack = param1;
        this.maxLocals = param2;
    }

    public final Type getOwnerType() {
        return this.ownerType;
    }

    public final boolean isStaticMethod() {
        return this.staticMethod;
    }

    public void pushStackFrame(Type param1) {
        this.stackFrame = new OperandStackAnalyzer();
        this.stackFrames.push(this.stackFrame);
        if (param1 != null) {
            this.stackFrame.pushType(param1);
        }
    }

    public void popStackFrame() {
        OperandStackAnalyzer v1 = this.stackFrames.pop();
        if (v1.getStackSize() != 0) {
            this.visitVarInsnName("Internal error, stack depth inconsistency");
        }
        this.stackFrame = this.stackFrames.peek();
    }

    @Override
    public void visitJumpInsn(int param1, Label param2) {
        super.visitJumpInsn(param1, param2);
        this.stackFrame.popSingle();
    }

    @Override
    public final void visitSwitchInsn(int param1, Label param2) {
        super.visitSwitchInsn(param1, param2);
    }

    @Override
    public void visitMultiANewArrayInsn(Type param1, int param2, Label param3) {
        super.visitMultiANewArrayInsn(param1, param2, param3);
        this.stackFrame.popType(param1);
        this.stackFrame.popType(param1);
    }

    @Override
    public void ifNull(Label param1) {
        super.ifNull(param1);
        this.stackFrame.popSingle();
    }

    @Override
    public void ifNonNull(Label param1) {
        super.ifNonNull(param1);
        this.stackFrame.popSingle();
    }

    @Override
    public int newLocal(Type param1) {
        int v2 = super.newLocal(param1);
        this.localCount = Math.max(v2, this.localCount);
        return v2;
    }

    @Override
    public void loadArg(int param1, Type param2) {
        super.loadArg(param1, param2);
        this.stackFrame.pushType(param2);
    }

    @Override
    public void storeArg(int param1, Type param2) {
        super.storeArg(param1, param2);
        this.stackFrame.popType(param2);
    }

    @Override
    public void pop2() {
        super.pop2();
        this.stackFrame.popSingle();
        this.stackFrame.pushSingle();
    }

    @Override
    public void putField(Type param1) {
        super.putField(param1);
        this.stackFrame.popSingle();
        this.stackFrame.popSingle();
        this.stackFrame.pushType(param1);
    }

    @Override
    public void checkCast(Type param1) {
        super.checkCast(param1);
        this.stackFrame.popSingle();
        this.stackFrame.popSingle();
        this.stackFrame.popType(param1);
    }

    public void dup() {
        super.dup();
        this.stackFrame.popSingle();
    }

    public final void box(Type param1) {
        super.box(param1);
        this.stackFrame.popSingle();
        this.stackFrame.pushSingle();
    }

    @Override
    public void cast(Type param1, Type param2) {
        super.cast(param1, param2);
        this.stackFrame.popType(param1);
        this.stackFrame.pushType(param2);
    }

    @Override
    public final void swap() {
        this.loadLocal(112, Type.LONG_TYPE);
    }

    public final void pop() {
        this.loadLocal(126, Type.INT_TYPE);
    }

    @Override
    public void loadLocal(int param1, Type param2) {
        super.loadLocal(param1, param2);
        this.stackFrame.popType(param2);
        this.stackFrame.popType(param2);
        this.stackFrame.pushType(param2);
    }

    public void newInstance(Type param1) {
        int v2 = param1.BYTE_TYPE();
        if (v2 == 2) {
            this.returnValue();
        } else if (v2 == 1) {
            this.arrayLength();
        }
    }

    @Override
    public void arrayLength() {
        super.arrayLength();
        this.stackFrame.pushSingle();
    }

    @Override
    public void athrow() {
        super.athrow();
        this.stackFrame.pushSingle();
    }

    @Override
    public void returnValue() {
        super.returnValue();
        this.stackFrame.pushDouble();
    }

    @Override
    public void endMethod() {
        super.endMethod();
        this.stackFrame.pushSingle();
    }

    @Override
    public void goTo() {
        super.goTo();
        this.stackFrame.pushDouble();
    }

    public void nop() {
        super.nop();
        this.stackFrame.pushDouble();
    }

    public void instanceOf(Type param1) {
        int v2 = param1.BYTE_TYPE();
        if (v2 == 2) {
            this.monitorExit();
            return;
        }
        if (v2 != 1) return;
        this.monitorEnter();
    }

    @Override
    public void monitorEnter() {
        super.monitorEnter();
        this.stackFrame.popSingle();
    }

    @Override
    public void monitorExit() {
        super.monitorExit();
        this.stackFrame.reset();
    }

    @Override
    public void pushString(String param1) {
        super.pushString(param1);
        this.stackFrame.pushSingle();
    }

    @Override
    public final void pushBoolean(boolean param1) {
        super.pushBoolean(param1);
    }

    @Override
    public void pushInt(int param1) {
        super.pushInt(param1);
        this.stackFrame.pushSingle();
    }

    @Override
    public void pushLong(long param1) {
        super.pushLong(param1);
        this.stackFrame.pushDouble();
    }

    @Override
    public void pushDouble(double param1) {
        super.pushDouble(param1);
        this.stackFrame.pushDouble();
    }

    public final void pushType(Type param1) {
        super.push(param1);
        this.stackFrame.pushType(param1);
    }

    @Override
    public void ifCmp(Type param1, Type param2) {
        super.ifCmp(param1, param2);
        this.stackFrame.popType(param2);
        this.stackFrame.popType(param1);
        this.stackFrame.pushType(param2);
        this.stackFrame.pushType(param1);
    }

    @Override
    public void ifNonZero() {
        super.ifNonZero();
        this.stackFrame.pushSingle();
    }

    @Override
    public void pushConstant(Type param1) {
        super.pushConstant(param1);
        this.stackFrame.pushSingle();
    }

    @Override
    public void invokeStatic(Type param1, Method param2) {
        super.invokeStatic(param1, param2);
        this.stackFrame.popSingle();
        this.stackFrame.popTypes(param2.getArgumentTypes());
    }

    public void invokeVirtual(Type param1, Method param2) {
        super.invokeStatic(param1, param2);
        this.stackFrame.popSingle();
        this.stackFrame.popTypes(param2.getArgumentTypes());
        this.stackFrame.pushType(param2.getReturnType());
    }

    @Override
    public void invokeInterface(Type param1, Method param2) {
        super.invokeInterface(param1, param2);
        this.stackFrame.popSingle();
        this.stackFrame.popTypes(param2.getArgumentTypes());
        this.stackFrame.pushType(param2.getReturnType());
    }

    @Override
    public void invokeConstructor(Type param1, Method param2) {
        super.invokeConstructor(param1, param2);
        this.stackFrame.popTypes(param2.getArgumentTypes());
        this.stackFrame.pushType(param2.getReturnType());
    }

    @Override
    public void invokeSpecial(Type param1, Method param2) {
        super.invokeSpecial(param1, param2);
        this.stackFrame.popSingle();
        this.stackFrame.popTypes(param2.getArgumentTypes());
        this.stackFrame.pushType(param2.getReturnType());
    }

    @Override
    public void getFieldInsn(Type param1, String param2, Type param3) {
        super.getFieldInsn(param1, param2, param3);
        this.stackFrame.pushType(param3);
    }

    @Override
    public void putFieldInsn(Type param1, String param2, Type param3) {
        super.putFieldInsn(param1, param2, param3);
        this.stackFrame.popType(param3);
    }

    @Override
    public void getStatic(Type param1, String param2, Type param3) {
        super.getStatic(param1, param2, param3);
        this.stackFrame.popSingle();
        this.stackFrame.pushType(param3);
    }

    @Override
    public void putStatic(Type param1, String param2, Type param3) {
        super.putStatic(param1, param2, param3);
        this.stackFrame.popSingle();
        this.stackFrame.popType(param3);
    }

    @Override
    public void boxType(Type param1) {
        super.boxType(param1);
    }

    @Override
    public void unboxType(Type param1) {
        super.unboxType(param1);
    }

    public final boolean isProtectedMember(MemberSignature param1, boolean param2) {
        if (param1 == null) return false;
        if (!param1.isVarArgs()) {
            return false;
        }
        Type v3 = param1.getReturnType();
        if (param1.isSynthetic() && v3 == null && param1.getName().equals(this.methodName)) {
            if (!param2) return false;
            this.visitVarInsnName(param1 + " causes recursion");
            return false;
        }
        String v4 = this.classInfo.getName2().replace('.', '/');
        String v5 = v3 == null ? v4 : v3.getClassName().replace('.', '/');
        try {
            ParsedClass v6 = DashoCommandRuntime.lookupClassFile(v5);
            if (param1.matches(v6, param2)) return true;
            if (!param2) return false;
            this.visitVarInsnName("Not a valid source or action: " + param1);
            return false;
        }
        catch (DashOException dashOException) {
            if (!this.property.isClassAccessRewritten()) {
                if (!param2) return false;
                this.visitVarInsnName("Unable to find class: " + v5);
                return false;
            }
            if (!param2) return true;
            this.logInfo("Unable to find class: " + v5);
            return true;
        }
    }

    public final MemberSignature resolveMember(String param1, MemberSignature.MemberKind param2, Type param3) {
        String v6;
        MemberSignature v4 = null;
        String v5 = this.getPropertyName(param1);
        if (!StringUtils.isNumeric(v5) && (v4 = this.localMap.get(v6 = "[" + param1 + "]=[" + v5 + "]")) == null) {
            v4 = new MemberSignature(v5, param2, param3);
            this.localMap.put(v6, v4);
            if (!v4.isVarArgs()) {
                this.visitVarInsnName("\"" + v5 + "\" is not valid method or field reference");
            }
        }
        return v4;
    }

    public void logWarning(String param1) {
        if (this.log.isVerboseEnabled()) {
            this.log.println("Injecting " + param1 + " into " + this.classInfo.getName2() + "." + this.methodName + "(" + this.methodDescriptor + ")");
        }
    }

    public void logInfo(String param1) {
        UnsupportedFormatException v2 = new UnsupportedFormatException(this.classInfo.getName2() + "." + this.methodName + "(): " + param1);
        this.log.printMessage(v2);
    }

    @Override
    public void visitVarInsnName(String param1) {
        throw new DashOError(this.classInfo.getName2() + "." + this.methodName + "(): " + param1);
    }

    public final void logException(Exception param1) {
        this.log.printErrorException(param1);
    }

    public final FeatureSettings getContext() {
        return this.context;
    }

    public final ProjectConfig getProperty() {
        return this.property;
    }

    public final String getPropertyValue(String param1, String param2) {
        String v3 = this.resolveProperty(param1, param2);
        if (StringUtils.isNumeric(v3)) {
            return v3;
        }
        return FileUtils.getFileOrNull(this.property.getProjectFile(), v3).getPath();
    }

    public final String getPropertyName(String param1) {
        return this.formatProperty(this.context.getProperty(param1));
    }

    private final String getPropertyOrDefault(String param1, String param2) {
        if (param1 == null && param2 != null) {
            return HtmlTextUtils.emptyToNull(this.protectionInfo.resolve(param2));
        }
        param1 = this.formatProperty(param1);
        return param1;
    }

    public final String resolveProperty(String param1, String param2) {
        String v3 = this.context.getProperty(param1);
        return this.getPropertyOrDefault(v3, param2);
    }

    public final boolean hasProperty(String param1) {
        return this.context.isOverridden(param1);
    }

    public final String formatProperty(String param1) {
        if (param1 != null) {
            param1 = this.protectionInfo.getProperty(param1);
        }
        return param1 == null || param1.length() == 0 ? null : param1;
    }

    public final void flush() {
        if (this.property.isDirty()) {
            LogDispatcher.getInstance().addListener(new UnsupportedFormatException("Injecting Tamper Checks into libraries may generate false positives if the libraries are merged into applications.  See the \"Tamper Checks\" page of the User Guide for more information.\n"));
        }
    }

    @Override
    public SupertypeAware getClassDefinition() {
        return this.classInfo;
    }

    @Override
    public String getMethodDescriptor() {
        return this.methodDescriptor;
    }

    @Override
    public String getName2() {
        return this.methodName;
    }

    @Override
    public int getSize() {
        return this.access;
    }

    public void setAccess(int param1) {
        this.nextLocal = param1;
    }

    public String getDescriptor() {
        return this.fullMethodName;
    }
}
