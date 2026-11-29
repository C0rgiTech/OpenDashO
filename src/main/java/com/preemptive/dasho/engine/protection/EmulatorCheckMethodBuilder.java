package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.bytecode.asm.AbstractBytecodeStep;
import com.preemptive.dasho.bytecode.asm.AbstractCheckAdapter;
import com.preemptive.dasho.android.AndroidPackageManagerInjector;
import com.preemptive.dasho.bytecode.asm.BytecodeEmitter;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.asm.CounterIncrementEmitter;
import com.preemptive.dasho.bytecode.instructions.EdgeWeight;
import com.preemptive.dasho.bytecode.asm.MemberSignature;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.support.collections.SignificanceRounder;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.bytecode.asm.TryCatchEmitter;
import java.security.Principal;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.Method;

public class EmulatorCheckMethodBuilder
extends AbstractBytecodeStep {
    private static final Type CERTIFICATE_FACTORY_TYPE = Type.getTypeFromClass(CertificateFactory.class);
    private static final Type CERTIFICATE_TYPE = Type.getTypeFromClass(Certificate.class);
    private static final Type X509_CERTIFICATE_TYPE = Type.getTypeFromClass(X509Certificate.class);
    private static final Type PRINCIPAL_TYPE = Type.getTypeFromClass(Principal.class);
    private static final Type UUID_TYPE = Type.getTypeFromClass(UUID.class);
    private static final Method GENERATE_CERTIFICATE_METHOD = new Method("generateCertificate", CERTIFICATE_TYPE, new Type[]{INPUT_STREAM_TYPE});
    private static final Method RANDOM_UUID_METHOD = Method.getMethod("java.util.UUID randomUUID()");
    private static final Method TO_STRING_METHOD = Method.getMethod("String toString()");
    private static final Method CONCAT_METHOD = Method.getMethod("String concat(String)");
    private static final Method GET_CAUSE_METHOD = Method.getMethod("Throwable getCause()");
    private static final List<String> BLACKLISTED_MANUFACTURERS = Collections.unmodifiableList(Arrays.asList("unknown", "GenyMotion", "Parallels Software International Inc.", "Andy OS Inc.", "AndyOS, Inc.", "MIT"));
    private static final List<String> BLACKLISTED_MODELS = Collections.unmodifiableList(Arrays.asList("AOSP on IA Emulator", "Emulator", "sdk", "AMIDuOS", "AndyWIN", "Droid4X-MAC", "AndyOSX"));
    private static final List<String> BLACKLISTED_MODEL_PREFIXES = Collections.unmodifiableList(Arrays.asList("Android SDK built", "Android SDK Built", "sdk_"));
    private static final Map<String, String> PROPERTY_MAP;

    public EmulatorCheckMethodBuilder() {
        super("EmulatorCheck", true);
    }

    @Override
    public List<Messages> getMessages() {
        return Arrays.asList(Messages.EMULATOR_USED, Messages.EMULATOR_CHECK);
    }

    @Override
    public void initialize(MemberSignature param1, TamperResponse param2) {
        this.ldcString("android.os.Build");
        this.invokeDynamic(CLASS_TYPE, GET_SIGNATURES_METHOD);
        int v3 = this.newLocalOfType(CLASS_TYPE);
        this.appendBlacklistCheck(v3, "MANUFACTURER", BLACKLISTED_MANUFACTURERS, MatchMode.EQUALS, "Manufacturer", CheckSeverity.MANUFACTURER);
        this.appendBlacklistCheck(v3, "MODEL", BLACKLISTED_MODELS, MatchMode.EQUALS, "Model", CheckSeverity.MODEL);
        this.appendBlacklistCheck(v3, "MODEL", BLACKLISTED_MODEL_PREFIXES, MatchMode.STARTS_WITH, "Model", CheckSeverity.MODEL);
        this.appendBinPathCheck();
        this.appendBuildFieldsCheck();
        this.appendHardwareCheck();
        this.appendQemuPropertyCheck();
        this.appendUuidCheck();
    }

    private final void appendBlacklistCheck(int param1, String param2, List<String> param3, MatchMode param4, String param5, CheckSeverity param6) {
        Label v7 = this.newLabelRef();
        Label v8 = this.newLabelRef();
        int v9 = this.newLocal(param1, param2);
        this.ldcString(StringUtils.joinIterable(param3, ";"));
        this.ldcString(";");
        this.invokeSpecial(STRING_TYPE, SPLIT_METHOD);
        this.visitInsnRaw();
        int v10 = this.newLocalOfType(STRING_ARRAY_TYPE);
        this.returnVoid();
        int v11 = this.newLocalOfType(Type.INT_TYPE);
        CounterIncrementEmitter v12 = CounterIncrementEmitter.newWithGivenCounter(0, v11, this.getMethodVisitor());
        this.getLocalType(v10, STRING_ARRAY_TYPE);
        this.getLocalType(v12.getCounterLocal(), Type.INT_TYPE);
        this.returnValue(STRING_TYPE);
        this.getLocalType(v9, STRING_TYPE);
        if (param4 == MatchMode.STARTS_WITH) {
            Type type = STRING_TYPE;
            this.pushPair(type, type);
        }
        this.invokeSpecial(STRING_TYPE, param4 == MatchMode.EQUALS ? ANDROID_ID_TYPE : GET_ANDROID_ID_METHOD);
        this.visitLineNumber(154, v8);
        v12.emitIncrement();
        this.pushStringWithArgs("Non-Blacklisted " + param5 + ": %EXCEPTION_TYPE", new Integer[]{v9});
        this.visitJump(v7);
        this.markLabel(v8);
        this.pushStringWithArgs("Blacklisted " + param5 + ": %EXCEPTION_TYPE", new Integer[]{v9});
        this.recordError(param6);
        this.markLabel(v7);
    }

    private final void appendBinPathCheck() {
        int v1 = this.getLocalIndex(STRING_ARRAY_TYPE);
        int v2 = this.getLocalIndex(Type.INT_TYPE);
        this.instrumentEnvironmentCheck(v1, v2);
        CounterIncrementEmitter v3 = CounterIncrementEmitter.newWithGivenCounter(0, v2, this.getMethodVisitor());
        this.visitLocalVariableRange(v1, v3.getCounterLocal(), STRING_ARRAY_TYPE, STRING_TYPE);
        this.ldcString("/system/xbin/bstk");
        this.invokeSpecial(STRING_TYPE, GET_SDK_INT_FIELD);
        this.recordLabel(AbstractCheckAdapter.Polarity.POSITIVE, v3.getBranchLabel(), CheckSeverity.PROPERTY);
        v3.emitIncrement();
    }

   private final void appendQemuPropertyCheck() {
      var v1 = new Label();
      var v2 = new TryCatchEmitter(EXCEPTION_TYPE, this.getMethodVisitor()).beginTry();
      this.context.emitGetPackageManager();
      this.context.emitMethodCall();
      int v3 = this.newLocalOfType(AndroidPackageManagerInjector.PACKAGE_MANAGER_TYPE);
      this.getLocalType(v3, AndroidPackageManagerInjector.PACKAGE_MANAGER_TYPE);
      this.context.injectGetPackageInfo(64, () -> this.ldcString("android"));
      int v4 = this.newLocal(AndroidPackageManagerInjector.PACKAGE_INFO_TYPE);
      this.visitJumpInsn(v1);
      this.getLocalType(v4, AndroidPackageManagerInjector.PACKAGE_INFO_TYPE);
      this.invokeStaticNamed(AndroidPackageManagerInjector.PACKAGE_INFO_TYPE, "signatures", ANDROID_PACKAGE_MANAGER_TYPE);
      int v5 = this.newLocal(ANDROID_PACKAGE_MANAGER_TYPE);
      this.returnVoid();
      int v6 = this.newLocalOfType(Type.INT_TYPE);
      var v7 = CounterIncrementEmitter.newWithGivenCounter(0, v6, this.getMethodVisitor());
      this.visitLocalVariableRange(v5, v7.getCounterLocal(), ANDROID_PACKAGE_MANAGER_TYPE, ANDROID_SIGNATURE_TYPE);
      int v8 = this.newLocalOfType(ANDROID_SIGNATURE_TYPE);
      this.invokeWithArgs(v8, ANDROID_SIGNATURE_TYPE, "toByteArray", new BytecodeEmitter.ArgumentEmitter[0]);
      this.throwException(BYTE_ARRAY_TYPE);
      this.pushDefaultValue(BYTE_ARRAY_INPUT_STREAM_TYPE);
      int v9 = this.newLocal(BYTE_ARRAY_INPUT_STREAM_TYPE);
      this.pushPair(BYTE_ARRAY_TYPE, BYTE_ARRAY_INPUT_STREAM_TYPE);
      this.invokeStatic(BYTE_ARRAY_INPUT_STREAM_TYPE, BYTE_ARRAY_CONSTRUCTOR);
      this.invokeWithArgs(-1, CERTIFICATE_FACTORY_TYPE, "getInstance", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.StringArgument("X509")});
      this.throwException(CERTIFICATE_FACTORY_TYPE);
      this.getLocalType(v9, BYTE_ARRAY_INPUT_STREAM_TYPE);
      this.invokeSpecial(CERTIFICATE_FACTORY_TYPE, GENERATE_CERTIFICATE_METHOD);
      int v10 = this.newLocalOfType(X509_CERTIFICATE_TYPE);
      this.invokeWithArgs(v10, X509_CERTIFICATE_TYPE, "getIssuerDN", new BytecodeEmitter.ArgumentEmitter[0]);
      this.throwException(PRINCIPAL_TYPE);
      int v11 = this.newLocalOfType(PRINCIPAL_TYPE);
      this.invokeWithArgs(v11, PRINCIPAL_TYPE, "toString", new BytecodeEmitter.ArgumentEmitter[0]);
      int v12 = this.newLocalOfType(STRING_TYPE);
      this.pushStringWithArgs("Issuer Distinguished Name: %EXCEPTION_TYPE", new Integer[]{v12});
      this.invokeWithArgs(v12, STRING_TYPE, "contains", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.ClassConstantArgument(new ClassName(CHAR_SEQUENCE_TYPE)) {
         @Override
         public void run() {
            EmulatorCheckMethodBuilder.this.ldcString("O=BlueStacks");
         }
      }});
      this.throwException(BOOLEAN_TYPE);
      this.invokeSpecial(BOOLEAN_TYPE, ANDROID_NETWORK_INFO_TYPE);
      this.recordLabel(AbstractCheckAdapter.Polarity.POSITIVE, v1, EmulatorCheckMethodBuilder.CheckSeverity.BINARY_PATH);
      v7.emitIncrement();
      v2.endTryCatch(new AbstractCheckAdapter.TimerCallback());
      this.markLabel(v1);
   }

    private final void appendBuildFieldsCheck() {
        this.appendConstantCheck("/system/bin/bstshutdown", CheckSeverity.PROCESS);
    }

    private final void appendHardwareCheck() {
        this.appendConstantCheck("/dev/socket/bstfolderd", CheckSeverity.CERTIFICATE);
    }

    private final void appendConstantCheck(String param1, CheckSeverity param2) {
        this.ldcString(param1);
        this.pushDefaultValue(FILE_TYPE);
        int v3 = this.newLocal(FILE_TYPE);
        this.pushPair(STRING_TYPE, FILE_TYPE);
        this.invokeStatic(FILE_TYPE, STRING_CONSTRUCTOR);
        this.invokeWithArgs(v3, FILE_TYPE, "exists", new BytecodeEmitter.ArgumentEmitter[0]);
        this.throwException(BOOLEAN_TYPE);
        this.invokeSpecial(BOOLEAN_TYPE, ANDROID_LOG_I_METHOD);
        this.record(AbstractCheckAdapter.Polarity.POSITIVE, param2);    }

    private final int newLocal(int param1, String param2) {
        this.getLocalType(param1, CLASS_TYPE);
        this.ldcString(param2);
        this.invokeSpecial(CLASS_TYPE, ANDROID_TELEPHONY_MANAGER_TYPE);
        this.ldcString(null);        this.invokeSpecial(ANDROID_SIGNATURES_TYPE, GET_DEVICE_ID_METHOD);
        this.throwException(BytecodeEmitter.STRING_TYPE);
        return this.newLocalOfType(BytecodeEmitter.STRING_TYPE);
    }

   private final void appendUuidCheck() {
      var v1 = this.newLabelRef();
      this.pushStringWithArgs("Starting NOX checks...", new Integer[0]);
      int v2 = this.getLocalIndex(CONSTRUCTOR_TYPE);
      this.invokeWithEmitters(v2, FILE_INPUT_STREAM_TYPE, new BytecodeEmitter.Emitter[]{new BytecodeEmitter.ClassLoaderArgument(STRING_TYPE)});
      var v3 = PROPERTY_MAP.keySet();
      this.pushInt(v3.size());
      this.visitInsnRaw();
      this.checkCast(STRING_TYPE);
      int v4 = this.newLocalOfType(STRING_ARRAY_TYPE);
      this.checkCast(STRING_TYPE);
      int v5 = this.newLocalOfType(STRING_ARRAY_TYPE);
      int v6 = 0;

      for (String v8 : v3) {
         this.getLocalType(v4, STRING_ARRAY_TYPE);
         this.pushInt(v6);
         this.ldcString(v8);
         this.logDebug(STRING_TYPE);
         this.getLocalType(v5, STRING_ARRAY_TYPE);
         this.pushInt(v6);
         this.ldcString(PROPERTY_MAP.get(v8));
         this.logDebug(STRING_TYPE);
         v6++;
      }

      var var10 = CounterIncrementEmitter.newWithCounter(0, v3.size(), this.getMethodVisitor());
      this.getLocalType(v4, STRING_ARRAY_TYPE);
      this.getLocalType(var10.getCounterLocal(), Type.INT_TYPE);
      this.returnValue(STRING_TYPE);
      var var11 = this.newLocalOfType(STRING_TYPE);
      this.getLocalType(v5, STRING_ARRAY_TYPE);
      this.getLocalType(var10.getCounterLocal(), Type.INT_TYPE);
      this.returnValue(STRING_TYPE);
      int v9 = this.newLocalOfType(STRING_TYPE);
      this.pushStringWithArgs("NOX check for directory %EXCEPTION_TYPE", new Integer[]{var11});
      this.appendCompare(v9, v9, v1, v2);
      var10.emitIncrement();
      this.markLabel(v1);
   }

    private final void appendCompare(int param1, int param2, Label param3, int param4) {
        Label v5 = this.newLabelRef();
        Label v6 = this.newLabelRef();
        Label v7 = this.newLabelRef();
        int v8 = this.getLocalIndex(STRING_TYPE);
        int v9 = this.getLocalIndex(THROWABLE_TYPE);
        int v10 = this.getLocalIndex(Type.INT_TYPE);
        int v11 = this.getLocalIndex(OBJECT_TYPE);
        this.getLocalType(param1, STRING_TYPE);
        this.ldcString(";");
        this.invokeSpecial(STRING_TYPE, SPLIT_METHOD);
        this.visitInsnRaw();
        int v12 = this.newLocalOfType(STRING_ARRAY_TYPE);
        this.returnVoid();
        int v13 = this.newLocalOfType(Type.INT_TYPE);
        this.pushInt(-1);
        int v14 = this.newLocalOfType(Type.INT_TYPE);
        CounterIncrementEmitter v15 = CounterIncrementEmitter.newWithGivenCounter(0, v13, this.getMethodVisitor());
        this.getLocalType(v15.getCounterLocal(), Type.INT_TYPE);
        this.getLocalType(v13, Type.INT_TYPE);
        this.visitTypeInsn(Type.INT_TYPE, 156, v15.getBranchLabel());
        this.getLocalType(v12, STRING_ARRAY_TYPE);
        this.getLocalType(v15.getCounterLocal(), Type.INT_TYPE);
        this.returnValue(STRING_TYPE);
        this.setLocalType(v8, STRING_TYPE);
        this.pushStringWithArgs("Checking %EXCEPTION_TYPE", new Integer[]{v8});
        this.appendBranch(v8, v9, v10, v5, v15.getEndLabel(), param4, v11);
        this.getLocalType(v14, Type.INT_TYPE);
        this.visitLineNumber(155, v7);
        this.getLocalType(v14, Type.INT_TYPE);
        this.getLocalType(v10, Type.INT_TYPE);
        this.visitTypeInsn(Type.INT_TYPE, 154, v5);
        this.visitJump(v15.getEndLabel());
        this.markLabel(v7);
        this.getLocalType(v10, Type.INT_TYPE);
        this.setLocalType(v14, Type.INT_TYPE);
        v15.emitIncrement();
        this.getLocalType(v14, Type.INT_TYPE);
        this.visitLineNumber(155, v6);
        int v16 = this.getLocalIndex(STRING_TYPE);
        this.getLocalType(param2, STRING_TYPE);
        this.invokeDynamic(UUID_TYPE, RANDOM_UUID_METHOD);
        this.invokeSpecial(OBJECT_TYPE, TO_STRING_METHOD);
        this.invokeSpecial(STRING_TYPE, CONCAT_METHOD);
        this.setLocalType(v16, STRING_TYPE);
        this.appendBranch(v16, v9, v10, v6, v6, param4, v11);
        this.getLocalType(v10, Type.INT_TYPE);
        this.getLocalType(v14, Type.INT_TYPE);
        this.visitTypeInsn(Type.INT_TYPE, 154, v5);
        this.visitJump(v6);
        this.markLabel(v5);
        this.pushStringWithArgs("NOX check triggered...", new Integer[0]);
        this.recordError(CheckSeverity.UUID);
        this.visitJump(param3);
        this.markLabel(v6);
    }

    private final void appendBranch(int param1, int param2, int param3, Label param4, Label param5, int param6, int param7) {
        Label v8 = this.newLabelRef();
        Label v9 = this.newLabelRef();
        Label v10 = this.newLabelRef();
        Label v11 = this.newLabelRef();
        Label v12 = this.newLabelRef();
        Label v13 = this.newLabelRef();
        Label v14 = this.newLabelRef();
        Label v15 = this.newLabelRef();
        Label v16 = this.newLabelRef();
        Label v17 = this.newLabelRef();
        this.visitTryCatchBlock(v8, v9, v13, EXCEPTION_TYPE.getInternalName());
        this.visitTryCatchBlock(v10, v11, v12, EXCEPTION_TYPE.getInternalName());
        this.visitTryCatchBlock(v14, v15, v16, EXCEPTION_TYPE.getInternalName());
        this.markLabel(v8);
        this.emitArguments(param7, param6, new BytecodeEmitter.ValueInitializer[]{new BytecodeEmitter.LocalVariableInitializer(param1, OBJECT_TYPE)});
        this.markLabel(v9);
        this.markLabel(v10);
        this.invokeWithArgs(param7, OBJECT_TYPE, "close", new BytecodeEmitter.ArgumentEmitter[0]);
        this.logDashOMessage();
        this.markLabel(v11);
        this.visitJump(param4);
        this.markLabel(v12);
        this.visitTypeConstant(OBJECT_TYPE);
        this.logDashOMessage();
        this.popValue();
        this.visitJump(param4);
        this.markLabel(v13);
        this.visitTypeConstant(THROWABLE_TYPE);
        this.invokeSpecial(THROWABLE_TYPE, GET_CAUSE_METHOD);
        this.setLocalType(param2, THROWABLE_TYPE);
        this.popValue();
        this.getLocalType(param2, THROWABLE_TYPE);
        this.visitJumpInsn(param5);
        this.getLocalType(param2, THROWABLE_TYPE);
        this.invokeSpecial(THROWABLE_TYPE, GET_CAUSE_METHOD);
        this.setLocalType(param2, THROWABLE_TYPE);
        this.getLocalType(param2, THROWABLE_TYPE);
        this.visitJumpInsn(param5);
        this.getLocalType(param2, THROWABLE_TYPE);
        this.invokeSpecial(OBJECT_TYPE, GET_CLASS_METHOD);
        this.markLabel(v14);
        this.ldcString("errno");
        this.invokeSpecial(CLASS_TYPE, ANDROID_TELEPHONY_MANAGER_TYPE);
        this.getLocalType(param2, THROWABLE_TYPE);
        this.invokeSpecial(ANDROID_SIGNATURES_TYPE, ANDROID_BUILD_TYPE);
        this.setLocalType(param3, Type.INT_TYPE);
        this.visitJump(v17);
        this.markLabel(v15);
        this.markLabel(v16);
        this.visitTypeConstant(OBJECT_TYPE);
        this.logDashOMessage();
        this.popValue();
        this.visitJump(param5);
        this.markLabel(v17);
    }

    @Override
    public String getCheckName() {
        return "emulator check";
    }

    static {
        LinkedHashMap<String, String> v0 = new LinkedHashMap<String, String>();
        Iterator<String> v1 = Arrays.asList("/etc/init.nox.sh", "/ueventd.nox.rc", "/init.nox.rc", "/fstab.nox", "/dev/vboxguest", "/dev/vboxuser").iterator();
        while (v1.hasNext()) {
            String v2 = v1.next();
            String v3 = v2.substring(0, v2.lastIndexOf("/") + 1);
            if (v0.containsKey(v3)) {
                v0.put(v3, (String)v0.get(v3) + ";" + v2);
            } else {
                v0.put(v3, v2);
            }
        }
        PROPERTY_MAP = Collections.unmodifiableMap(v0);
    }

    public static enum CheckSeverity implements EdgeWeight
    {
        MANUFACTURER(100),
        MODEL(100),
        BINARY_PATH(100),
        PROPERTY(100),
        PROCESS(100),
        CERTIFICATE(100),
        UUID(100);

        private final double weight;

        private CheckSeverity(int param3) {
            this.weight = SignificanceRounder.roundToSignificance(param3, this.ordinal());
        }

        @Override
        public double getWeight() {
            return this.weight;
        }
    }

    private static enum MatchMode {
        EQUALS,
        STARTS_WITH;

    }
}
