package com.preemptive.dasho;

import com.preemptive.dasho.AbstractCheckAdapter;
import com.preemptive.dasho.ClassAccessRecord;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.DashoCommandRuntime;
import com.preemptive.dasho.FeatureSettings;
import com.preemptive.dasho.InstrumentationGeneratorAdapter;
import com.preemptive.dasho.MemberSignature;
import com.preemptive.dasho.NameCallback;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.ShelfLifeTarget;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.Reader;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.Method;

public abstract class BytecodeEmitter
implements NameCallback {
    public static final Type CLASS_TYPE = Type.getTypeFromClass(Class.class);
    public static final Type OBJECT_TYPE = Type.getTypeFromClass(Object.class);
    public static final Type STRING_TYPE = Type.getTypeFromClass(String.class);
    public static final Type THROWABLE_TYPE = Type.getTypeFromClass(Throwable.class);
    public static final Type THREAD_TYPE = Type.getTypeFromClass(Thread.class);
    public static final Type INTEGER_TYPE = Type.getTypeFromClass(Integer.class);
    public static final Type BOOLEAN_TYPE = Type.getTypeFromClass(Boolean.class);
    public static final Type LONG_TYPE = Type.getTypeFromClass(Long.class);
    public static final Type BYTE_ARRAY_TYPE = Type.getTypeFromClass(byte[].class);
    public static final Type SYSTEM_TYPE = Type.getTypeFromClass(System.class);
    public static final Type CHAR_SEQUENCE_TYPE = Type.getTypeFromClass(CharSequence.class);
    public static final Type EXCEPTION_TYPE = Type.getTypeFromClass(Exception.class);
    public static final Type CALENDAR_TYPE = Type.getTypeFromClass(Calendar.class);
    public static final Type MATH_TYPE = Type.getTypeFromClass(Math.class);
    public static final Method GET_BYTES_METHOD = Method.getMethod("byte[] getBytes()");
    public static final Type CONSTRUCTOR_TYPE = Type.getTypeFromClass(Constructor.class);
    public static final Type ARRAY_TYPE = Type.getTypeFromClass(Array.class);
    public static final Type LIST_TYPE = Type.getTypeFromClass(List.class);
    public static final Type MAP_TYPE = Type.getTypeFromClass(Map.class);
    public static final Type HASH_SET_TYPE = Type.getTypeFromClass(HashSet.class);
    public static final Type ITERATOR_TYPE = Type.getTypeFromClass(Iterator.class);
    public static final Type DATE_TYPE = Type.getTypeFromClass(Date.class);
    public static final Type PATTERN_TYPE = Type.getTypeFromClass(Pattern.class);
    public static final Type MATCHER_TYPE = Type.getTypeFromClass(Matcher.class);
    public static final Type FILE_TYPE = Type.getTypeFromClass(File.class);
    public static final Type PRINT_STREAM_TYPE = Type.getTypeFromClass(PrintStream.class);
    public static final Type INPUT_STREAM_TYPE = Type.getTypeFromClass(InputStream.class);
    public static final Type BYTE_ARRAY_INPUT_STREAM_TYPE = Type.getTypeFromClass(ByteArrayInputStream.class);
    public static final Type FILE_INPUT_STREAM_TYPE = Type.getTypeFromClass(FileInputStream.class);
    public static final Type INPUT_STREAM_TYPE_ALT = Type.getTypeFromClass(InputStream.class);
    public static final Type INPUT_STREAM_READER_TYPE = Type.getTypeFromClass(InputStreamReader.class);
    public static final Type BUFFERED_READER_TYPE = Type.getTypeFromClass(BufferedReader.class);
    public static final Type READER_TYPE = Type.getTypeFromClass(Reader.class);
    public static final Type[] NO_ARG_TYPES = new Type[0];
    public static final Type[] STRING_ARG_TYPES = new Type[]{STRING_TYPE};
    public static final Type[] VOID_ARG_TYPES = new Type[]{Type.LONG_TYPE};
    public static final Type[] OBJECT_ARG_TYPES = new Type[]{OBJECT_TYPE};
    public static final Method DEFAULT_CONSTRUCTOR = new Method("<init>", Type.VOID_TYPE, NO_ARG_TYPES);
    public static final Method STRING_CONSTRUCTOR = new Method("<init>", Type.VOID_TYPE, STRING_ARG_TYPES);
    public static final Method BYTE_ARRAY_CONSTRUCTOR = new Method("<init>", Type.VOID_TYPE, new Type[]{BYTE_ARRAY_TYPE});
    public static final Type STRING_ARRAY_TYPE = Type.getType("[Ljava/lang/String;");
    public static final Method SPLIT_METHOD = new Method("split", STRING_ARRAY_TYPE, STRING_ARG_TYPES);
    public static final Method SPLIT_WITH_LIMIT_METHOD = new Method("split", STRING_ARRAY_TYPE, new Type[]{CHAR_SEQUENCE_TYPE, Type.INT_TYPE});
    public static final Method TO_LOWER_CASE_METHOD = new Method("toLowerCase", STRING_TYPE, NO_ARG_TYPES);
    public static final Method CONTAINS_METHOD = new Method("contains", Type.BOOLEAN_TYPE, new Type[]{CHAR_SEQUENCE_TYPE});
    public static final Method CURRENT_TIME_MILLIS_METHOD = new Method("currentTimeMillis", Type.LONG_TYPE, NO_ARG_TYPES);
    public static final Method READ_LINE_METHOD = new Method("readLine", STRING_TYPE, NO_ARG_TYPES);
    public static final Method GET_CLASS_METHOD = new Method("getClass", CLASS_TYPE, NO_ARG_TYPES);
    public static final Method COMPILE_METHOD = new Method("compile", PATTERN_TYPE, STRING_ARG_TYPES);
    public static final Method MATCHER_METHOD = new Method("matcher", MATCHER_TYPE, new Type[]{CHAR_SEQUENCE_TYPE});
    public static final Method MATCHES_METHOD = new Method("matches", Type.BOOLEAN_TYPE, NO_ARG_TYPES);
    public static final Method MATCHES_WITH_ARG_METHOD = new Method("matches", Type.BOOLEAN_TYPE, STRING_ARG_TYPES);
    public static final Method ADD_METHOD = new Method("add", Type.BOOLEAN_TYPE, OBJECT_ARG_TYPES);
    public static final Method SIZE_METHOD = new Method("size", Type.INT_TYPE, NO_ARG_TYPES);
    public static final Method ITERATOR_METHOD = new Method("iterator", ITERATOR_TYPE, NO_ARG_TYPES);
    public static final Method HAS_NEXT_METHOD = new Method("hasNext", Type.BOOLEAN_TYPE, NO_ARG_TYPES);
    public static final Method NEXT_METHOD = new Method("next", OBJECT_TYPE, NO_ARG_TYPES);
    public static final Method TO_STRING_METHOD = new Method("toString", STRING_TYPE, NO_ARG_TYPES);
    public static final Method GET_DECLARED_CONSTRUCTOR_METHOD = Method.getMethod("java.lang.reflect.Constructor getDeclaredConstructor(Class[])");
    public static final Method NEW_INSTANCE_METHOD = Method.getMethod("Object newInstance(Object[])");
    public static final Type ANDROID_CONTEXT_TYPE = new ClassName("android.content.Context").toAsmType();
    private static final Type ANDROID_LOG_TYPE = new ClassName("android.util.Log").toAsmType();
    public static final Method GET_APPLICATION_CONTEXT_METHOD = new Method("getApplicationContext", ANDROID_CONTEXT_TYPE, NO_ARG_TYPES);
    public static final Type ANDROID_SIGNATURE_TYPE;
    public static final Type ANDROID_PACKAGE_MANAGER_TYPE;
    private static final Method GET_PACKAGE_INFO_METHOD;
    public static final Type ANDROID_PACKAGE_INFO_TYPE;
    public static final Type ANDROID_SIGNATURES_TYPE;
    public static final Method GET_SIGNATURES_METHOD;
    private static final Type ANDROID_SIGNATURE_ARRAY_TYPE;
    public static final Type ANDROID_ACTIVITY_TYPE;
    public static final Method GET_PACKAGE_NAME_METHOD;
    public static final Method ANDROID_TELEPHONY_MANAGER_TYPE;
    public static final Method GET_DEVICE_ID_METHOD;
    public static final Method ANDROID_BUILD_TYPE;
    public static final Method GET_SERIAL_METHOD;
    private static final Type[] NO_ARG_TYPES_FOR_STATIC;
    public static final Method ANDROID_LOG_D_METHOD;
    public static final Method ANDROID_LOG_I_METHOD;
    private static final Method ANDROID_BUILD_VERSION_TYPE;
    public static final Method GET_SDK_INT_FIELD;
    public static final Method ANDROID_ID_TYPE;
    public static final Method GET_ANDROID_ID_METHOD;
    private static final Method ANDROID_WIFI_INFO_TYPE;
    private static final Method GET_SYSTEM_SERVICE_METHOD;
    private static final Method GET_CONNECTION_INFO_METHOD;
    public static final Method ANDROID_NETWORK_INFO_TYPE;
    public static final Method GET_MAC_ADDRESS_METHOD;
    public static final Method ANDROID_WIFI_MANAGER_TYPE;
    public static final Method ANDROID_SETTINGS_TYPE;
    public static final Method ANDROID_SETTINGS_SECURE_TYPE;
    private static final Map<String, String> STRING_REPLACEMENTS;
    public static final String ANDROID_LIBRARY_NAME;
    public static final String DASHO_TAG;
    public static final String LOG_TAG_PREFIX;
    public final String stringEncryptionClassName;
    public final boolean androidContextAvailable;
    private InstrumentationGeneratorAdapter methodVisitor;
    private static final Set<Type> supportedTypes;

    public BytecodeEmitter(String param1) {
        this(param1, false);
    }

    public BytecodeEmitter(String param1, boolean param2) {
        this.stringEncryptionClassName = param1;
        this.androidContextAvailable = param2;
    }

    public void pushStringWithArgs(String param1, Integer ... param2) {
        if (AbstractCheckAdapter.logMode == AbstractCheckAdapter.LogMode.OFF) {
            return;
        }
        if (AbstractCheckAdapter.logMode != AbstractCheckAdapter.LogMode.PRINTLN) {
            this.ldcString("DashO");
            this.pushStringTokens(param1, param2);
            this.invokeDynamic(ANDROID_LOG_TYPE, GET_PACKAGE_INFO_METHOD);
            this.logDashOMessage();
            return;
        }
        this.pushStringLiteral(param1, param2);
    }

    public void pushStringLiteral(String param1, Integer ... param2) {
        this.getField(SYSTEM_TYPE, "out", PRINT_STREAM_TYPE);
        this.pushStringTokens(param1, param2);
        this.invokeSpecial(PRINT_STREAM_TYPE, ANDROID_WIFI_INFO_TYPE);
    }

    public final void pushThis() {
        this.invokeDynamic(SYSTEM_TYPE, CURRENT_TIME_MILLIS_METHOD);
    }

    public void pushStringTokens(String param1, Integer ... param2) {
        this.emitConstructor(param1);
        this.visitIntInsn(OBJECT_TYPE, param2.length);
        for (int v3 = 0; v3 < param2.length; ++v3) {
            this.visitInsnRaw();
            this.pushInt(v3);
            Integer v4 = param2[v3];
            Type v5 = this.freeLocal(v4);
            this.getLocalType(v4, v5);
            this.getStatic(v5);
            this.logDebug(OBJECT_TYPE);
        }
        this.invokeDynamic(STRING_TYPE, ANDROID_BUILD_VERSION_TYPE);
    }

    public void visitLocalVariableRange(int param1, int param2, Type param3, Type param4) {
        this.getLocalType(param1, param3);
        this.getLocalType(param2, Type.INT_TYPE);
        this.returnValue(param4);
    }

    public void visitVariableLoad(int param1, int param2, Type param3) {
        this.getLocalType(param1, LIST_TYPE);
        this.getLocalType(param2, Type.INT_TYPE);
        this.invokeInterface(LIST_TYPE, GET_SERIAL_METHOD);
        this.throwException(param3);
    }

    public void applyRule(InstrumentationGeneratorAdapter param1) {
        this.methodVisitor = param1;
    }

    public InstrumentationGeneratorAdapter getMethodVisitor() {
        if (this.methodVisitor == null) {
            throw new NullPointerException();
        }
        return this.methodVisitor;
    }

    public final void emitSuperCall() {
        this.beginMethod(true);
    }

    public final void beginMethod(boolean param1) {
        if (param1) {
            this.methodVisitor.logWarning(this.stringEncryptionClassName);
        }
        if (this.androidContextAvailable && !this.getClassPool().isStringTableRandomized()) {
            this.visitVarInsnName("The 'Reflection Halts Build' setting is incompatible with some injected code.  To determine if reflection is being used in your app, temporarily disable injection and run DashO again.");
        }
        this.generateInjection();
    }

    public abstract void generateInjection();

    public final void visitLabelName(String param1) {
        this.methodVisitor.logInfo(param1);
    }

    @Override
    public final void visitVarInsnName(String param1) {
        this.methodVisitor.visitVarInsnName(param1);
    }

    public final void visitTryCatch(Exception param1) {
        this.methodVisitor.logException(param1);
    }

    public final FeatureSettings newLabelOffset() {
        return this.methodVisitor.getContext();
    }

    public final ProjectConfig getClassPool() {
        return this.methodVisitor.getProperty();
    }

    public final boolean isStaticContext() {
        if (this.getClassPool().getClassEntryFactory() != ShelfLifeTarget.ANDROID) return false;
        return true;
    }

    public final String getStringReplacement(String param1, String param2) {
        return this.methodVisitor.resolveProperty(param1, param2);
    }

    public final String putStringReplacement(String param1, String param2) {
        return this.methodVisitor.getPropertyValue(param1, param2);
    }

    public final String resolveString(String param1) {
        return this.methodVisitor.getPropertyName(param1);
    }

    public final boolean hasReplacement(String param1) {
        return this.methodVisitor.hasProperty(param1);
    }

    public final String decryptString(String param1) {
        return this.methodVisitor.formatProperty(param1);
    }

    public final void visitFieldAccess(MemberSignature param1) {
        Method v62;
        Type v2 = this.methodVisitor.getOwnerType();
        boolean v3 = param1.isAbstract();
        Type v4 = param1.getReturnType();
        if (v4 == null) {
            v4 = v2;
            if (this.methodVisitor.isStaticMethod() && !v3) {
                v3 = true;
                this.visitVarInsnName("Expected " + v4.getClassName() + "." + param1.getName() + " to be static.");
            }
        } else {
            this.visitMethodCall(v2.getClassName(), param1);
        }
        String v5 = param1.getName();
        if (param1.isSynthetic()) {
            v62 = new Method(v5, param1.getType(), param1.getArgumentTypes());
            if (v3) {
                this.invokeDynamic(v4, v62);
                return;
            }
            this.dupValue();
            if (param1.getKind() != MemberSignature.MemberKind.GETTER) {
                this.pushPair(param1.getOwnerType(), v2);
            }
        } else {
            if (v3) {
                if (param1.getKind() == MemberSignature.MemberKind.GETTER) {
                    this.getField(v4, v5, param1.getOwnerType());
                    return;
                }
            } else {
                this.dupValue();
                if (param1.getKind() != MemberSignature.MemberKind.GETTER) {
                    this.pushPair(param1.getOwnerType(), v2);
                    this.invokeVirtualNamed(v2, v5, param1.getOwnerType());
                    return;
                }
                this.invokeStaticNamed(v2, v5, param1.getOwnerType());
                return;
            }
            this.putField(v4, v5, param1.getOwnerType());
            return;
        }
        if (!param1.isDeprecated()) {
            this.invokeSpecial(v2, v62);
            return;
        }
        this.invokeVirtual(v2, v62);
    }

    private final void visitMethodCall(String param1, MemberSignature param2) {
        ClassAccessRecord v3 = new ClassAccessRecord(new ClassName(param1), param2);
        DashoCommandRuntime.getEnabledExtensions().add(v3);
    }

    public final boolean isStatic() {
        return this.methodVisitor.isStaticMethod();
    }

    public final Type getReturnType() {
        return this.methodVisitor.getOwnerType();
    }

    public final MemberSignature newMethodInsn(String param1, MemberSignature.MemberKind param2, Type param3) {
        return this.methodVisitor.resolveMember(param1, param2, param3);
    }

    public final boolean isConstructor(MemberSignature param1) {
        return this.matchesMethod(param1, true);
    }

    public final boolean matchesMethod(MemberSignature param1, boolean param2) {
        return this.methodVisitor.isProtectedMember(param1, param2);
    }

    public final Type getMethodReturnType() {
        return this.methodVisitor.getFieldType();
    }

    public final void visitTypeConstant(Type param1) {
        this.methodVisitor.pushStackFrame(param1);
    }

    public final void popValue() {
        this.methodVisitor.popStackFrame();
    }

    public final void visitLineNumber(int param1, Label param2) {
        this.methodVisitor.visitJumpInsn(param1, param2);
    }

    public final void visitLabel(Label param1) {
        this.visitLineNumber(153, param1);
    }

    public final void visitJumpInsn(Label param1) {
        this.methodVisitor.ifNull(param1);
    }

    public final void visitLdcInsn(Label param1) {
        this.methodVisitor.ifNonNull(param1);
    }

    public final void visitInsn(int param1, Label param2) {
        this.methodVisitor.visitSwitchInsn(param1, param2);
    }

    public final void visitTypeInsn(Type param1, int param2, Label param3) {
        this.methodVisitor.visitMultiANewArrayInsn(param1, param2, param3);
    }

    public final void visitIincInsn(int param1, int param2) {
        this.methodVisitor.iinc(param1, param2);
    }

    public final int getLocalIndex(Type param1) {
        return this.methodVisitor.newLocal(param1);
    }

    public final void setLocalType(int param1, Type param2) {
        this.methodVisitor.storeArg(param1, param2);
    }

    public final void getLocalType(int param1, Type param2) {
        this.methodVisitor.loadArg(param1, param2);
    }

    public final Type freeLocal(int param1) {
        return this.methodVisitor.getLocalType(param1);
    }

    public int newLocal(Type param1) {
        this.instanceOf(param1);
        return this.newLocalOfType(param1);
    }

    public int newLocalOfType(Type param1) {
        int v2 = this.getLocalIndex(param1);
        this.setLocalType(v2, param1);
        return v2;
    }

    public int getNextLocal() {
        this.invokeDynamic(STRING_TYPE, GET_SYSTEM_SERVICE_METHOD);
        return this.newLocalOfType(STRING_TYPE);
    }

    public int getMaxLocals() {
        this.invokeDynamic(STRING_TYPE, GET_CONNECTION_INFO_METHOD);
        return this.newLocalOfType(STRING_TYPE);
    }

    public int pushDouble(double param1) {
        this.pushDoubleValue(param1);
        return this.newLocalOfType(Type.DOUBLE_TYPE);
    }

    public final void visitJump(Label param1) {
        this.methodVisitor.goTo(param1);
    }

    public final void markLabel(Label param1) {
        this.methodVisitor.mark(param1);
    }

    public final void visitTryCatchBlock(Label param1, Label param2, Label param3, String param4) {
        this.methodVisitor.catchException(param1, param2, param3, param4);
    }

    public final void visitNop() {
        this.methodVisitor.dup();
    }

    public void visitIntInsn(Type param1, int param2) {
        this.pushInt(param2);
        this.checkCast(param1);
    }

    public int emitMainMethod(String ... param1) {
        int v2;
        this.visitIntInsn(STRING_TYPE, param1.length);
        for (v2 = 0; v2 < param1.length; ++v2) {
            this.visitInsnRaw();
            this.pushInt(v2);
            this.emitConstructor(param1[v2]);
            this.logDebug(STRING_TYPE);
        }
        v2 = this.getLocalIndex(STRING_ARRAY_TYPE);
        this.setLocalType(v2, STRING_ARRAY_TYPE);
        return v2;
    }

    public final void checkCast(Type param1) {
        this.methodVisitor.box(param1);
    }

    public void addLocalVariable(int param1, Type param2, Type param3) {
        this.visitInsnRaw();
        this.pushInt(param1);
        this.pushType(param3);
        this.logDebug(param2);
    }

    public final void returnVoid() {
        this.methodVisitor.pop2();
    }

    public final void returnValue(Type param1) {
        this.methodVisitor.putField(param1);
    }

    public void logDebug(Type param1) {
        this.methodVisitor.checkCast(param1);
    }

    public final Label newLabelRef() {
        return this.methodVisitor.newLabel();
    }

    public void throwException(Type param1) {
        this.methodVisitor.pushType(param1);
    }

    public final void throwTop() {
        this.methodVisitor.cast(Type.LONG_TYPE, Type.INT_TYPE);
    }

    public final void monitorEnter() {
        this.methodVisitor.swap();
    }

    public final void monitorExit() {
        this.methodVisitor.pop();
    }

    public final void instanceOf(Type param1) {
        this.methodVisitor.newInstance(param1);
    }

    public final void visitInsnRaw() {
        this.methodVisitor.arrayLength();
    }

    public final void checkCastStrict(Type param1) {
        this.methodVisitor.instanceOf(param1);
    }

    public final void logDashOMessage() {
        this.methodVisitor.monitorEnter();
    }

    public void setLineNumber(int param1) {
        this.pushInt(param1);
        this.getStatic(Type.INT_TYPE);
    }

    public void getStatic(Type param1) {
        this.methodVisitor.boxType(param1);
    }

    public void putStatic(Type param1) {
        this.methodVisitor.unboxType(param1);
    }

    public void ldcString(String param1) {
        block1: {
            if (param1 != null && param1.length() >= 2) break block1;
            this.ldcStringUtf8(param1);
            return;
        }
        this.emitConstructor(param1);
    }

    public void ldcStringUtf8(String param1) {
        this.methodVisitor.pushString(param1);
    }

    public final void setStaticFlag(boolean param1) {
        this.methodVisitor.pushBoolean(param1);
    }

    public final void pushInt(int param1) {
        this.methodVisitor.pushInt(param1);
    }

    public final void pushLong(long param1) {
        this.methodVisitor.pushLong(param1);
    }

    public final void pushType(Type param1) {
        this.methodVisitor.pushType(param1);
    }

    public final void pushDoubleValue(double param1) {
        this.methodVisitor.pushDouble(param1);
    }

    public final void pushPair(Type param1, Type param2) {
        this.methodVisitor.ifCmp(param1, param2);
    }

    public final void dupValue() {
        this.methodVisitor.ifNonZero();
    }

    public final void pushDefaultValue(Type param1) {
        this.methodVisitor.pushConstant(param1);
    }

    public final void invokeStatic(Type param1, Method param2) {
        this.methodVisitor.invokeStatic(param1, param2);
    }

    public final void invokeVirtual(Type param1, Method param2) {
        this.methodVisitor.invokeVirtual(param1, param2);
    }

    public final void invokeSpecial(Type param1, Method param2) {
        this.methodVisitor.invokeInterface(param1, param2);
    }

    public final void invokeInterface(Type param1, Method param2) {
        this.methodVisitor.invokeSpecial(param1, param2);
    }

    public final void invokeDynamic(Type param1, Method param2) {
        this.methodVisitor.invokeConstructor(param1, param2);
    }

    public final void getField(Type param1, String param2, Type param3) {
        this.methodVisitor.getFieldInsn(param1, param2, param3);
    }

    public final void putField(Type param1, String param2, Type param3) {
        this.methodVisitor.putFieldInsn(param1, param2, param3);
    }

    public final void invokeStaticNamed(Type param1, String param2, Type param3) {
        this.methodVisitor.getStatic(param1, param2, param3);
    }

    public final void invokeVirtualNamed(Type param1, String param2, Type param3) {
        this.methodVisitor.putStatic(param1, param2, param3);
    }

    public final void storeLocal(int param1, Type param2) {
        this.methodVisitor.loadLocal(param1, param2);
    }

    public void invokeWithArgs(int param1, Type param2, String param3, ArgumentEmitter ... param4) {
        int v6;
        this.setClassName(param2.getClassName());
        this.invokeDynamic(CLASS_TYPE, GET_SIGNATURES_METHOD);
        int v5 = this.getLocalIndex(CLASS_TYPE);
        this.setLocalType(v5, CLASS_TYPE);
        this.getLocalType(v5, CLASS_TYPE);
        this.emitConstructor(param3);
        this.pushInt(param4.length);
        this.checkCast(CLASS_TYPE);
        for (v6 = 0; v6 < param4.length; ++v6) {
            this.visitInsnRaw();
            this.pushInt(v6);
            param4[v6].emitValue();
            this.logDebug(CLASS_TYPE);
        }
        this.invokeSpecial(CLASS_TYPE, GET_PACKAGE_NAME_METHOD);
        v6 = this.getLocalIndex(ANDROID_PACKAGE_INFO_TYPE);
        this.setLocalType(v6, ANDROID_PACKAGE_INFO_TYPE);
        this.getLocalType(v6, ANDROID_PACKAGE_INFO_TYPE);
        if (param1 > -1) {
            this.getLocalType(param1, OBJECT_TYPE);
        } else {
            this.ldcString(null);
        }
        this.pushInt(param4.length);
        this.checkCast(OBJECT_TYPE);
        int v7 = 0;
        while (true) {
            if (v7 >= param4.length) {
                this.invokeSpecial(ANDROID_PACKAGE_INFO_TYPE, ANDROID_LOG_D_METHOD);
                return;
            }
            this.visitInsnRaw();
            this.pushInt(v7);
            param4[v7].emitValue();
            this.logDebug(OBJECT_TYPE);
            ++v7;
        }
    }

    public void invokeWithEmitters(int param1, Type param2, Emitter ... param3) {
        this.setClassName(param2.getClassName());
        this.invokeDynamic(CLASS_TYPE, GET_SIGNATURES_METHOD);
        this.pushInt(param3.length);
        this.checkCast(CLASS_TYPE);
        this.visitInsnRaw();
        for (int v4 = 0; v4 < param3.length; ++v4) {
            this.pushInt(v4);
            param3[v4].emitValue();
            this.logDebug(CLASS_TYPE);
        }
        this.invokeSpecial(CLASS_TYPE, GET_DECLARED_CONSTRUCTOR_METHOD);
        this.setLocalType(param1, CONSTRUCTOR_TYPE);
    }

    public void emitArguments(int param1, int param2, ValueInitializer ... param3) {
        this.getLocalType(param2, CONSTRUCTOR_TYPE);
        this.pushInt(param3.length);
        this.checkCast(OBJECT_TYPE);
        this.visitInsnRaw();
        for (int v4 = 0; v4 < param3.length; ++v4) {
            this.pushInt(v4);
            param3[v4].run();
            this.logDebug(OBJECT_TYPE);
        }
        this.invokeSpecial(CONSTRUCTOR_TYPE, NEW_INSTANCE_METHOD);
        this.setLocalType(param1, OBJECT_TYPE);
    }

    public static void clearLabels() {
        STRING_REPLACEMENTS.clear();
    }

    public void setClassName(String param1) {
        if (STRING_REPLACEMENTS.containsKey(param1)) {
            param1 = STRING_REPLACEMENTS.get(param1);
        }
        this.emitConstructor(param1);
    }

    public void emitConstructor(String param1) {
        this.ldcStringUtf8(param1);
        DashoCommandRuntime.getTypeHierarchy().addExcludedName(this.methodVisitor.getDescriptor(), param1);
    }

    static {
        GET_PACKAGE_INFO_METHOD = new Method("d", Type.INT_TYPE, new Type[]{STRING_TYPE, STRING_TYPE});
        ClassName v0 = new ClassName("android.content.pm.Signature");
        ANDROID_SIGNATURE_TYPE = v0.toAsmType();
        ANDROID_PACKAGE_MANAGER_TYPE = v0.toArrayAsmType();
        ANDROID_PACKAGE_INFO_TYPE = Type.getTypeFromClass(java.lang.reflect.Method.class);
        ANDROID_SIGNATURES_TYPE = Type.getTypeFromClass(Field.class);
        GET_SIGNATURES_METHOD = new Method("forName", CLASS_TYPE, STRING_ARG_TYPES);
        ANDROID_SIGNATURE_ARRAY_TYPE = Type.getTypeFromClass(Class[].class);
        ANDROID_ACTIVITY_TYPE = Type.getTypeFromClass(Object[].class);
        GET_PACKAGE_NAME_METHOD = new Method("getMethod", ANDROID_PACKAGE_INFO_TYPE, new Type[]{STRING_TYPE, ANDROID_SIGNATURE_ARRAY_TYPE});
        ANDROID_TELEPHONY_MANAGER_TYPE = new Method("getField", ANDROID_SIGNATURES_TYPE, STRING_ARG_TYPES);
        GET_DEVICE_ID_METHOD = new Method("get", OBJECT_TYPE, OBJECT_ARG_TYPES);
        ANDROID_BUILD_TYPE = new Method("getInt", Type.INT_TYPE, OBJECT_ARG_TYPES);
        GET_SERIAL_METHOD = new Method("get", OBJECT_TYPE, new Type[]{Type.INT_TYPE});
        NO_ARG_TYPES_FOR_STATIC = new Type[]{OBJECT_TYPE, ANDROID_ACTIVITY_TYPE};
        ANDROID_LOG_D_METHOD = new Method("invoke", OBJECT_TYPE, NO_ARG_TYPES_FOR_STATIC);
        ANDROID_LOG_I_METHOD = new Method("booleanValue", Type.BOOLEAN_TYPE, NO_ARG_TYPES);
        ANDROID_BUILD_VERSION_TYPE = new Method("format", STRING_TYPE, new Type[]{STRING_TYPE, ANDROID_ACTIVITY_TYPE});
        GET_SDK_INT_FIELD = new Method("equals", Type.BOOLEAN_TYPE, OBJECT_ARG_TYPES);
        ANDROID_ID_TYPE = new Method("equalsIgnoreCase", Type.BOOLEAN_TYPE, STRING_ARG_TYPES);
        GET_ANDROID_ID_METHOD = new Method("startsWith", Type.BOOLEAN_TYPE, STRING_ARG_TYPES);
        ANDROID_WIFI_INFO_TYPE = new Method("println", Type.VOID_TYPE, STRING_ARG_TYPES);
        GET_SYSTEM_SERVICE_METHOD = new Method("valueOf", STRING_TYPE, new Type[]{Type.BOOLEAN_TYPE});
        GET_CONNECTION_INFO_METHOD = new Method("valueOf", STRING_TYPE, new Type[]{Type.LONG_TYPE});
        ANDROID_NETWORK_INFO_TYPE = Method.getMethod("boolean booleanValue()");
        GET_MAC_ADDRESS_METHOD = Method.getMethod("int intValue()");
        ANDROID_WIFI_MANAGER_TYPE = Method.getMethod("long longValue()");
        ANDROID_SETTINGS_TYPE = Method.getMethod("Long valueOf(long)");
        ANDROID_SETTINGS_SECURE_TYPE = Method.getMethod("Integer valueOf(int)");
        STRING_REPLACEMENTS = new HashMap<String, String>();
        ANDROID_LIBRARY_NAME = "Unable to process %s.";
        DASHO_TAG = "%s value \"%s\" is not valid.";
        LOG_TAG_PREFIX = "%s can only be used on Android.";
        supportedTypes = new HashSet<Type>(Arrays.asList(OBJECT_TYPE, STRING_TYPE, CHAR_SEQUENCE_TYPE));
    }

    protected class LocalVariableInitializer
    implements ValueInitializer {
        private final int slotIndex;
        private final Type valueType;

        public LocalVariableInitializer(int param2, Type param3) {
            this.slotIndex = param2;
            this.valueType = param3;
        }

        public void run() {
            BytecodeEmitter.this.getLocalType(this.slotIndex, this.valueType);
        }
    }

    protected abstract class ClassConstantArgument
    extends ClassLoaderArgument
    implements ArgumentEmitter {
        public ClassConstantArgument(ClassName param2) {
            super(param2);
        }
    }

    protected class ClassLoaderArgument
    implements Emitter {
        private final ClassName classReference;

        public ClassLoaderArgument(ClassName param2) {
            this.classReference = param2;
        }

        public ClassLoaderArgument(Type param2) {
            this.classReference = new ClassName(param2);
        }

        @Override
        public void emitValue() {
            BytecodeEmitter.this.emitConstructor(this.classReference.getDottedName());
            BytecodeEmitter.this.invokeDynamic(CLASS_TYPE, Method.getMethod("Class forName(String)"));
        }
    }

    protected class StringArgument
    extends TypeArgument {
        private final String stringValue;

        public StringArgument(String param2, Type param3) {
            super(param3);
            if (!supportedTypes.contains(param3)) {
                throw new IllegalArgumentException("Type " + param3 + " not supported for StringArgumentInitializer.");
            }
            this.stringValue = param2;
        }

        public StringArgument(String param2) {
            this(param2, STRING_TYPE);
        }

        public void run() {
            BytecodeEmitter.this.emitConstructor(this.stringValue);
        }
    }

    protected class IntegerArgument
    extends TypeArgument {
        private final int constantIndex;

        public IntegerArgument(int param2) {
            super(Type.INT_TYPE);
            this.constantIndex = param2;
        }

        public void run() {
            BytecodeEmitter.this.pushInt(this.constantIndex);
            BytecodeEmitter.this.invokeDynamic(INTEGER_TYPE, ANDROID_SETTINGS_SECURE_TYPE);
        }
    }

    protected class FloatArgument
    extends TypeArgument {
        private final int floatIndex;

        public FloatArgument(int param2) {
            super(Type.LONG_TYPE);
            this.floatIndex = param2;
        }

        public void run() {
            BytecodeEmitter.this.getLocalType(this.floatIndex, Type.LONG_TYPE);
            BytecodeEmitter.this.invokeDynamic(LONG_TYPE, ANDROID_SETTINGS_TYPE);
        }

        @Override
        public void emitValue() {
            super.emitValue();
            BytecodeEmitter.this.getMethodVisitor().stackFrame.popSingle();
        }
    }

    protected abstract class TypeArgument
    implements ArgumentEmitter {
        private final Type valueType;

        public TypeArgument(Type param2) {
            this.valueType = param2;
        }

        @Override
        public void emitValue() {
            BytecodeEmitter.this.pushType(this.valueType);
        }
    }

    protected static interface ArgumentEmitter
    extends Emitter,
    ValueInitializer {
    }

    protected static interface ValueInitializer {
        public void run();
    }

    protected static interface Emitter {
        public void emitValue();
    }
}

