package com.preemptive.dasho.engine;

import com.preemptive.dasho.support.io.ArchiveRepository;
import com.preemptive.dasho.project.rules.AttributeContainer3;
import com.preemptive.dasho.project.rules.BooleanOption;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.bytecode.model.ClassReferenceImpl;
import com.preemptive.dasho.project.rules.ClassRuleFormatter;
import com.preemptive.dasho.support.validation.EnabledState;
import com.preemptive.dasho.project.model.FieldTypeProperty;
import com.preemptive.dasho.project.model.JavaTypeProperty;
import com.preemptive.dasho.bytecode.model.BytecodeFieldModel;
import com.preemptive.dasho.project.model.PatternMatcher;
import com.preemptive.dasho.project.rules.PatternSpec;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public abstract class ObfuscationVisitor {
    private final ProjectConfig project;
    private final ArchiveRepository messenger;
    public boolean enabled;
    public boolean verbose;
    public boolean changed;
    private ClassInfo currentClass;
    private boolean visiting;

    public ObfuscationVisitor(ArchiveRepository param1, ProjectConfig param2) {
        if (param1 == null || param2 == null) {
            throw new IllegalArgumentException();
        }
        this.messenger = param1;
        this.project = param2;
    }

    public abstract void collectClassRules(String var1, Set<PatternSpec> var2, boolean var3) throws DashOException;

    public abstract ClassInfo collectClassRulesFor(String var1, Set<PatternSpec> var2, boolean var3) throws DashOException;

    public abstract void applyFieldRule(ClassInfo var1, BytecodeMethodModel var2) throws DashOException;

    public abstract void applyClassRule(ClassInfo var1, BytecodeFieldModel var2) throws DashOException;

    public final void visitAll(List<ClassModel<?>> param1) throws DashOException {
        if (param1 == null || param1.isEmpty()) return;
        Iterator<ClassModel<?>> v2 = param1.iterator();
        while (v2.hasNext()) {
            ClassModel<?> v3 = v2.next();
            this.visitAfter(v3);
        }
        return;
    }

   private final void visit(ClassModel<?> param1) throws DashOException {
      for (PatternMatcher v32 : param1.getEntries()) {
         if (v32 instanceof JavaTypeProperty) {
            this.visitField(param1, (JavaTypeProperty)v32);
            continue;
         }
         if (v32 instanceof FieldTypeProperty) {
            this.visitMethod(param1, (FieldTypeProperty)v32);
            continue;
         }
         throw new IllegalStateException(v32.getClass().getName());
      }
   }

   private final void visitAfter(ClassModel<?> param1) throws DashOException {
      this.enabled = !((EnabledState)((Object)param1)).isIncludeInherited();
      this.visiting = param1.isInterface() || param1.hasPattern();
      boolean v2 = false;
      Iterator<ClassReferenceImpl> v3 = this.messenger.getAllClassReferences().iterator();
      while (true) {
         ClassReferenceImpl v4;
         do {
            if (!v3.hasNext()) {
               if (!this.shouldProcess(v2, this.visiting)) {
                  return;
               }
               this.visitProperty(param1);
               return;
            }
            v4 = v3.next();
         } while (!param1.matchesTypeRule(v4, false));
         v2 = true;
         Set<PatternSpec> v5 = null;
         AttributeContainer3 v6 = param1.getRuleKind();
         if (v6 != null) {
            v5 = v6.getAttributeNames();
         }
         boolean v7 = true;
         BooleanOption v8 = param1.asBooleanOption();
         if (v8 != null) {
            v7 = v8.isOptionEnabled();
         }
         if (!param1.isExcludedFromOptimization()) {
            this.currentClass = this.collectClassRulesFor(v4.getName2(), v5, v7);
            if (this.currentClass != null) {
               this.visit(param1);
               this.currentClass = null;
            }
         } else {
            if (!v7) {
               throw new DashOError(ClassRuleFormatter.formatAmbiguousMessage("Entry Points", param1));
            }
            this.collectClassRules(v4.getName2(), v5, v7);
         }
      }
   }

    private final boolean shouldProcess(boolean param1, boolean param2) {
        if (param1) return false;
        if (param2) return false;
        return true;
    }

    private final void visitProperty(ClassModel<?> param1) throws DashOException {
        if (this.project.isConstantPoolOptimized()) {
            ClassRuleFormatter.logNoMatch(param1);
            return;
        }
        ClassRuleFormatter.throwNoMatch(param1);
    }

    private final void visitField(ClassModel<?> param1, JavaTypeProperty<?> param2) throws DashOException {
        this.changed = !((EnabledState)((Object)param2)).isIncludeInherited();
        boolean v3 = param1.isInterface();
        boolean v4 = false;
        for (BytecodeMethodModel v6 : this.currentClass.getFields()) {
            if (!param2.matchesMethod(v3, v6)) continue;
            this.applyFieldRule(this.currentClass, v6);
            v4 = true;
        }
        if (!v4 && this.shouldProcess(param2.hasPattern(), this.visiting)) {
            ClassRuleFormatter.throwMethodNotFound(this.currentClass, param2);
        }
    }

    private final void visitMethod(ClassModel<?> param1, FieldTypeProperty param2) throws DashOException {
        this.verbose = !((EnabledState)((Object)param2)).isIncludeInherited();
        boolean v3 = param1.isInterface();
        boolean v4 = false;
        Iterator<BytecodeFieldModel> v5 = this.currentClass.getMethods().iterator();
        while (true) {
            if (!v5.hasNext()) {
                if (v4) return;
                if (!this.shouldProcess(param2.hasPattern(), this.visiting)) return;
                ClassRuleFormatter.throwFieldNotFound(this.currentClass, param2);
                return;
            }
            BytecodeFieldModel v6 = v5.next();
            if (!param2.matches(v3, v6)) continue;
            this.applyClassRule(this.currentClass, v6);
            v4 = true;
        }
    }
}
