package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.bytecode.asm.ClassTransformer2;
import com.preemptive.dasho.bytecode.asm.InstrumentationGeneratorAdapter;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.bytecode.attributes.NamedAttributeSet;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.bytecode.asm.ReflectiveCallInstruction;
import com.preemptive.exception.DashOError;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;

public class ReflectiveCallSiteInjector
extends ClassTransformer2 {
    private final LogPrintStream callSites;
    private final ProjectConfig logStream;
    private final Map<String, CallSiteCollector> rewriter = new HashMap<String, CallSiteCollector>();
    private final ReflectiveCallInstruction instructionFactory = new ReflectiveCallInstruction();

    public ReflectiveCallSiteInjector(LogPrintStream param1, ProjectConfig param2) {
        this.callSites = param1;
        this.logStream = param2;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    public void addCallSite(String param1, String param2, String param3, int param4, List<CallSiteDescriptor> param5) {
        CallSiteCollector v6 = this.rewriter.get(param1);
        if (v6 == null) {
            v6 = new CallSiteCollector();
            this.rewriter.put(param1, v6);
        }
        String v7 = param2 + param3;
        CallSiteKey v8 = (CallSiteKey)v6.collectedSites.get(v7);
        if (v8 != null) {
            throw new DashOError("Trying to add duplicate reflective call sites to: " + param1 + "." + param2 + param3);
        }
        v6.collectedSites.put(v7, new CallSiteKey(param4, param5));
    }

    @Override
    public ClassVisitor wrapClassVisitor(ClassVisitor param1) {
        return new CallSiteClassVisitor(param1);
    }

    private class ReflectiveCallMethodVisitor
    extends MethodVisitor {
        private final ClassVisitor className;
        private final MethodVisitor methodName;
        private final String descriptor;
        private final int access;
        private final String callSites;
        private final String logStream;
        private final int owner;
        private final List<CallSiteDescriptor> callSiteIndex;

        public ReflectiveCallMethodVisitor(ClassVisitor param2, MethodVisitor param3, String param4, int param5, String param6, String param7, int param8, List<CallSiteDescriptor> param9) {
            super(589824, param3);
            this.className = param2;
            this.methodName = param3;
            this.descriptor = param4;
            this.access = param5;
            this.callSites = param6;
            this.logStream = param7;
            this.owner = param8;
            this.callSiteIndex = param9;
        }

        @Override
        public void visitMethodInsn(int param1, String param2, String param3, String param4, boolean param5) {
            boolean v6 = false;
            for (Object v83 : this.callSiteIndex) {
                if (!((CallSiteDescriptor)v83).className.equals(param2) || !((CallSiteDescriptor)v83).methodName.equals(param3) || !((CallSiteDescriptor)v83).descriptor.equals(param4)) continue;
                v6 = true;
                break;
            }
            if (!v6) {
                super.visitMethodInsn(param1, param2, param3, param4, param5);
                return;
            }
            NamedAttributeSet v7 = new NamedAttributeSet(this.descriptor);
            InstrumentationGeneratorAdapter v82 = new InstrumentationGeneratorAdapter(ReflectiveCallSiteInjector.this.callSites, ReflectiveCallSiteInjector.this.logStream, v7, this.className, this.methodName, this.access, this.callSites, this.logStream, null, null);
            ((InstrumentationGeneratorAdapter)v82).setAccess(this.owner);
            ReflectiveCallSiteInjector.this.instructionFactory.applyRule((InstrumentationGeneratorAdapter)v82);
            ReflectiveCallSiteInjector.this.instructionFactory.initializeCallTarget(param2, param3, param4, param1 == 182 || param1 == 185 || param1 == 183);
            ReflectiveCallSiteInjector.this.instructionFactory.emitSuperCall();
            ReflectiveCallSiteInjector.this.instructionFactory.visitJump(null);
        }
    }

    private class CallSiteClassVisitor
    extends ClassVisitor {
        private CallSiteCollector className;
        private String callSites;

        public CallSiteClassVisitor(ClassVisitor param2) {
            super(589824, param2);
        }

        @Override
        public void visit(int param1, int param2, String param3, String param4, String param5, String[] param6) {
            super.visit(param1, param2, param3, param4, param5, param6);
            this.className = (CallSiteCollector)ReflectiveCallSiteInjector.this.rewriter.get(param3);
            this.callSites = param3;
        }

        @Override
        public MethodVisitor visitMethod(int param1, String param2, String param3, String param4, String[] param5) {
            MethodVisitor methodVisitor;
            MethodVisitor v6 = super.visitMethod(param1, param2, param3, param4, param5);
            CallSiteKey v7 = this.className == null ? null : (CallSiteKey)this.className.collectedSites.get(param2 + param3);
            if (v7 != null) {
                methodVisitor = new ReflectiveCallMethodVisitor(this, v6, this.callSites, param1, param2, param3, v7.name, v7.descriptors);
                return methodVisitor;
            }
            methodVisitor = v6;
            return methodVisitor;
        }
    }

    public static class CallSiteDescriptor {
        private final String className;
        private final String methodName;
        private final String descriptor;

        public CallSiteDescriptor(String param1, String param2, String param3) {
            this.className = param1;
            this.methodName = param2;
            this.descriptor = param3;
        }
    }

    private static class CallSiteKey {
        private final int name;
        private final List<CallSiteDescriptor> descriptors;

        public CallSiteKey(int param1, List<CallSiteDescriptor> param2) {
            this.name = param1;
            this.descriptors = param2;
        }
    }

    private static class CallSiteCollector {
        private final Map<String, CallSiteKey> collectedSites = new HashMap<String, CallSiteKey>();

        private CallSiteCollector() {
        }

    }
}
