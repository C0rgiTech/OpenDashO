package com.preemptive.dasho.bytecode.asm;

import com.preemptive.dasho.android.AndroidPackageManagerInjector;
import com.preemptive.dasho.android.AndroidSdkConfig;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.engine.protection.TamperCheckInjector;
import com.preemptive.dasho.engine.TaskProgressReporter;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.Method;

public final class MethodAdviceAdapter
extends TamperCheckInjector {
    private static final Type[] argumentTypes = new Type[]{BYTE_ARRAY_TYPE, BYTE_ARRAY_TYPE};
    private static final Type returnType = Type.getTypeFromClass(Arrays.class);
    private static final Method onMethodEnterMethod = new Method("getBytes", BYTE_ARRAY_TYPE, STRING_ARG_TYPES);
    private static final Method onMethodExitMethod = new Method("toByteArray", BYTE_ARRAY_TYPE, NO_ARG_TYPES);
    private static final Method constructorMethod = new Method("equals", Type.BOOLEAN_TYPE, argumentTypes);
    private static final Method staticInitializerMethod = new Method("getPackageName", STRING_TYPE, NO_ARG_TYPES);
    private final AndroidPackageManagerInjector methodVisitor = new AndroidPackageManagerInjector("TamperCheck");

    public MethodAdviceAdapter() {
        super(true);
    }

    @Override
    public boolean isInjectionEnabled() {
        return super.isInjectionEnabled() && this.methodVisitor.prepare();
    }

    @Override
    public String[] splitDescriptor(String param1) {
        return param1.split(",");
    }

    @Override
    public void addTamperCheck(List<String> param1, Label param2, Label param3) {
        TaskProgressReporter.reportError(Messages.ANDROID_TAMPER_CHECK);
        this.getMethodVisitor().flush();
        int v4 = this.getLocalIndex(BYTE_ARRAY_TYPE);
        int v5 = this.getLocalIndex(ANDROID_PACKAGE_MANAGER_TYPE);
        int v6 = this.getLocalIndex(Type.INT_TYPE);
        int v7 = this.getLocalIndex(Type.INT_TYPE);
        if (AbstractCheckAdapter.logMode.isEnabled()) {
            System.out.println("local encodedCertificate = " + v4);
            System.out.println("local signatures = " + v5);
            System.out.println("local i = " + v6);
            System.out.println("local len = " + v7);
        }
        this.methodVisitor.emitGetPackageManager();
        int v8 = this.newLocal(ANDROID_CONTEXT_TYPE);
        this.methodVisitor.emitMethodCall();
        AndroidSdkConfig v9 = new AndroidSdkConfig(this.getClassPool());
        if (v9.getMinSdkApi() < 28) {
            this.methodVisitor.emitSdkCheck();
            this.pushInt(28);
            Label v10 = this.newLabelRef();
            this.visitInsn(156, v10);
            this.methodVisitor.injectGetPackageInfo(64, () -> {
                this.getLocalType(v8, ANDROID_CONTEXT_TYPE);
                this.invokeSpecial(ANDROID_CONTEXT_TYPE, staticInitializerMethod);
            });
            this.invokeStaticNamed(AndroidPackageManagerInjector.PACKAGE_INFO_TYPE, "signatures", ANDROID_PACKAGE_MANAGER_TYPE);
            this.visitInsnRaw();
            this.setLocalType(v5, ANDROID_PACKAGE_MANAGER_TYPE);
            this.returnVoid();
            this.setLocalType(v7, Type.INT_TYPE);
            for (String v12 : param1) {
                Label v13 = this.newLabelRef();
                Label v14 = this.newLabelRef();
                this.ldcStringUtf8(v12);
                this.ldcString("ISO8859-1");
                this.invokeSpecial(STRING_TYPE, onMethodEnterMethod);
                this.setLocalType(v4, BYTE_ARRAY_TYPE);
                this.pushInt(0);
                this.setLocalType(v6, Type.INT_TYPE);
                this.visitJump(v14);
                this.markLabel(v13);
                this.visitLocalVariableRange(v5, v6, ANDROID_PACKAGE_MANAGER_TYPE, ANDROID_SIGNATURE_TYPE);
                this.invokeSpecial(ANDROID_SIGNATURE_TYPE, onMethodExitMethod);
                this.getLocalType(v4, BYTE_ARRAY_TYPE);
                this.invokeDynamic(returnType, constructorMethod);
                this.visitLineNumber(154, param2);
                this.visitIincInsn(v6, 1);
                this.markLabel(v14);
                this.getLocalType(v6, Type.INT_TYPE);
                this.getLocalType(v7, Type.INT_TYPE);
                this.visitInsn(155, v13);
            }
            this.visitJump(param3);
            this.markLabel(v10);
        }
        this.visitTypeConstant(ANDROID_CONTEXT_TYPE);
        int v10 = this.newLocalOfType(AndroidPackageManagerInjector.PACKAGE_MANAGER_TYPE);
        Iterator<String> v11 = param1.iterator();
        while (true) {
            String v12;
            if (!v11.hasNext()) {
                this.visitJump(param3);
                this.popValue();
                return;
            }
            v12 = v11.next();
            this.getLocalType(v10, AndroidPackageManagerInjector.PACKAGE_MANAGER_TYPE);
            this.methodVisitor.injectPackageQuery(v12, () -> {
                this.getLocalType(v8, ANDROID_CONTEXT_TYPE);
                this.invokeSpecial(ANDROID_CONTEXT_TYPE, staticInitializerMethod);
            });
            this.visitLineNumber(154, param2);
        }
    }

    @Override
    public void applyRule(InstrumentationGeneratorAdapter param1) {
        super.applyRule(param1);
        this.methodVisitor.applyRule(param1);
    }
}
