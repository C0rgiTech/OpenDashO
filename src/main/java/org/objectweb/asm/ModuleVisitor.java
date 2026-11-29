package org.objectweb.asm;

import com.preemptive.dasho.bytecode.asm.ClassResourceLoader;

public abstract class ModuleVisitor {
    public final int api;
    public ModuleVisitor moduleVisitor;

    public ModuleVisitor(int param1) {
        this(param1, null);
    }

    public ModuleVisitor(int param1, ModuleVisitor param2) {
        if (param1 != 589824 && param1 != 524288 && param1 != 458752 && param1 != 393216 && param1 != 327680 && param1 != 262144 && param1 != 0x10A0000) {
            throw new IllegalArgumentException(ModuleVisitor.buildUnsupportedApiMessage(param1));
        }
        if (param1 == 0x10A0000) {
            ClassResourceLoader.loadClass(this);
        }
        this.api = param1;
        this.moduleVisitor = param2;
    }

    private static /* synthetic */ String buildUnsupportedApiMessage(int param0) {
        return "Unsupported api " + param0;
    }

    public void visitMainClass(String param1) {
        if (this.moduleVisitor == null) {
            return;
        }
        this.moduleVisitor.visitMainClass(param1);
    }

    public void visitPackage(String param1) {
        if (this.moduleVisitor == null) {
            return;
        }
        this.moduleVisitor.visitPackage(param1);
    }

    public void visitRequire(String param1, int param2, String param3) {
        if (this.moduleVisitor == null) {
            return;
        }
        this.moduleVisitor.visitRequire(param1, param2, param3);
    }

    public void visitExport(String param1, int param2, String ... param3) {
        if (this.moduleVisitor == null) {
            return;
        }
        this.moduleVisitor.visitExport(param1, param2, param3);
    }

    public void visitOpen(String param1, int param2, String ... param3) {
        if (this.moduleVisitor == null) {
            return;
        }
        this.moduleVisitor.visitOpen(param1, param2, param3);
    }

    public void visitUse(String param1) {
        if (this.moduleVisitor == null) {
            return;
        }
        this.moduleVisitor.visitUse(param1);
    }

    public void visitProvide(String param1, String ... param2) {
        if (this.moduleVisitor == null) {
            return;
        }
        this.moduleVisitor.visitProvide(param1, param2);
    }

    public void visitEnd() {
        if (this.moduleVisitor == null) {
            return;
        }
        this.moduleVisitor.visitEnd();
    }
}

