package com.preemptive.dasho;

import com.preemptive.dasho.AbstractNameRemapper;
import org.objectweb.asm.ModuleVisitor;

public class RemappingModuleVisitor
extends ModuleVisitor {
    public final AbstractNameRemapper remapper;

    public RemappingModuleVisitor(int param1, ModuleVisitor param2, AbstractNameRemapper param3) {
        super(param1, param2);
        this.remapper = param3;
    }

    public void visitMainClass(String param1) {
        super.visitMainClass(this.remapper.remapMethodName(param1));
    }

    public void visitPackage(String param1) {
        super.visitPackage(this.remapper.remapSourceName(param1));
    }

    public void visitRequire(String param1, int param2, String param3) {
        super.visitRequire(this.remapper.remapLocalVariable(param1), param2, param3);
    }

    public void visitExport(String param1, int param2, String ... param3) {
        String[] v4 = null;
        if (param3 != null) {
            v4 = new String[param3.length];
            for (int v5 = 0; v5 < param3.length; ++v5) {
                v4[v5] = this.remapper.remapLocalVariable(param3[v5]);
            }
        }
        super.visitExport(this.remapper.remapSourceName(param1), param2, v4);
    }

    public void visitOpen(String param1, int param2, String ... param3) {
        String[] v4 = null;
        if (param3 != null) {
            v4 = new String[param3.length];
            int v5 = 0;
            while (v5 < param3.length) {
                v4[v5] = this.remapper.remapLocalVariable(param3[v5]);
                ++v5;
            }
        }
        super.visitOpen(this.remapper.remapSourceName(param1), param2, v4);
    }

    public void visitUse(String param1) {
        super.visitUse(this.remapper.remapMethodName(param1));
    }

    public void visitProvide(String param1, String ... param2) {
        String[] v3 = new String[param2.length];
        int v4 = 0;
        while (v4 < param2.length) {
            v3[v4] = this.remapper.remapMethodName(param2[v4]);
            ++v4;
        }
        super.visitProvide(this.remapper.remapMethodName(param1), v3);
    }
}

