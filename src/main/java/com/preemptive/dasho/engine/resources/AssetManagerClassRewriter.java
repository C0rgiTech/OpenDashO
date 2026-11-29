package com.preemptive.dasho.engine.resources;

import com.preemptive.dasho.bytecode.asm.ClassTransformer2;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.engine.protection.ReflectiveCallSiteInjector;
import com.preemptive.dasho.engine.TaskProgressReporter;
import java.util.ArrayList;
import java.util.List;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;

public class AssetManagerClassRewriter
extends ClassTransformer2 {
    private final LogPrintStream logStream;
    private final boolean hasAssets;
    private final boolean hasRawResources;
    private final ReflectiveCallSiteInjector classModel;

    public AssetManagerClassRewriter(LogPrintStream param1, ProjectConfig param2, ReflectiveCallSiteInjector param3) {
        this.logStream = param1;
        this.hasAssets = param2.isRemapRequired();
        this.hasRawResources = param2.isAnnotationProcessed();
        this.classModel = param3;
    }

    @Override
    public void startTransform() {
        super.startTransform();
        TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.RESOURCE_ENCRYPTION);
    }

    @Override
    public void endTransform() {
        super.endTransform();
        TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.RESOURCE_ENCRYPTION);
    }

    @Override
    public ClassVisitor wrapClassVisitor(ClassVisitor param1) {
        return new AssetClassVisitor(param1);
    }

    private class AssetOpenMethodVisitor
    extends MethodVisitor {
        private final String owner;
        private final String name;
        private final String descriptor;
        private List<ReflectiveCallSiteInjector.CallSiteDescriptor> openCalls;

        public AssetOpenMethodVisitor(MethodVisitor param2, String param3, String param4, String param5) {
            super(589824, param2);
            this.owner = param3;
            this.name = param4;
            this.descriptor = param5;
        }

        @Override
        public void visitMaxs(int param1, int param2) {
            super.visitMaxs(param1, param2);
            if (this.openCalls != null) {
                AssetManagerClassRewriter.this.classModel.addCallSite(this.owner, this.name, this.descriptor, param2, this.openCalls);
            }
        }

        @Override
        public void visitMethodInsn(int param1, String param2, String param3, String param4, boolean param5) {
            super.visitMethodInsn(param1, param2, param3, param4, param5);
            String v6 = null;
            if (AssetManagerClassRewriter.this.hasAssets && param2.equals("android/content/res/AssetManager") && param3.equals("open") && (param4.equals("(Ljava/lang/String;I)Ljava/io/InputStream;") || param4.equals("(Ljava/lang/String;)Ljava/io/InputStream;"))) {
                TaskProgressReporter.reportError(param4.contains(";I)") ? Messages.RESOURCE_ENCRYPTION_ASSET_OPEN_STRING_INT : Messages.RESOURCE_ENCRYPTION_ASSET_OPEN_STRING);
                v6 = "decryptWithIOException";
            } else if (AssetManagerClassRewriter.this.hasRawResources && param2.equals("android/content/res/Resources") && param3.equals("openRawResource") && (param4.equals("(I)Ljava/io/InputStream;") || param4.equals("(ILandroid/util/TypedValue;)Ljava/io/InputStream;"))) {
                TaskProgressReporter.reportError(param4.startsWith("(ILa") ? Messages.RESOURCE_ENCRYPTION_RESOURCE_OPEN_RAW_INT_TYPED_VALUE : Messages.RESOURCE_ENCRYPTION_RESOURCE_OPEN_RAW_INT);
                v6 = "decryptWithRuntimeException";
            }
            if (v6 == null) return;
            this.visitLdcInsn(v6, param2, param3, param4);
            if (this.openCalls == null) {
                this.openCalls = new ArrayList<ReflectiveCallSiteInjector.CallSiteDescriptor>();
            }
            this.openCalls.add(new ReflectiveCallSiteInjector.CallSiteDescriptor(param2, param3, param4));
        }

        private final void visitLdcInsn(String param1, String param2, String param3, String param4) {
            AssetManagerClassRewriter.this.logStream.verbose("Resource Encryption: Wrapping method call " + param2 + "." + param3 + param4 + " in " + this.owner + "." + this.name + this.descriptor + " with " + param1 + "()");
            super.visitMethodInsn(184, "com/preemptive/dasho/decryptlib/Wrapper", param1, "(Ljava/io/InputStream;)Ljava/io/InputStream;", false);
        }
    }

    private class AssetClassVisitor
    extends ClassVisitor {
        private String className;

        public AssetClassVisitor(ClassVisitor param2) {
            super(589824, param2);
        }

        @Override
        public void visit(int param1, int param2, String param3, String param4, String param5, String[] param6) {
            this.className = param3;
            super.visit(param1, param2, param3, param4, param5, param6);
        }

        @Override
        public MethodVisitor visitMethod(int param1, String param2, String param3, String param4, String[] param5) {
            MethodVisitor v6 = super.visitMethod(param1, param2, param3, param4, param5);
            return new AssetOpenMethodVisitor(v6, this.className, param2, param3);
        }
    }

    public static ReflectiveCallSiteInjector accessClassModel(AssetManagerClassRewriter inst) {
        return inst.classModel;
    }

    public static boolean accessHasAssets(AssetManagerClassRewriter inst) {
        return inst.hasAssets;
    }

    public static boolean accessHasRawResources(AssetManagerClassRewriter inst) {
        return inst.hasRawResources;
    }

    public static LogPrintStream accessLogger(AssetManagerClassRewriter inst) {
        return inst.logStream;
    }
}
