package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeEmitter;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.OperandStackAnalyzer;
import org.objectweb.asm.Type;

public class ReflectiveCallInstruction
extends BytecodeEmitter {
    private String className;
    private String methodName;
    private String methodDescriptor;
    private boolean staticCall;

    public ReflectiveCallInstruction() {
        super("reflective call", true);
    }

    public void initializeCallTarget(String param1, String param2, String param3, boolean param4) {
        this.className = param1;
        this.methodName = param2;
        this.methodDescriptor = param3;
        this.staticCall = param4;
    }

    @Override
    public void generateInjection() {
        int v62;
        int v5;
        Type[] v1 = Type.getArgumentTypes(this.methodDescriptor);
        OperandStackAnalyzer v2 = this.getMethodVisitor().stackFrame;
        if (this.staticCall) {
            v2.pushType(OBJECT_TYPE);
        }
        int v4 = v1.length;
        for (v5 = 0; v5 < v4; ++v5) {
            Type v6 = v1[v5];
            v2.pushType(v6);
        }
        int v3 = v1.length;
        this.visitIntInsn(OBJECT_TYPE, v3);
        v4 = this.newLocalOfType(ANDROID_ACTIVITY_TYPE);
        v5 = this.getLocalIndex(OBJECT_TYPE);
        for (v62 = v3 - 1; v62 >= 0; v62 += -1) {
            Type v7 = v1[v62];
            this.getStatic(v7);
            this.setLocalType(v5, OBJECT_TYPE);
            this.getLocalType(v4, ANDROID_ACTIVITY_TYPE);
            this.pushInt(v62);
            this.getLocalType(v5, OBJECT_TYPE);
            this.logDebug(OBJECT_TYPE);
        }
        v62 = -1;
        if (this.staticCall) {
            v62 = this.newLocalOfType(OBJECT_TYPE);
        }
        this.setClassName(new ClassName(this.className).getDottedName());
        this.invokeDynamic(CLASS_TYPE, GET_SIGNATURES_METHOD);
        this.emitConstructor(this.methodName);
        this.visitIntInsn(CLASS_TYPE, v3);
        for (int v8 = 0; v8 < v3; ++v8) {
            this.visitInsnRaw();
            this.pushInt(v8);
            this.pushType(v1[v8]);
            this.logDebug(CLASS_TYPE);
        }
        this.invokeSpecial(CLASS_TYPE, GET_PACKAGE_NAME_METHOD);
        if (this.staticCall) {
            this.getLocalType(v62, OBJECT_TYPE);
        }
        this.getLocalType(v4, ANDROID_ACTIVITY_TYPE);
        this.invokeSpecial(ANDROID_PACKAGE_INFO_TYPE, ANDROID_LOG_D_METHOD);
        Type v7 = Type.getReturnType(this.methodDescriptor);
        if (v7 != Type.VOID_TYPE) {
            this.putStatic(v7);
            return;
        }
        this.logDashOMessage();
    }
}

