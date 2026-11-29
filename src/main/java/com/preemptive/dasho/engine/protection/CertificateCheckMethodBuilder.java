package com.preemptive.dasho.engine.protection;
import com.preemptive.dasho.bytecode.asm.AbstractCheckAdapter.TimerCallback;


import com.preemptive.dasho.bytecode.asm.AbstractBytecodeStep;
import com.preemptive.dasho.bytecode.asm.AbstractCheckAdapter;
import com.preemptive.dasho.android.AndroidPackageManagerInjector;
import com.preemptive.dasho.android.AndroidSdkConfig;
import com.preemptive.dasho.bytecode.asm.BytecodeEmitter;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.asm.CounterIncrementEmitter;
import com.preemptive.dasho.bytecode.instructions.EdgeWeight;
import com.preemptive.dasho.support.logging.LogDispatcher;
import com.preemptive.dasho.bytecode.asm.MemberSignature;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.support.collections.MutableBoolean;
import com.preemptive.dasho.support.collections.SignificanceRounder;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.bytecode.asm.TryCatchEmitter;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import java.io.File;
import java.io.IOException;
import java.security.Principal;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.List;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.Method;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

public class CertificateCheckMethodBuilder
extends AbstractBytecodeStep {
    private static final ClassName INVOCATION_TARGET_EXCEPTION = new ClassName("java.lang.reflect.InvocationTargetException");
    public static final String DEBUG_CERTIFICATE_PEM = "308204a830820390a003020102020900936eacbe07f201df300d06092a864886f70d0101050500308194310b3009060355040613025553311330110603550408130a43616c69666f726e6961311630140603550407130d4d6f756e7461696e20566965773110300e060355040a1307416e64726f69643110300e060355040b1307416e64726f69643110300e06035504031307416e64726f69643122302006092a864886f70d0109011613616e64726f696440616e64726f69642e636f6d301e170d3038303232393031333334365a170d3335303731373031333334365a308194310b3009060355040613025553311330110603550408130a43616c69666f726e6961311630140603550407130d4d6f756e7461696e20566965773110300e060355040a1307416e64726f69643110300e060355040b1307416e64726f69643110300e06035504031307416e64726f69643122302006092a864886f70d0109011613616e64726f696440616e64726f69642e636f6d30820120300d06092a864886f70d01010105000382010d00308201080282010100d6931904dec60b24b1edc762e0d9d8253e3ecd6ceb1de2ff068ca8e8bca8cd6bd3786ea70aa76ce60ebb0f993559ffd93e77a943e7e83d4b64b8e4fea2d3e656f1e267a81bbfb230b578c20443be4c7218b846f5211586f038a14e89c2be387f8ebecf8fcac3da1ee330c9ea93d0a7c3dc4af350220d50080732e0809717ee6a053359e6a694ec2cb3f284a0a466c87a94d83b31093a67372e2f6412c06e6d42f15818dffe0381cc0cd444da6cddc3b82458194801b32564134fbfde98c9287748dbf5676a540d8154c8bbca07b9e247553311c46b9af76fdeeccc8e69e7c8a2d08e782620943f99727d3c04fe72991d99df9bae38a0b2177fa31d5b6afee91f020103a381fc3081f9301d0603551d0e04160414485900563d272c46ae118605a47419ac09ca8c113081c90603551d230481c13081be8014485900563d272c46ae118605a47419ac09ca8c11a1819aa48197308194310b3009060355040613025553311330110603550408130a43616c69666f726e6961311630140603550407130d4d6f756e7461696e20566965773110300e060355040a1307416e64726f69643110300e060355040b1307416e64726f69643110300e06035504031307416e64726f69643122302006092a864886f70d0109011613616e64726f696440616e64726f69642e636f6d820900936eacbe07f201df300c0603551d13040530030101ff300d06092a864886f70d010105050003820101007aaf968ceb50c441055118d0daabaf015b8a765a27a715a2c2b44f221415ffdace03095abfa42df70708726c2069e5c36eddae0400be29452c084bc27eb6a17eac9dbe182c204eb15311f455d824b656dbe4dc2240912d7586fe88951d01a8feb5ae5a4260535df83431052422468c36e22c2a5ef994d61dd7306ae4c9f6951ba3c12f1d1914ddc61f1a62da2df827f603fea5603b2c540dbd7c019c36bab29a4271c117df523cdbc5f3817a49e0efa60cbd7f74177e7a4f193d43f4220772666e4c4d83e1bd5a86087cf34f2dec21e245ca6c2bb016e683638050d2c430eea7c26a1c49d3760a58ab7f1a82cc938b4831384324bd0401fa12163a50570e684d";
    public static final String INSTALL_PACKAGES_PERMISSION = "android.permission.REQUEST_INSTALL_PACKAGES";
    public static final String ISSUER_SUBJECT_PATTERN = "(CN=Android, OU=Android, O=Google Inc\\., L=Mountain View, ST=California, C=US|CN=\\w{5,10})";
    public static final String PACKAGE_NAME_PATTERN = "\\w{1,}\\.\\w{1,}";
    private static final Type CERTIFICATE_FACTORY_TYPE = Type.getTypeFromClass(CertificateFactory.class);
    private static final Type X509_CERTIFICATE_TYPE = Type.getTypeFromClass(X509Certificate.class);
    private static final Type PRINCIPAL_TYPE = Type.getTypeFromClass(Principal.class);
    private static final Method CONCAT_METHOD = new Method("concat", STRING_TYPE, STRING_ARG_TYPES);
    private static final Method LENGTH_METHOD = new Method("length", Type.INT_TYPE, NO_ARG_TYPES);
    private static final Method SUBSTRING_METHOD = new Method("substring", STRING_TYPE, new Type[]{Type.INT_TYPE, Type.INT_TYPE});
    private static final Method SPLIT_METHOD = new Method("split", STRING_ARRAY_TYPE, STRING_ARG_TYPES);
    private static final Method TO_CHARS_STRING_METHOD = new Method("toCharsString", STRING_TYPE, NO_ARG_TYPES);
    private boolean checkEnabled = false;

    public CertificateCheckMethodBuilder() {
        super("RootCheck", true);
    }

    @Override
    public List<Messages> getMessages() {
        return Arrays.asList(Messages.ROOT_USED, Messages.ROOT_CHECK);
    }

    @Override
    public void initialize(MemberSignature param1, TamperResponse param2) {
        this.reset();
        this.emitCertCheck();
        this.emitPermissionCheck();
        this.emitInstallCheck();
        this.emitReflectCheck();
        this.emitDeviceCheck();
        this.emitEmulatorCheck();
    }

    private final void emitCertCheck() {
        Label v1 = this.newLabelRef();
        TryCatchEmitter v2 = new TryCatchEmitter(EXCEPTION_TYPE, this.getMethodVisitor()).beginTry();
        String[] v3 = new String[]{"/system/bin/su", "/system/bin/sudo", "/system/xbin/su", "/system/xbin/sudo", "/sbin/su", "/sbin/sudo", "/system/sbin/su", "/system/sbin/sudo", "/vendor/bin/su", "/vendor/bin/sudo"};
        int v4 = this.emitMainMethod(v3);
        CounterIncrementEmitter v5 = CounterIncrementEmitter.newWithCounter(0, 10, this.getMethodVisitor());
        this.visitLocalVariableRange(v4, v5.getCounterLocal(), STRING_ARRAY_TYPE, STRING_TYPE);
        this.emitMethodCall(AbstractCheckAdapter.Polarity.POSITIVE, v1, SdkLevel.UNKNOWN);
        v5.emitIncrement();
        v2.endTryCatch(this.new TimerCallback());
        this.markLabel(v1);
    }

    private final void emitPermissionCheck() {
        Label v1 = this.newLabelRef();
        TryCatchEmitter v2 = new TryCatchEmitter(EXCEPTION_TYPE, this.getMethodVisitor()).beginTry();
        int v3 = this.getLocalIndex(STRING_ARRAY_TYPE);
        int v4 = this.getLocalIndex(Type.INT_TYPE);
        this.instrumentEnvironmentCheck(v3, v4);
        CounterIncrementEmitter v5 = CounterIncrementEmitter.newWithGivenCounter(0, v4, this.getMethodVisitor());
        this.visitLocalVariableRange(v3, v5.getCounterLocal(), STRING_ARRAY_TYPE, STRING_TYPE);
        this.ldcString("/sudo");
        this.invokeSpecial(STRING_TYPE, CONCAT_METHOD);
        int v6 = this.getLocalIndex(STRING_TYPE);
        this.setLocalType(v6, STRING_TYPE);
        this.getLocalType(v6, STRING_TYPE);
        this.emitMethodCall(AbstractCheckAdapter.Polarity.POSITIVE, v1, SdkLevel.ANDROID_4);
        this.getLocalType(v6, STRING_TYPE);
        this.pushInt(0);
        this.getLocalType(v6, STRING_TYPE);
        this.invokeSpecial(STRING_TYPE, LENGTH_METHOD);
        this.pushInt(2);
        this.storeLocal(100, Type.INT_TYPE);
        this.invokeSpecial(STRING_TYPE, SUBSTRING_METHOD);
        this.emitMethodCall(AbstractCheckAdapter.Polarity.POSITIVE, v1, SdkLevel.ANDROID_4);
        v5.emitIncrement();
        v2.endTryCatch(this.new TimerCallback());
        this.markLabel(v1);
    }

    private final void emitInstallCheck() {
        Label v1 = this.newLabelRef();
        this.ldcString("/system/etc/security/otacerts.zip");
        this.emitMethodCall(AbstractCheckAdapter.Polarity.NEGATIVE, v1, SdkLevel.ANDROID_5);
        this.markLabel(v1);
    }

    private final void emitReflectCheck() {
        int v2;
        Label v1 = this.newLabelRef();
        this.ldcString("android.os.Build");
        this.invokeDynamic(CLASS_TYPE, GET_SIGNATURES_METHOD);
        this.ldcString("TAGS");
        this.invokeSpecial(CLASS_TYPE, ANDROID_TELEPHONY_MANAGER_TYPE);
        this.ldcString(null);
        this.invokeSpecial(ANDROID_SIGNATURES_TYPE, GET_DEVICE_ID_METHOD);
        this.throwException(STRING_TYPE);
        if (logMode.isEnabled()) {
            v2 = this.newLocal(STRING_TYPE);
            this.pushStringWithArgs("Build.TAGS=%s", new Integer[]{v2});
        }
        this.ldcString(",");
        this.invokeSpecial(STRING_TYPE, SPLIT_METHOD);
        v2 = this.newLocal(STRING_ARRAY_TYPE);
        this.returnVoid();
        int v3 = this.newLocalOfType(Type.INT_TYPE);
        this.setStaticFlag(true);
        int v4 = this.newLocalOfType(Type.BOOLEAN_TYPE);
        CounterIncrementEmitter v5 = CounterIncrementEmitter.newWithGivenCounter(0, v3, this.getMethodVisitor());
        this.visitLocalVariableRange(v2, v5.getCounterLocal(), STRING_ARRAY_TYPE, STRING_TYPE);
        int v6 = this.newLocalOfType(STRING_TYPE);
        this.getLocalType(v6, STRING_TYPE);
        this.ldcString("release-keys");
        this.invokeSpecial(STRING_TYPE, GET_SDK_INT_FIELD);
        if (logMode.isEnabled()) {
            this.visitInsnRaw();
            int v7 = this.getNextLocal();
            this.pushStringWithArgs("tag %s: %s", new Integer[]{v6, v7});
        }
        Label v7 = this.newLabelRef();
        this.visitLineNumber(153, v7);
        this.setStaticFlag(false);
        this.setLocalType(v4, Type.BOOLEAN_TYPE);
        this.markLabel(v7);
        v5.emitIncrement();
        this.getLocalType(v4, Type.BOOLEAN_TYPE);
        if (logMode != AbstractCheckAdapter.LogMode.OFF) {
            this.visitInsnRaw();
            v6 = this.getNextLocal();
            this.pushStringWithArgs("Build.TAGS appears to be rooted: %s", new Integer[]{v6});
        }
        this.recordLabel(AbstractCheckAdapter.Polarity.POSITIVE, v1, SdkLevel.ANDROID_6);
        this.markLabel(v1);
    }

    private final void emitDeviceCheck() {
        Label v1 = this.newLabelRef();
        String[] v2 = new String[]{"com.noshufou.android.su", "com.thirdparty.superuser", "eu.chainfire.supersu", "eu.chainfire.suhide", "com.koushikdutta.superuser", "com.zachspong.temprootremovejb", "com.ramdroid.appquarantine", "com.topjohnwu.magisk", "com.kingouser.com", "com.geohot.towelroot", "io.github.vvb2060.magisk", "io.github.huskydg.magisk", "com.koushikdutta.rommanager", "com.devadvance.rootcloak", "de.robv.android.xposed.installer", "com.smedialink.oneclickroot", "com.bigtincan.android.adfree", "com.jrummyapps.rootbrowser", "com.ifroot.kinguser", "com.amphoras.hidemyroot", "com.baach.hashdeviceid"};
        int v3 = this.emitMainMethod(v2);
        TryCatchEmitter v4 = new TryCatchEmitter(INVOCATION_TARGET_EXCEPTION, this.getMethodVisitor());
        TryCatchEmitter v5 = new TryCatchEmitter(EXCEPTION_TYPE, this.getMethodVisitor()).beginTry();
        this.context.emitGetPackageManager();
        this.context.emitMethodCall();
        int v6 = this.newLocalOfType(AndroidPackageManagerInjector.PACKAGE_MANAGER_TYPE);
        CounterIncrementEmitter v7 = CounterIncrementEmitter.newWithCounter(0, 21, this.getMethodVisitor());
        this.visitLocalVariableRange(v3, v7.getCounterLocal(), STRING_ARRAY_TYPE, STRING_TYPE);
        int v8 = this.newLocalOfType(STRING_TYPE);
        this.pushStringWithArgs("Checking for package %s ...", new Integer[]{v8});
        v4.beginTry();
        this.getLocalType(v6, AndroidPackageManagerInjector.PACKAGE_MANAGER_TYPE);
        this.context.injectGetPackageInfo(1, () -> this.getLocalType(v8, STRING_TYPE));
        this.logDashOMessage();
        this.pushStringWithArgs("FOUND PACKAGE: %s", new Integer[]{v8});
        this.recordError(SdkLevel.ANDROID_7);
        this.visitJump(v1);
        v4.endTry();
        v7.emitIncrement();
        this.visitJump(v1);
        v5.endTryCatch(this.new TimerCallback());
        this.markLabel(v1);
    }

   private final void emitEmulatorCheck() {
      var v1 = this.newLabelRef();
      var v2 = new TryCatchEmitter(EXCEPTION_TYPE, this.getMethodVisitor()).beginTry();
      this.context.emitGetPackageManager();
      this.context.emitMethodCall();
      int v3 = this.newLocalOfType(AndroidPackageManagerInjector.PACKAGE_MANAGER_TYPE);
      this.invokeWithArgs(
         v3,
         AndroidPackageManagerInjector.PACKAGE_MANAGER_TYPE,
         "getInstalledPackages",
         new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.IntegerArgument(4160)}
      );
      this.throwException(LIST_TYPE);
      int v4 = this.newLocalOfType(LIST_TYPE);
      this.invokeWithArgs(v4, LIST_TYPE, "size", new BytecodeEmitter.ArgumentEmitter[0]);
      this.throwException(INTEGER_TYPE);
      this.invokeSpecial(INTEGER_TYPE, GET_MAC_ADDRESS_METHOD);
      int v5 = this.newLocalOfType(Type.INT_TYPE);
      this.invokeWithArgs(-1, PATTERN_TYPE, "compile", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.StringArgument("\\w{1,}\\.\\w{1,}")});
      this.throwException(PATTERN_TYPE);
      int v6 = this.newLocalOfType(PATTERN_TYPE);
      this.invokeWithArgs(
         -1,
         PATTERN_TYPE,
         "compile",
         new BytecodeEmitter.ArgumentEmitter[]{
            new BytecodeEmitter.StringArgument("(CN=Android, OU=Android, O=Google Inc\\., L=Mountain View, ST=California, C=US|CN=\\w{5,10})")
         }
      );
      this.throwException(PATTERN_TYPE);
      int v7 = this.newLocalOfType(PATTERN_TYPE);
      this.invokeWithArgs(-1, PATTERN_TYPE, "compile", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.StringArgument("(?!com\\.|net\\.|org\\.)[a-z.]{5,19}")});
      this.throwException(PATTERN_TYPE);
      int v8 = this.newLocalOfType(PATTERN_TYPE);
      var v9 = CounterIncrementEmitter.newWithGivenCounter(0, v5, this.getMethodVisitor());
      this.visitVariableLoad(v4, v9.getCounterLocal(), AndroidPackageManagerInjector.PACKAGE_INFO_TYPE);
      int v10 = this.newLocal(AndroidPackageManagerInjector.PACKAGE_INFO_TYPE);
      this.invokeStaticNamed(AndroidPackageManagerInjector.PACKAGE_INFO_TYPE, "packageName", STRING_TYPE);
      final int v11 = this.newLocalOfType(STRING_TYPE);
      this.pushStringWithArgs("Magisk: checking packageInfo.packageName: %s", new Integer[]{v11});
      var v12 = this.newLabelRef();
      this.invokeWithArgs(v11, STRING_TYPE, "length", new BytecodeEmitter.ArgumentEmitter[0]);
      this.throwException(INTEGER_TYPE);
      this.invokeSpecial(INTEGER_TYPE, GET_MAC_ADDRESS_METHOD);
      this.pushInt(20);
      this.visitInsn(154, v12);
      this.invokeWithArgs(v11, STRING_TYPE, "startsWith", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.StringArgument("com.")});
      this.throwException(BOOLEAN_TYPE);
      this.invokeSpecial(BOOLEAN_TYPE, ANDROID_NETWORK_INFO_TYPE);
      this.visitLineNumber(153, v9.getEndLabel());
      this.invokeWithArgs(v11, STRING_TYPE, "startsWith", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.StringArgument("com.STRING_TYPEndroid.cts.")});
      this.throwException(BOOLEAN_TYPE);
      this.invokeSpecial(BOOLEAN_TYPE, ANDROID_NETWORK_INFO_TYPE);
      this.visitLineNumber(154, v9.getEndLabel());
      var v13 = this.newLabelRef();
      this.visitJump(v13);
      this.markLabel(v12);
      this.pushStringWithArgs("Magisk: checking(new) packageInfo.packageName: %s", new Integer[]{v11});
      this.invokeWithArgs(v8, PATTERN_TYPE, "matcher", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.ClassConstantArgument(new ClassName(CHAR_SEQUENCE_TYPE)) {
         @Override
         public void run() {
            CertificateCheckMethodBuilder.this.getLocalType(v11, BytecodeEmitter.STRING_TYPE);
         }
      }});
      this.throwException(MATCHER_TYPE);
      this.invokeSpecial(MATCHER_TYPE, MATCHES_METHOD);
      this.visitLabel(v9.getEndLabel());
      this.markLabel(v13);
      this.getLocalType(v10, AndroidPackageManagerInjector.PACKAGE_INFO_TYPE);
      this.invokeStaticNamed(AndroidPackageManagerInjector.PACKAGE_INFO_TYPE, "applicationInfo", AndroidPackageManagerInjector.APPLICATION_INFO_TYPE);
      this.invokeStaticNamed(AndroidPackageManagerInjector.APPLICATION_INFO_TYPE, "className", STRING_TYPE);
      this.instanceOf(STRING_TYPE);
      this.setLocalType(v11, STRING_TYPE);
      this.pushStringWithArgs("Magisk: checking applicationInfo.className: %s", new Integer[]{v11});
      this.visitJumpInsn(v9.getEndLabel());
      this.getLocalType(v11, STRING_TYPE);
      this.ldcString("com.topjohnwu.magisk.MagiskManager");
      this.invokeSpecial(STRING_TYPE, GET_SDK_INT_FIELD);
      this.recordLabel(AbstractCheckAdapter.Polarity.POSITIVE, v1, CertificateCheckMethodBuilder.SdkLevel.ANDROID_8);
      this.invokeWithArgs(v6, PATTERN_TYPE, "matcher", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.ClassConstantArgument(new ClassName(CHAR_SEQUENCE_TYPE)) {
         @Override
         public void run() {
            CertificateCheckMethodBuilder.this.getLocalType(v11, BytecodeEmitter.STRING_TYPE);
         }
      }});
      this.throwException(MATCHER_TYPE);
      this.invokeSpecial(MATCHER_TYPE, MATCHES_METHOD);
      this.visitLabel(v9.getEndLabel());
      this.getLocalType(v10, AndroidPackageManagerInjector.PACKAGE_INFO_TYPE);
      this.invokeStaticNamed(AndroidPackageManagerInjector.PACKAGE_INFO_TYPE, "firstInstallTime", Type.LONG_TYPE);
      if (logMode.isEnabled()) {
         this.getMethodVisitor().pushStackFrame(Type.LONG_TYPE);
         int v14 = this.getMaxLocals();
         this.pushStringWithArgs("Magisk: found app install: %s", new Integer[]{v14});
      }

      this.setStaticFlag(false);
      int var37 = this.newLocalOfType(Type.BOOLEAN_TYPE);
      var v15 = this.newLabelRef();
      this.getLocalType(v10, AndroidPackageManagerInjector.PACKAGE_INFO_TYPE);
      this.invokeStaticNamed(AndroidPackageManagerInjector.PACKAGE_INFO_TYPE, "requestedPermissions", STRING_ARRAY_TYPE);
      int v16 = this.newLocal(STRING_ARRAY_TYPE);
      this.visitJumpInsn(v15);
      this.getLocalType(v16, STRING_ARRAY_TYPE);
      this.returnVoid();
      int v17 = this.newLocalOfType(Type.INT_TYPE);
      var v18 = CounterIncrementEmitter.newWithGivenCounter(0, v17, this.getMethodVisitor());
      this.visitLocalVariableRange(v16, v18.getCounterLocal(), STRING_ARRAY_TYPE, STRING_TYPE);
      int v19 = this.newLocalOfType(STRING_TYPE);
      this.pushStringWithArgs("Magisk: checking permission %s", new Integer[]{v19});
      this.invokeWithArgs(v19, STRING_TYPE, "equals", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.ClassConstantArgument(new ClassName(OBJECT_TYPE)) {
         @Override
         public void run() {
            CertificateCheckMethodBuilder.this.ldcString(CertificateCheckMethodBuilder.INSTALL_PACKAGES_PERMISSION);
         }
      }});
      this.throwException(BOOLEAN_TYPE);
      this.invokeSpecial(BOOLEAN_TYPE, ANDROID_NETWORK_INFO_TYPE);
      this.visitLabel(v18.getEndLabel());
      this.setStaticFlag(true);
      this.setLocalType(var37, Type.BOOLEAN_TYPE);
      if (logMode.isEnabled()) {
         this.getLocalType(var37, Type.BOOLEAN_TYPE);
         int v20 = this.getNextLocal();
         this.pushStringWithArgs("Magisk: found permission: %s", new Integer[]{v20});
      }

      this.visitJump(v15);
      v18.emitIncrement();
      this.markLabel(v15);
      v19 = this.newLocalOfType(Type.LONG_TYPE);
      this.invokeWithArgs(-1, CERTIFICATE_FACTORY_TYPE, "getInstance", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.StringArgument("X509")});
      this.throwException(CERTIFICATE_FACTORY_TYPE);
      int var39 = this.newLocalOfType(CERTIFICATE_FACTORY_TYPE);
      this.getLocalType(v10, AndroidPackageManagerInjector.PACKAGE_INFO_TYPE);
      this.invokeStaticNamed(AndroidPackageManagerInjector.PACKAGE_INFO_TYPE, "signatures", ANDROID_PACKAGE_MANAGER_TYPE);
      int v21 = this.newLocal(ANDROID_PACKAGE_MANAGER_TYPE);
      this.returnVoid();
      int v22 = this.newLocalOfType(Type.INT_TYPE);
      var v23 = CounterIncrementEmitter.newWithGivenCounter(0, v22, this.getMethodVisitor());
      this.visitLocalVariableRange(v21, v23.getCounterLocal(), ANDROID_PACKAGE_MANAGER_TYPE, ANDROID_SIGNATURE_TYPE);
      this.invokeSpecial(ANDROID_SIGNATURE_TYPE, TO_CHARS_STRING_METHOD);
      int v24 = this.newLocalOfType(STRING_TYPE);
      this.pushStringWithArgs("Magisk: checking signature %s", new Integer[]{v24});
      this.invokeWithArgs(v24, STRING_TYPE, "equals", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.ClassConstantArgument(new ClassName(OBJECT_TYPE)) {
         @Override
         public void run() {
            CertificateCheckMethodBuilder.this.ldcString(CertificateCheckMethodBuilder.DEBUG_CERTIFICATE_PEM);
         }
      }});
      this.throwException(BOOLEAN_TYPE);
      this.invokeSpecial(BOOLEAN_TYPE, ANDROID_NETWORK_INFO_TYPE);
      this.recordLabel(AbstractCheckAdapter.Polarity.POSITIVE, v1, CertificateCheckMethodBuilder.SdkLevel.ANDROID_8);
      this.getLocalType(var37, Type.BOOLEAN_TYPE);
      this.visitLabel(v23.getEndLabel());
      this.visitLocalVariableRange(v21, v23.getCounterLocal(), ANDROID_PACKAGE_MANAGER_TYPE, ANDROID_SIGNATURE_TYPE);
      int v25 = this.newLocalOfType(ANDROID_SIGNATURE_TYPE);
      this.invokeWithArgs(v25, ANDROID_SIGNATURE_TYPE, "toByteArray", new BytecodeEmitter.ArgumentEmitter[0]);
      this.throwException(BYTE_ARRAY_TYPE);
      this.pushDefaultValue(BYTE_ARRAY_INPUT_STREAM_TYPE);
      final int v26 = this.newLocal(BYTE_ARRAY_INPUT_STREAM_TYPE);
      this.pushPair(BYTE_ARRAY_TYPE, BYTE_ARRAY_INPUT_STREAM_TYPE);
      this.invokeStatic(BYTE_ARRAY_INPUT_STREAM_TYPE, BYTE_ARRAY_CONSTRUCTOR);
      this.invokeWithArgs(var39, CERTIFICATE_FACTORY_TYPE, "generateCertificate", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.TypeArgument(INPUT_STREAM_TYPE) {
         @Override
         public void run() {
            CertificateCheckMethodBuilder.this.getLocalType(v26, BytecodeEmitter.INPUT_STREAM_TYPE);
         }
      }});
      this.throwException(X509_CERTIFICATE_TYPE);
      int v27 = this.newLocalOfType(X509_CERTIFICATE_TYPE);
      this.invokeWithArgs(v27, X509_CERTIFICATE_TYPE, "getNotBefore", new BytecodeEmitter.ArgumentEmitter[0]);
      this.throwException(DATE_TYPE);
      int v28 = this.newLocalOfType(DATE_TYPE);
      this.invokeWithArgs(v27, X509_CERTIFICATE_TYPE, "getNotAfter", new BytecodeEmitter.ArgumentEmitter[0]);
      this.throwException(DATE_TYPE);
      int v29 = this.newLocalOfType(DATE_TYPE);
      this.invokeWithArgs(v27, X509_CERTIFICATE_TYPE, "getSubjectDN", new BytecodeEmitter.ArgumentEmitter[0]);
      this.throwException(PRINCIPAL_TYPE);
      int v30 = this.newLocalOfType(PRINCIPAL_TYPE);
      this.invokeWithArgs(v30, PRINCIPAL_TYPE, "toString", new BytecodeEmitter.ArgumentEmitter[0]);
      this.throwException(STRING_TYPE);
      final int v31 = this.newLocalOfType(STRING_TYPE);
      this.pushStringWithArgs("Magisk: found distinguishedName: %s", new Integer[]{v31});
      var v32 = this.newLabelRef();
      var v33 = this.newLabelRef();
      this.invokeWithArgs(v28, DATE_TYPE, "getTime", new BytecodeEmitter.ArgumentEmitter[0]);
      this.throwException(LONG_TYPE);
      this.invokeSpecial(LONG_TYPE, ANDROID_WIFI_MANAGER_TYPE);
      int v34 = this.newLocalOfType(Type.LONG_TYPE);
      this.getLocalType(v34, Type.LONG_TYPE);
      this.getLocalType(v19, Type.LONG_TYPE);
      this.visitTypeInsn(Type.LONG_TYPE, 156, v32);
      this.getLocalType(v34, Type.LONG_TYPE);
      this.getLocalType(v19, Type.LONG_TYPE);
      this.pushPair(Type.LONG_TYPE, Type.LONG_TYPE);
      this.storeLocal(100, Type.LONG_TYPE);
      if (logMode.isEnabled()) {
         this.getMethodVisitor().pushStackFrame(Type.LONG_TYPE);
         int v35 = this.getMaxLocals();
         this.pushStringWithArgs("Magisk: found cert start difference: %s", new Integer[]{v35});
      }

      this.pushLong(30000L);
      this.visitTypeInsn(Type.LONG_TYPE, 156, v32);
      this.visitJump(v33);
      this.markLabel(v32);
      this.invokeWithArgs(-1, CALENDAR_TYPE, "getInstance", new BytecodeEmitter.ArgumentEmitter[0]);
      this.throwException(CALENDAR_TYPE);
      int var40 = this.newLocalOfType(CALENDAR_TYPE);
      this.invokeWithArgs(var40, CALENDAR_TYPE, "setTimeInMillis", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.FloatArgument(v19)});
      this.checkCastStrict(OBJECT_TYPE);
      this.invokeWithArgs(var40, CALENDAR_TYPE, "add", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.IntegerArgument(2), new BytecodeEmitter.IntegerArgument(-3)});
      this.checkCastStrict(OBJECT_TYPE);
      this.invokeWithArgs(var40, CALENDAR_TYPE, "add", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.IntegerArgument(1), new BytecodeEmitter.IntegerArgument(30)});
      this.checkCastStrict(OBJECT_TYPE);
      this.invokeWithArgs(var40, CALENDAR_TYPE, "getTimeInMillis", new BytecodeEmitter.ArgumentEmitter[0]);
      this.throwException(LONG_TYPE);
      this.invokeSpecial(LONG_TYPE, ANDROID_WIFI_MANAGER_TYPE);
      this.invokeWithArgs(v29, DATE_TYPE, "getTime", new BytecodeEmitter.ArgumentEmitter[0]);
      this.throwException(LONG_TYPE);
      this.invokeSpecial(LONG_TYPE, ANDROID_WIFI_MANAGER_TYPE);
      this.storeLocal(100, Type.LONG_TYPE);
      if (logMode.isEnabled()) {
         this.getMethodVisitor().pushStackFrame(Type.LONG_TYPE);
         int v36 = this.getMaxLocals();
         this.pushStringWithArgs("Magisk: found cert end difference: %s", new Integer[]{v36});
      }

      int var41 = this.newLocalOfType(Type.LONG_TYPE);
      this.invokeWithArgs(-1, MATH_TYPE, "abs", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.FloatArgument(var41)});
      this.throwException(LONG_TYPE);
      this.invokeSpecial(LONG_TYPE, ANDROID_WIFI_MANAGER_TYPE);
      this.pushLong(30000L);
      this.visitTypeInsn(Type.LONG_TYPE, 156, v23.getEndLabel());
      this.markLabel(v33);
      this.pushStringWithArgs("Checking Common Name: %s", new Integer[]{v31});
      this.invokeWithArgs(v7, PATTERN_TYPE, "matcher", new BytecodeEmitter.ArgumentEmitter[]{new BytecodeEmitter.ClassConstantArgument(new ClassName(CHAR_SEQUENCE_TYPE)) {
         @Override
         public void run() {
            CertificateCheckMethodBuilder.this.getLocalType(v31, BytecodeEmitter.STRING_TYPE);
         }
      }});
      this.throwException(MATCHER_TYPE);
      this.invokeSpecial(MATCHER_TYPE, MATCHES_METHOD);
      this.recordLabel(AbstractCheckAdapter.Polarity.POSITIVE, v1, CertificateCheckMethodBuilder.SdkLevel.ANDROID_8);
      v23.emitIncrement();
      v9.emitIncrement();
      this.visitJump(v1);
      v2.endTryCatch(new AbstractCheckAdapter.TimerCallback());
      this.markLabel(v1);
   }

    private final void emitMethodCall(AbstractCheckAdapter.Polarity param1, Label param2, SdkLevel param3) {
        this.pushDefaultValue(FILE_TYPE);
        int v4 = this.newLocal(FILE_TYPE);
        this.pushPair(STRING_TYPE, FILE_TYPE);
        this.invokeStatic(FILE_TYPE, STRING_CONSTRUCTOR);
        this.invokeWithArgs(v4, FILE_TYPE, "exists", new BytecodeEmitter.ArgumentEmitter[0]);
        this.throwException(BOOLEAN_TYPE);
        if (logMode != AbstractCheckAdapter.LogMode.OFF) {
            int v5 = this.newLocal(BOOLEAN_TYPE);
            this.pushStringWithArgs("FILE:%s FOUND:%s", new Integer[]{v4, v5});
        }
        this.invokeSpecial(BOOLEAN_TYPE, ANDROID_LOG_I_METHOD);
        this.recordLabel(param1, param2, param3);
    }

    private final void reset() {
        if (this.checkEnabled) {
            return;
        }
        this.checkEnabled = true;
        AndroidSdkConfig v1 = new AndroidSdkConfig(this.getClassPool());
        int v2 = v1.getTargetSdkApi();
        if (v2 != -1 && v2 < 30) {
            return;
        }
        File v3 = v1.getManifestFile();
        if (v3 == null) {
            return;
        }
        try {
            SAXParser v4 = SAXParserFactory.newInstance().newSAXParser();
            final MutableBoolean v5 = new MutableBoolean(true);
            v4.parse(v3, new DefaultHandler(){

                @Override
                public void startElement(String param1, String param2, String param3, Attributes param4) {
                    if (param3.equals("uses-permission")) {
                        int v52 = param4.getLength();
                        int v6 = 0;
                        boolean bl = true;
                        while (true) {
                            if (!bl || (bl = false) || !true) {
                                ++v6;
                            }
                            if (v6 >= v52) break;
                            String v7 = param4.getValue(v6);
                            if (StringUtils.isNumeric(v7) || !v7.contains("QUERY_ALL_PACKAGES")) continue;
                            v5.reset();
                        }
                    }
                }
            });
            if (!v5.booleanValue()) return;
            LogDispatcher.getInstance().addListener(new UnsupportedFormatException("Please add the QUERY_ALL_PACKAGES permission to improve root detection."));
            return;
        }
        catch (IOException | ParserConfigurationException | SAXException v4) {
            LogDispatcher.getInstance().addListener(new UnsupportedFormatException(String.format("Issue parsing AndroidManifest.xml: %s", v4.getMessage())));
        }
    }

    @Override
    public String getCheckName() {
        return "root check";
    }

    public static enum SdkLevel implements EdgeWeight
    {
        UNKNOWN(100),
        ANDROID_4(100),
        ANDROID_5(100),
        ANDROID_6(100),
        ANDROID_7(100),
        ANDROID_8(100);

        private final double versionCode;

        private SdkLevel(int param3) {
            this.versionCode = SignificanceRounder.roundToSignificance(param3, this.ordinal());
        }

        @Override
        public double getWeight() {
            return this.versionCode;
        }
    }
}
