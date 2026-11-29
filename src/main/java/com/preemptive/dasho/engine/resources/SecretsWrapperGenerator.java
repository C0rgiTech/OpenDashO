package com.preemptive.dasho.engine.resources;

import com.preemptive.dasho.bytecode.asm.BytecodeEmitter;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.engine.DashOClassPool;
import com.preemptive.dasho.bytecode.asm.InstrumentationGeneratorAdapter;
import com.preemptive.dasho.bytecode.constantpool.JvmNameConstants;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.bytecode.attributes.NamedAttributeSet;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.exception.DashOException;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;

public class SecretsWrapperGenerator
extends BytecodeEmitter {
    private static final ClassName WRAPPER_CLASS = new ClassName("com.preemptive.dasho.decryptlib.Wrapper$Secrets");
    private static final String WRAPPER_INTERNAL_NAME = WRAPPER_CLASS.getInternalName();
    private final String secretMethodName;
    private final String keyMethodName;

    public static void generate(LogPrintStream param0, ProjectConfig param1, DashOClassPool param2, String param3, String param4) throws DashOException {
        ClassWriter v5 = new ClassWriter(1);
        v5.visit(49, 32, WRAPPER_INTERNAL_NAME, null, "java/lang/Object", null);
        FieldVisitor v6 = v5.visitField(25, "scheme", JvmNameConstants.JAVA_LANG_STRING_DESCRIPTOR, null, null);
        v6.visitEnd();
        v6 = v5.visitField(24, "secretKey", JvmNameConstants.JAVA_LANG_STRING_DESCRIPTOR, null, null);
        v6.visitEnd();
        MethodVisitor v7 = v5.visitMethod(8, "<clinit>", "()V", null, null);
        NamedAttributeSet v8 = new NamedAttributeSet(WRAPPER_CLASS.getDottedName());
        InstrumentationGeneratorAdapter v9 = new InstrumentationGeneratorAdapter(param0, param1, v8, v5, v7, 8, "<clinit>", "()V", null, null);
        SecretsWrapperGenerator v10 = new SecretsWrapperGenerator(param3, param4, v9);
        v10.emitSuperCall();
        v7.visitVarInsn(177);
        v7.visitMaxs(1, 0);
        v7.visitMaxs();
        v7.endMethod();
        v5.visitEnd();
        param2.addLibraryClass(WRAPPER_INTERNAL_NAME);
        ClassInfo v11 = param2.defineClass(WRAPPER_CLASS, v5.toByteArray());
        param2.resolveName(v11, WRAPPER_INTERNAL_NAME);
    }

    public SecretsWrapperGenerator(String param1, String param2, InstrumentationGeneratorAdapter param3) {
        super("secret key", false);
        this.secretMethodName = param1;
        this.keyMethodName = param2;
        this.applyRule(param3);
    }

    @Override
    public void generateInjection() {
        Type v1 = Type.getType(WRAPPER_CLASS.getTypeDescriptor());
        SecretsWrapperGenerator secretsWrapperGenerator = this;
        secretsWrapperGenerator.setClassName(secretsWrapperGenerator.secretMethodName);
        this.putField(v1, "scheme", STRING_TYPE);
        this.emitConstructor(this.keyMethodName);
        this.putField(v1, "secretKey", STRING_TYPE);
    }
}
