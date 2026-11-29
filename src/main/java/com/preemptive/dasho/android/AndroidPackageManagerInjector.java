package com.preemptive.dasho.android;

import com.preemptive.dasho.bytecode.asm.BytecodeEmitter;
import com.preemptive.dasho.support.logging.LogSink;
import com.preemptive.dasho.bytecode.asm.MemberSignature;
import com.preemptive.dasho.support.logging.UnsupportedServiceHandler;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.Method;

public class AndroidPackageManagerInjector
extends UnsupportedServiceHandler {
    public static final Type PACKAGE_INFO_TYPE = Type.getType("Landroid/content/pm/PackageInfo;");
    public static final Type PACKAGE_MANAGER_TYPE = Type.getType("Landroid/content/pm/PackageManager;");
    public static final Type APPLICATION_INFO_TYPE = Type.getType("Landroid/content/pm/ApplicationInfo;");
    public static final Type BUILD_VERSION_TYPE = Type.getType("Landroid/os/Build$VERSION;");
    private static final Method GET_PACKAGE_MANAGER_METHOD = new Method("getPackageManager", PACKAGE_MANAGER_TYPE, NO_ARG_TYPES);
    private boolean getterAvailable = false;

    public AndroidPackageManagerInjector(String param1) {
        super(param1);
    }

    public boolean prepare() {
        if (this.isStatic()) {
            this.visitVarInsnName(this.stringEncryptionClassName + " cannot be used on static methods");
            return false;
        }
        MemberSignature v1 = new MemberSignature("getApplicationContext()", MemberSignature.MemberKind.GETTER, ANDROID_CONTEXT_TYPE);
        if (this.matchesMethod(v1, false)) {
            this.getterAvailable = v1.isDeprecated();
        }
        return true;
    }

    public void emitGetPackageManager() {
        this.dupValue();
        if (this.getterAvailable) {
            this.invokeVirtual(this.getReturnType(), GET_APPLICATION_CONTEXT_METHOD);
            return;
        }
        this.invokeSpecial(this.getReturnType(), GET_APPLICATION_CONTEXT_METHOD);
    }

    public void emitMethodCall() {
        this.invokeSpecial(ANDROID_CONTEXT_TYPE, GET_PACKAGE_MANAGER_METHOD);
    }

    public void injectGetPackageInfo(int param1, LogSink param2) {
        int v3 = this.getLocalIndex(PACKAGE_MANAGER_TYPE);
        this.setLocalType(v3, PACKAGE_MANAGER_TYPE);
        this.pushType(ANDROID_PACKAGE_INFO_TYPE);
        this.ldcString("invoke");
        this.visitIntInsn(CLASS_TYPE, 2);
        this.addLocalVariable(0, CLASS_TYPE, OBJECT_TYPE);
        this.addLocalVariable(1, CLASS_TYPE, ANDROID_ACTIVITY_TYPE);
        this.invokeSpecial(CLASS_TYPE, GET_PACKAGE_NAME_METHOD);
        this.getLocalType(v3, PACKAGE_MANAGER_TYPE);
        this.invokeSpecial(OBJECT_TYPE, GET_CLASS_METHOD);
        this.ldcString("getPackageInfo");
        this.visitIntInsn(CLASS_TYPE, 2);
        this.addLocalVariable(0, CLASS_TYPE, STRING_TYPE);
        this.addLocalVariable(1, CLASS_TYPE, Type.INT_TYPE);
        this.invokeSpecial(CLASS_TYPE, GET_PACKAGE_NAME_METHOD);
        this.visitIntInsn(OBJECT_TYPE, 2);
        this.visitInsnRaw();
        this.pushInt(0);
        this.getLocalType(v3, PACKAGE_MANAGER_TYPE);
        this.logDebug(OBJECT_TYPE);
        this.visitInsnRaw();
        this.pushInt(1);
        this.visitIntInsn(OBJECT_TYPE, 2);
        this.visitInsnRaw();
        this.pushInt(0);
        param2.runTimer();
        this.logDebug(OBJECT_TYPE);
        this.visitInsnRaw();
        this.pushInt(1);
        this.setLineNumber(param1);
        this.logDebug(OBJECT_TYPE);
        this.logDebug(OBJECT_TYPE);
        this.invokeSpecial(ANDROID_PACKAGE_INFO_TYPE, ANDROID_LOG_D_METHOD);
        this.throwException(PACKAGE_INFO_TYPE);
    }

    public void emitSdkCheck() {
        this.getField(BUILD_VERSION_TYPE, "SDK_INT", Type.INT_TYPE);
    }

   public void injectPackageQuery(String param1, LogSink param2) {
      int v3 = this.newLocalOfType(PACKAGE_MANAGER_TYPE);
      this.ldcString(param1);
      int v4 = this.newLocalOfType(STRING_TYPE);
      param2.runTimer();
      final int v5 = this.newLocalOfType(STRING_TYPE);
      this.invokeWithArgs(v4, STRING_TYPE, "getBytes", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.StringArgument("ISO8859-1")});
      final int v6 = this.newLocalOfType(BYTE_ARRAY_TYPE);
      this.invokeWithArgs(v3, PACKAGE_MANAGER_TYPE, "hasSigningCertificate", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.TypeArgument(STRING_TYPE) {
         public void run() {
            AndroidPackageManagerInjector.this.getLocalType(v5, BytecodeEmitter.STRING_TYPE);
         }
      }, new BytecodeEmitter.TypeArgument(BYTE_ARRAY_TYPE) {
         public void run() {
            AndroidPackageManagerInjector.this.getLocalType(v6, BytecodeEmitter.BYTE_ARRAY_TYPE);
         }
      }, new BytecodeEmitter.IntegerArgument(0)});
      this.throwException(BOOLEAN_TYPE);
      this.invokeSpecial(BOOLEAN_TYPE, ANDROID_LOG_I_METHOD);
   }
}
