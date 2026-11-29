package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.bytecode.asm.AbstractCheckAdapter;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.engine.TaskProgressReporter;
import java.security.CodeSource;
import java.security.ProtectionDomain;
import java.security.cert.Certificate;
import java.util.Arrays;
import java.util.List;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.Method;

public final class CertificateCheckInjector
extends TamperCheckInjector {
    private static final Type BYTE_ARRAY_TYPE = Type.getTypeFromClass(byte[].class);
    private static final Type[] EQUALS_PARAM_TYPES = new Type[]{BYTE_ARRAY_TYPE, BYTE_ARRAY_TYPE};
    private static final Type CLASS_TYPE = Type.getTypeFromClass(Class.class);
    private static final Type PROTECTION_DOMAIN_TYPE = Type.getTypeFromClass(ProtectionDomain.class);
    private static final Type CODE_SOURCE_TYPE = Type.getTypeFromClass(CodeSource.class);
    private static final Type ARRAYS_TYPE = Type.getTypeFromClass(Arrays.class);
    private static final Type CERTIFICATE_TYPE = Type.getTypeFromClass(Certificate.class);
    private static final Type CERTIFICATE_ARRAY_TYPE = Type.getTypeFromClass(Certificate[].class);
    private static final Method GET_CLASS_METHOD = new Method("getClass", CLASS_TYPE, NO_ARG_TYPES);
    private static final Method GET_PROTECTION_DOMAIN_METHOD = new Method("getProtectionDomain", PROTECTION_DOMAIN_TYPE, NO_ARG_TYPES);
    private static final Method GET_CODE_SOURCE_METHOD = new Method("getCodeSource", CODE_SOURCE_TYPE, NO_ARG_TYPES);
    private static final Method GET_CERTIFICATES_METHOD = new Method("getCertificates", CERTIFICATE_ARRAY_TYPE, NO_ARG_TYPES);
    private static final Method GET_BYTES_METHOD = new Method("getBytes", BYTE_ARRAY_TYPE, EQUALS_PARAM_TYPES);
    private static final Method GET_ENCODED_METHOD = new Method("getEncoded", BYTE_ARRAY_TYPE, NO_ARG_TYPES);
    private static final Method EQUALS_METHOD = new Method("equals", Type.BOOLEAN_TYPE, EQUALS_PARAM_TYPES);

    public CertificateCheckInjector() {
        super(false);
    }

    @Override
    public String[] splitDescriptor(String param1) {
        return new String[]{param1};
    }

    @Override
    public void addTamperCheck(List<String> param1, Label param2, Label param3) {
        String v4 = param1.get(0);
        TaskProgressReporter.reportError(Messages.TAMPER_CHECK);
        this.getMethodVisitor().flush();
        Label v5 = this.newLabelRef();
        Label v6 = this.newLabelRef();
        int v7 = this.newLocal(BYTE_ARRAY_TYPE);
        int v8 = this.newLocal(CERTIFICATE_ARRAY_TYPE);
        int v9 = this.newLocal(Type.INT_TYPE);
        int v10 = this.newLocal(Type.INT_TYPE);
        if (AbstractCheckAdapter.logMode.isEnabled()) {
            System.out.println("local encodedCertificate = " + v7);
            System.out.println("local certs = " + v8);
            System.out.println("local i = " + v9);
            System.out.println("local len = " + v10);
        }
        if (this.isStatic()) {
            this.pushType(this.getReturnType());
        } else {
            this.dupValue();
            this.invokeSpecial(OBJECT_TYPE, GET_CLASS_METHOD);
        }
        this.invokeSpecial(CLASS_TYPE, GET_PROTECTION_DOMAIN_METHOD);
        this.invokeSpecial(PROTECTION_DOMAIN_TYPE, GET_CODE_SOURCE_METHOD);
        this.invokeSpecial(CODE_SOURCE_TYPE, GET_CERTIFICATES_METHOD);
        this.visitInsnRaw();
        this.setLocalType(v8, CERTIFICATE_ARRAY_TYPE);
        this.returnVoid();
        this.setLocalType(v10, Type.INT_TYPE);
        this.ldcString(v4);
        this.ldcString("ISO8859-1");
        this.invokeSpecial(STRING_TYPE, GET_BYTES_METHOD);
        this.setLocalType(v7, BYTE_ARRAY_TYPE);
        this.pushInt(0);
        this.setLocalType(v9, Type.INT_TYPE);
        this.visitJump(v5);
        this.markLabel(v6);
        this.visitLocalVariableRange(v8, v9, CERTIFICATE_ARRAY_TYPE, CERTIFICATE_TYPE);
        this.invokeSpecial(CERTIFICATE_TYPE, GET_ENCODED_METHOD);
        this.getLocalType(v7, BYTE_ARRAY_TYPE);
        this.invokeDynamic(ARRAYS_TYPE, EQUALS_METHOD);
        this.visitLineNumber(154, param2);
        this.visitIincInsn(v9, 1);
        this.markLabel(v5);
        this.getLocalType(v9, Type.INT_TYPE);
        this.getLocalType(v10, Type.INT_TYPE);
        this.visitInsn(155, v6);
        this.visitJump(param3);
    }
}
