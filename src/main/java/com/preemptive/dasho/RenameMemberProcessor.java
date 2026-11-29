package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassReference;
import com.preemptive.dasho.DashOClassPool;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.UnsupportedFormatException;
import com.preemptive.exception.DashOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class RenameMemberProcessor {
    private ProjectConfig project;
    private DashOClassPool renameStats;
    private LogPrintStream log;
    private RenameVisitor visitor;

    public RenameMemberProcessor(ProjectConfig param1, DashOClassPool param2, LogPrintStream param3, RenameVisitor param4) {
        this.project = param1;
        this.renameStats = param2;
        this.log = param3;
        this.visitor = param4;
    }

    public void processAllClasses() throws DashOException {
        for (ClassInfo v3 : this.renameStats.getSortedClasses()) {
            if (v3.isInterface() || v3.isAbstract() || !this.renameStats.containsClass(v3)) continue;
            for (BytecodeMethodModel v5 : v3.getUnusedMembers()) {
                if (!v5.isAbstract() || !v5.isReferenced()) continue;
                this.processMember(v3, v5);
            }
        }
    }

    private final void processMember(ClassInfo param1, BytecodeMethodModel param2) throws DashOException {
        BytecodeMethodModel v3;
        block7: {
            String string;
            block6: {
                block5: {
                    v3 = this.renameOverload(param1, param2);
                    if (v3 == null) {
                        v3 = this.renameSimple(param1, param2);
                    }
                    if (v3 == null) {
                        String v4 = param2.getName() + " not implemented in " + param1.getSimpleName();
                        if (this.project.isFieldAccessRewritten()) {
                            this.log.printMessage(new UnsupportedFormatException(v4));
                            return;
                        }
                        throw new DashOException(v4);
                    }
                    if (v3.getAttributes() != null || v3.isNative()) break block5;
                    string = v3 == param2 ? "" : " (implementation possibly hidden by " + v3.getName() + ")";
                    break block6;
                }
                if (!this.renameStats.containsClass(v3.ownerClass)) {
                    param2.clearRenames();
                }
                break block7;
            }
            String v4 = string;
            String v5 = param2.getName() + " not implemented in " + param1.getSimpleName() + v4;
            if (!this.project.isFieldAccessRewritten()) {
                throw new DashOException(v5);
            }
            this.log.printMessage(new UnsupportedFormatException(v5));
            return;
        }
        this.visitor.memberVisited(v3.ownerClass, v3);
    }

    private final BytecodeMethodModel renameOverload(ClassInfo param1, BytecodeMethodModel param2) throws DashOException {
        ArrayList<BytecodeMethodModel> v3 = new ArrayList<BytecodeMethodModel>();
        ClassInfo v4 = param1;
        while (v4 != null && v4 != param2.ownerClass) {
            for (BytecodeMethodModel v6 : v4.getFields()) {
                if (v6.isEmpty() || v6.isStatic() || !v6.isSameSignature(param2)) continue;
                if (v6.getAttributes() == null && v6.isFinal() && !v4.isAbstract()) continue;
                if (!v6.hasSameSignature(param2)) {
                    v3.add(v6);
                    continue;
                }
                for (BytecodeMethodModel v8 : v3) {
                    if (!v8.hasSameSignature(v6)) continue;
                    return v8 = null;
                }
                return v6;
            }
            v4 = this.renameStats.getSuperclass(v4);
        }
        return null;
    }

    private final BytecodeMethodModel renameSimple(ClassInfo param1, BytecodeMethodModel param2) throws DashOException {
        HashSet<String> v3 = new HashSet<String>();
        HashSet<BytecodeMethodModel> v4 = new HashSet<BytecodeMethodModel>();
        ClassInfo v5 = param1;
        while (v5 != null) {
            this.processWithExclusions(v5, param2, v4, v3);
            v5 = this.renameStats.getSuperclass(v5);
        }
        if (v4.size() > 1) {
            StringBuilder v6 = new StringBuilder();
            v6.append(param2.getName()).append(" has conflicting implementations:\n");
            Iterator v7 = v4.iterator();
            while (v7.hasNext()) {
                BytecodeMethodModel v8 = (BytecodeMethodModel)v7.next();
                v6.append("  ").append(v8.getName()).append("\n");
            }
            throw new DashOException(v6.toString());
        }
        Iterator v6 = v4.iterator();
        if (!v6.hasNext()) return null;
        BytecodeMethodModel bytecodeMethodModel = (BytecodeMethodModel)v6.next();
        return bytecodeMethodModel;
    }

    private final void processWithExclusions(ClassInfo param1, BytecodeMethodModel param2, Set<BytecodeMethodModel> param3, Set<String> param4) throws DashOException {
        Iterator<ClassReference> v5 = param1.getAttributeList().iterator();
        boolean bl = true;
        block0: while (true) {
            String v8 = null;
            if (!bl || (bl = false) || !true) {
                param4.add(v8);
                ClassInfo v9 = this.renameStats.findClass(v8);
                BytecodeMethodModel v10 = this.resolveName(v9, param2);
                if (v10 == null) {
                    this.processWithExclusions(v9, param2, param3, param4);
                } else {
                    this.recordName(param3, v10);
                }
            }
            while (true) {
                if (!v5.hasNext()) {
                    return;
                }
                ClassReference v6 = v5.next();
                ClassConstant2 v7 = v6.getReference();
                v8 = v7.getClassName();
                if (!param4.contains(v8)) continue block0;
            }
        }
    }

    private final BytecodeMethodModel resolveName(ClassInfo param1, BytecodeMethodModel param2) {
        BytecodeMethodModel v4;
        Iterator<BytecodeMethodModel> v3 = param1.getFields().iterator();
        do {
            if (v3.hasNext()) continue;
            return null;
        } while (!(v4 = v3.next()).isSameSignature(param2) || v4.isStatic() || v4.isPrivate());
        return v4;
    }

    private final void recordName(Set<BytecodeMethodModel> param1, BytecodeMethodModel param2) throws DashOException {
        if (param1.contains(param2)) {
            return;
        }
        if (param1.isEmpty()) {
            param1.add(param2);
            return;
        }
        ClassInfo v3 = param2.ownerClass;
        for (BytecodeMethodModel v5 : param1) {
            if (!v5.ownerClass.canMerge(v3, this.renameStats)) continue;
            return;
        }
        Iterator<BytecodeMethodModel> v4 = param1.iterator();
        while (true) {
            BytecodeMethodModel v5;
            if (!v4.hasNext()) {
                param1.add(param2);
                return;
            }
            v5 = v4.next();
            if (!v3.canMerge(v5.ownerClass, this.renameStats)) continue;
            v4.remove();
        }
    }

    public static interface RenameVisitor {
        public void memberVisited(ClassInfo var1, BytecodeMethodModel var2) throws DashOException;
    }
}

