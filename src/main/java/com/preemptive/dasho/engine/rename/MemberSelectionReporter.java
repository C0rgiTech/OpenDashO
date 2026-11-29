package com.preemptive.dasho.engine.rename;

import com.preemptive.dasho.bytecode.model.AbstractMemberInfo;
import com.preemptive.dasho.project.model.AbstractPatternRule;
import com.preemptive.dasho.bytecode.model.AccessScope;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.support.logging.InvalidInputException;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.bytecode.model.BytecodeFieldModel;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.engine.TaskProgressReporter;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public final class MemberSelectionReporter {
    private final LogPrintStream log;
    private final AccessScope ruleKind;
    private final List<? extends ClassModel<?>> selectionItems;

    public MemberSelectionReporter(ProjectConfig param1, LogPrintStream param2) {
        this.log = param2;
        this.ruleKind = param1.getSecurityConfig();
        this.selectionItems = param1.getDisabledCheckEntries();
    }

   public final void printSummary(Set<ClassInfo> param1) {
      TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.OPTIMIZATION_MAKE_SYNTHETIC);
      switch (this.ruleKind) {
         case ALL:
            this.printPrivateMembersRule(param1);
            break;
         case NONE:
            this.printEmptySelectionRule(param1);
            break;
         case NON_PUBLIC:
            this.printAllMembersRule(param1);
            break;
         case PRIVATE:
            this.printMakeSyntheticRule(param1);
      }

      TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.OPTIMIZATION_MAKE_SYNTHETIC);
   }

    private final void printEmptySelectionRule(Set<ClassInfo> param1) {
        TaskProgressReporter.reportError(Messages.MAKE_SYNTHETIC_NONE);
        if (this.log.isVerboseEnabled()) {
            this.log.printMessage(new InvalidInputException("MakeSynthetic : No classes/methods/fields"));
        }
    }

   private final void printMakeSyntheticRule(Set<ClassInfo> param1) {
      TaskProgressReporter.reportError(Messages.MAKE_SYNTHETIC_PRIVATE);
      if (this.log.isVerboseEnabled()) {
         this.log.printMessage(new InvalidInputException("MakeSynthetic : All private/package-private classes/methods/fields"));
      }

      for (ClassInfo v3 : param1) {
         TaskProgressReporter.onClassStart(v3);
         if ((v3.isPrivate() || v3.isPackagePrivate()) && !this.isClassSelected(v3)) {
            v3.setSynthetic();
         }

         boolean v4 = true;

         for (BytecodeMethodModel v6 : v3.getFields()) {
            if (!this.isMethodSelected(v6) && (v6.isPrivate() || v6.isPackagePrivate())) {
               v6.setSynthetic();
               v6.resetFrames();
               v4 = false;
            }
         }

         for (BytecodeFieldModel var8 : v3.getMethods()) {
            if (!this.isReferenceSelected(var8) && (var8.isPrivate() || var8.isPackagePrivate())) {
               var8.setSynthetic();
               v4 = false;
            }
         }

         TaskProgressReporter.onClassDone(v3, v4);
      }
   }

   private final void printAllMembersRule(Set<ClassInfo> param1) {
      TaskProgressReporter.reportError(Messages.MAKE_SYNTHETIC_NON_PUBLIC);
      if (this.log.isVerboseEnabled()) {
         this.log.printMessage(new InvalidInputException("MakeSynthetic : All non-public classes/methods/fields"));
      }

      for (ClassInfo v3 : param1) {
         TaskProgressReporter.onClassStart(v3);
         boolean v4 = true;
         if (!v3.isPublic() && !this.isClassSelected(v3)) {
            v3.setSynthetic();
         }

         for (BytecodeMethodModel v6 : v3.getFields()) {
            if (!this.isMethodSelected(v6) && !v6.isPublic()) {
               v6.setSynthetic();
               v6.resetFrames();
               v4 = false;
            }
         }

         for (BytecodeFieldModel var8 : v3.getMethods()) {
            if (!this.isReferenceSelected(var8) && !var8.isPublic()) {
               var8.setSynthetic();
               v4 = false;
            }
         }

         TaskProgressReporter.onClassDone(v3, v4);
      }
   }

    private final void printPrivateMembersRule(Set<ClassInfo> param1) {
        TaskProgressReporter.reportError(Messages.MAKE_SYNTHETIC_ALL);
        if (this.log.isVerboseEnabled()) {
            this.log.printMessage(new InvalidInputException("MakeSynthetic : All classes/methods/fields"));
        }
        for (ClassInfo v3 : param1) {
            TaskProgressReporter.onClassStart(v3);
            if (!this.isClassSelected(v3)) {
                v3.setSynthetic();
            }
            boolean v4 = true;
            for (BytecodeMethodModel bytecodeMethodModel : v3.getFields()) {
                if (this.isMethodSelected(bytecodeMethodModel)) continue;
                bytecodeMethodModel.setSynthetic();
                bytecodeMethodModel.resetFrames();
                v4 = false;
            }
            for (BytecodeFieldModel obfuscationRule : v3.getMethods()) {
                if (this.isReferenceSelected(obfuscationRule)) continue;
                obfuscationRule.setSynthetic();
                v4 = false;
            }
            TaskProgressReporter.onClassDone(v3, v4);
        }
    }

    private final boolean isClassSelected(ClassInfo param1) {
        return AbstractPatternRule.matchesTypeList(this.selectionItems, param1);
    }

    private final boolean isMethodSelected(BytecodeMethodModel param1) {
        return AbstractPatternRule.matchesEntryList(this.selectionItems, param1);
    }

    private final boolean isReferenceSelected(BytecodeFieldModel param1) {
        return AbstractPatternRule.matchesMembers(this.selectionItems, param1);
    }
}
