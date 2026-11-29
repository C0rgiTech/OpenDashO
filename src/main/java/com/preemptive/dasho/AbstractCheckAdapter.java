package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeEmitter;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.InsnRewriteState;
import com.preemptive.dasho.InstrumentationGeneratorAdapter;
import com.preemptive.dasho.LogSink;
import com.preemptive.dasho.MemberSignature;
import com.preemptive.dasho.StopwatchCheck;
import com.preemptive.dasho.StringEncryptionTransform;
import com.preemptive.dasho.TamperResponse;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.Method;

public abstract class AbstractCheckAdapter
extends InsnRewriteState {
    private static final Method PRINT_STACK_TRACE = new Method("printStackTrace", Type.VOID_TYPE, NO_ARG_TYPES);
    public static final ClassName EXCEPTION_TYPE = new ClassName("java.lang.Exception");
    public static final String SKIP_NO_ACTION_MESSAGE = "Skipping %s because it is has no action and is configured to not respond.";
    public static final String NO_ACTION_MESSAGE = "No valid/requested action or response for %s.";
    public StopwatchCheck checkTimer = new StopwatchCheck("CheckTimer", null);
    private final StopwatchCheck privateCheckTimer = new StopwatchCheck("PrivateCheckTimer", null);
    public static LogMode logMode = LogMode.OFF;

    public AbstractCheckAdapter(String param1, boolean param2) {
        super(param1, param2);
    }

    public boolean isInjectionEnabled() {
        return true;
    }

    public void instrumentTimer() {
        this.invokeSpecial(THROWABLE_TYPE, PRINT_STACK_TRACE);
    }

    public void visitProbeWithLabel(Label param1, MemberSignature param2, TamperResponse param3) {
        if (this.isConstructor(param2)) {
            this.setStaticFlag(true);
            this.visitFieldAccess(param2);
        }
        if (param3 != TamperResponse.NONE) {
            StringEncryptionTransform.transformClass(this, param3);
        }
        this.visitJump(param1);
    }

    public void visitProbe(MemberSignature param1) {
        if (this.isConstructor(param1)) {
            this.setStaticFlag(false);
            this.visitFieldAccess(param1);
        }
    }

    @Override
    public void applyRule(InstrumentationGeneratorAdapter param1) {
        super.applyRule(param1);
        this.privateCheckTimer.applyRule(param1);
        this.checkTimer.applyRule(param1);
    }

    private final String getActionKey() {
        return this.stringEncryptionClassName + ".action";
    }

    private final String getResponseKey() {
        return this.stringEncryptionClassName + ".response";
    }

    public abstract String getCheckName();

    public void buildProbe(ProbeAction param1) {
        boolean v2 = true;
        MemberSignature v3 = this.newMethodInsn(this.getActionKey(), MemberSignature.MemberKind.SETTER, Type.BOOLEAN_TYPE);
        String v4 = this.resolveString(this.getResponseKey());
        TamperResponse v5 = TamperResponse.fromOptionName(v4);
        if (v5 == null) {
            this.visitVarInsnName(String.format(DASHO_TAG, this.getResponseKey(), v4));
            v5 = TamperResponse.NONE;
        }
        if (!(v3 != null && v3.isStatic() || v5 != TamperResponse.NONE)) {
            this.visitLabelName(String.format("Skipping %s because it is has no action and is configured to not respond.", this.stringEncryptionClassName));
            return;
        }
        if (v3 != null && v3.isStatic() && !this.isConstructor(v3)) {
            v2 = false;
        } else if (this.isConstructor(v3) || v5 != TamperResponse.NONE) {
            this.privateCheckTimer.stop().startTiming(this.stringEncryptionClassName);
            param1.visitMember(v3, v5);
            this.privateCheckTimer.start();
        } else {
            this.visitVarInsnName(String.format("No valid/requested action or response for %s.", this.getCheckName()));
        }
        if (v2) return;
        this.reportSkippedAction();
    }

    public void reportSkippedAction() {
        this.visitVarInsnName(String.format(ANDROID_LIBRARY_NAME, this.stringEncryptionClassName));
    }

    public void instrumentEnvironmentCheck(int param1, int param2) {
        this.invokeWithArgs(-1, SYSTEM_TYPE, "getenv", new BytecodeEmitter.ArgumentEmitter[0]);
        int v3 = this.newLocalOfType(MAP_TYPE);
        this.invokeWithArgs(v3, MAP_TYPE, "get", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.ClassConstantArgument(new ClassName(OBJECT_TYPE)){

            public void run() {
                AbstractCheckAdapter.this.ldcString("PATH");
            }
        }});
        this.throwException(STRING_TYPE);
        this.ldcString(":");
        this.invokeSpecial(STRING_TYPE, SPLIT_METHOD);
        this.visitInsnRaw();
        this.returnVoid();
        this.setLocalType(param2, Type.INT_TYPE);
        this.setLocalType(param1, STRING_ARRAY_TYPE);
    }

    protected static interface ProbeAction {
        public void visitMember(MemberSignature var1, TamperResponse var2);
    }

    public static enum LogMode {
        OFF,
        PRINTLN,
        ANDROID_LOG;


        public boolean isEnabled() {
            if (this == OFF) return false;
            return true;
        }
    }

    protected class TimerCallback
    implements LogSink {
        @Override
        public void runTimer() {
            if (logMode.isEnabled()) {
                AbstractCheckAdapter.this.instrumentTimer();
                return;
            }
            AbstractCheckAdapter.this.logDashOMessage();
        }
    }

    public static enum Polarity {
        POSITIVE,
        NEGATIVE;

    }
}

