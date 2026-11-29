package com.preemptive.dasho;

import com.preemptive.dasho.ClassTransformer2;
import com.preemptive.dasho.InjectionMethodGenerator;
import com.preemptive.dasho.JvmNameConstants;
import java.lang.reflect.Modifier;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.Method;

public final class TimingInstrumenter
extends ClassTransformer2 {
    private static final Type[] EMPTY_TYPES = new Type[0];
    private static final Type[] MAIN_ARGUMENT_TYPES = new Type[]{Type.getType(JvmNameConstants.JAVA_LANG_STRING_DESCRIPTOR)};
    private final long timerMethodHandle;
    private final String instrumentedClassName;

    public TimingInstrumenter(long param1, String param3) {
        this.timerMethodHandle = param1;
        this.instrumentedClassName = param3;
    }

    @Override
    public boolean requiresResolution() {
        return false;
    }

    @Override
    public ClassVisitor wrapClassVisitor(ClassVisitor param1) {
        return new TimedClassVisitor(param1, this.timerMethodHandle, this.instrumentedClassName);
    }

    private static class TimedMethodVisitor
    extends InjectionMethodGenerator {
        private final long timerMethodHandle;
        private final String timerFieldName;
        private final Label timerStartLabel = this.newLabel();

        public TimedMethodVisitor(MethodVisitor param1, int param2, String param3, String param4, long param5, String param7) {
            super(589824, param1, param2, param3, param4);
            this.timerMethodHandle = param5;
            this.timerFieldName = param7;
        }

        @Override
        public void visitMaxs(int param1, int param2) {
            super.visitMaxs(Math.max(param1, 4), param2);
        }

        @Override
        public void onMethodEnter() {
            this.invokeStatic(Type.getType("Ljava/lang/System;"), new Method("currentTimeMillis", Type.LONG_TYPE, EMPTY_TYPES));
            this.pushLong(this.timerMethodHandle);
            this.delegate.visitVarInsn(148);
            this.delegate.visitJumpInsn(155, this.timerStartLabel);
            this.pushConstant(Type.getType("Ljava/lang/RuntimeException;"));
            this.dup();
            this.delegate.visitLdcInsn(this.timerFieldName);
            this.invokeConstructor(Type.getType("Ljava/lang/RuntimeException;"), new Method("<init>", Type.VOID_TYPE, MAIN_ARGUMENT_TYPES));
            this.delegate.visitVarInsn(191);
            TimedMethodVisitor timedMethodVisitor = this;
            timedMethodVisitor.visitLabel(timedMethodVisitor.timerStartLabel);
        }

        @Override
        public void storeTimerStart(int param1) {
        }
    }

    private static class TimedClassVisitor
    extends ClassVisitor {
        private final long timerMethodHandle;
        private final String instrumentedClassName;
        private boolean hasTimerField;
        private boolean isMainClass;

        @Override
        public void visit(int param1, int param2, String param3, String param4, String param5, String[] param6) {
            super.visit(param1, param2, param3, param4, param5, param6);
            this.isMainClass = Modifier.isInterface(param2);
        }

        @Override
        public void visitEnd() {
            if (!this.isMainClass && !this.hasTimerField) {
                this.visitClinit();
            }
            super.visitEnd();
        }

        public TimedClassVisitor(ClassVisitor param1, long param2, String param4) {
            super(589824, param1);
            this.timerMethodHandle = param2;
            this.instrumentedClassName = param4;
        }

        @Override
        public MethodVisitor visitMethod(int param1, String param2, String param3, String param4, String[] param5) {
            MethodVisitor v6 = this.delegate.visitMethod(param1, param2, param3, param4, param5);
            if (v6 != null && !this.isMainClass && !this.hasTimerField) {
                if (param2.equals("<clinit>")) {
                    this.hasTimerField = true;
                    v6 = new TimedMethodVisitor(v6, param1, param2, param3, this.timerMethodHandle, this.instrumentedClassName);
                } else if (param2.equals("main") && param3.equals("([Ljava/lang/String;)V") && Modifier.isPublic(param1) && Modifier.isStatic(param1)) {
                    this.hasTimerField = true;
                    v6 = new TimedMethodVisitor(v6, param1, param2, param3, this.timerMethodHandle, this.instrumentedClassName);
                }
            }
            return v6;
        }

        private final void visitClinit() {
            MethodVisitor v1 = this.visitMethod(8, "<clinit>", "()V", null, new String[0]);
            v1.visitVarInsn(177);
            v1.visitMaxs(0, 0);
            v1.visitMaxs();
            v1.endMethod();
        }
    }
}

