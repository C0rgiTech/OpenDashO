package com.preemptive.dasho;

import com.preemptive.dasho.AndroidPackageManagerInjector;
import com.preemptive.dasho.AndroidSdkConfig;
import com.preemptive.dasho.BytecodeEmitter;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.DebugEnabledCheck;
import com.preemptive.dasho.InstrumentationGeneratorAdapter;
import com.preemptive.dasho.Messages;
import com.preemptive.dasho.TaskProgressReporter;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;

public final class AdbDebuggingCheckInjector
extends DebugEnabledCheck {
    private static final Type applicationInfoType = Type.getType("Landroid/content/pm/ApplicationInfo;");
    private static final Type settingsSecureType = Type.getType("Landroid/provider/Settings$Secure;");
    private static final Type contentResolverType = Type.getType("Landroid/provider/Settings$Global;");
    private static final Type settingsGlobalType = Type.getType("Landroid/content/ContentResolver;");
    private final AndroidPackageManagerInjector classInjector;

    public AdbDebuggingCheckInjector() {
        this.classInjector = new AndroidPackageManagerInjector(this.stringEncryptionClassName);
    }

    @Override
    public boolean isInjectionEnabled() {
        return super.isInjectionEnabled() && this.classInjector.prepare();
    }

    @Override
    public void recordCheckRange(Label param1, Label param2) {
        TaskProgressReporter.reportError(Messages.ANDROID_DEBUG_ENABLED_CHECK);
        int v3 = new AndroidSdkConfig(this.getClassPool()).getMinSdkApi();
        this.classInjector.emitGetPackageManager();
        int v4 = this.getLocalIndex(ANDROID_CONTEXT_TYPE);
        int v5 = this.getLocalIndex(OBJECT_TYPE);
        this.setLocalType(v4, ANDROID_CONTEXT_TYPE);
        this.invokeWithArgs(v4, ANDROID_CONTEXT_TYPE, "getApplicationInfo", new BytecodeEmitter.ArgumentEmitter[0]);
        this.throwException(applicationInfoType);
        this.invokeStaticNamed(applicationInfoType, "flags", Type.INT_TYPE);
        this.pushInt(2);
        this.monitorExit();
        this.visitLineNumber(154, param2);
        this.invokeWithArgs(v4, ANDROID_CONTEXT_TYPE, "getContentResolver", new BytecodeEmitter.ArgumentEmitter[0]);
        this.setLocalType(v5, OBJECT_TYPE);
        Label v6 = this.newLabelRef();
        int v7 = -1;
        if (v3 < 30) {
            this.classInjector.emitSdkCheck();
            v7 = this.newLocalOfType(Type.INT_TYPE);
            if (v3 < 17) {
                this.getLocalType(v7, Type.INT_TYPE);
                this.pushInt(17);
                Label v8 = this.newLabelRef();
                this.visitInsn(156, v8);
                this.emitSettingLookup("adb_enabled", false, v5);
                this.visitLineNumber(154, param2);
                this.visitJump(v6);
                this.markLabel(v8);
            }
        }
        this.emitSettingLookup("adb_enabled", true, v5);
        this.visitLineNumber(154, param2);
        if (v3 < 17) {
            this.markLabel(v6);
        }
        if (v3 < 30) {
            this.getLocalType(v7, Type.INT_TYPE);
            this.pushInt(30);
            this.visitInsn(155, param1);
        }
        this.emitSettingLookup("adb_wifi_enabled", true, v5);
        this.visitLineNumber(153, param1);
        this.visitJump(param2);
    }

    @Override
    public void applyRule(InstrumentationGeneratorAdapter param1) {
        super.applyRule(param1);
        this.classInjector.emitMethodCall();
    }

   private final void emitSettingLookup(final String param1, boolean param2, final int param3) {
      this.invokeWithArgs(
         -1,
         param2 ? contentResolverType : settingsSecureType,
         "getInt",
         new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.ClassConstantArgument(new ClassName(settingsGlobalType)) {
            @Override
            public void run() {
               AdbDebuggingCheckInjector.this.getLocalType(param3, BytecodeEmitter.OBJECT_TYPE);
            }
         }, new BytecodeEmitter.ClassConstantArgument(new ClassName(STRING_TYPE)) {
            @Override
            public void run() {
               AdbDebuggingCheckInjector.this.ldcString(param1);
            }
         }, new BytecodeEmitter.IntegerArgument(0)}
      );
      this.throwException(INTEGER_TYPE);
      this.invokeSpecial(INTEGER_TYPE, GET_MAC_ADDRESS_METHOD);
   }
}

