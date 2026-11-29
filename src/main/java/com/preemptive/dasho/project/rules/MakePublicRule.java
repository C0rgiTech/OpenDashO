package com.preemptive.dasho.project.rules;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;


import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.support.logging.InvalidInputException;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.bytecode.model.BytecodeFieldModel;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.engine.TaskProgressReporter;
import java.util.Set;

public final class MakePublicRule {
    private boolean enabled;

    public MakePublicRule(ProjectConfig param1, LogPrintStream param2) {
        if (param1.isInnerClassRenamingEnabled()) {
            if (param2.isVerboseEnabled()) {
                param2.printMessage(new InvalidInputException("MakePublic : disabled"));
            }
        } else {
            if (param1.isOverloadNamesEnabled()) {
                if (param2.isVerboseEnabled()) {
                    param2.printMessage(new InvalidInputException("MakePublic : enabled"));
                }
                TaskProgressReporter.reportError(Messages.MAKE_PUBLIC_FORCED_ON);
                this.enabled = true;
                return;
            }
            if (!param1.isMultiDexEnabled() || !param1.isSigningEnabled() || param1.isDebugBuild() && !param1.getApplicationPackage().contains(".")) {
                if (!param2.isVerboseEnabled()) return;
                param2.printMessage(new InvalidInputException("MakePublic : automatically disabled"));
                return;
            }
            if (param2.isVerboseEnabled()) {
                param2.printMessage(new InvalidInputException("MakePublic : automatically enabled"));
            }
            this.enabled = true;
            return;
        }
        TaskProgressReporter.reportError(Messages.MAKE_PUBLIC_FORCED_OFF);
    }

   public void collectMembers(Set<ClassInfo> param1) {
      TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.OPTIMIZATION_MAKE_PUBLIC);
      if (this.enabled) {
         for (ClassInfo v3 : param1) {
            TaskProgressReporter.onClassStart(v3);
            boolean v4 = v3.isPublic();
            v3.makePublic();
            boolean v5 = !v4 && v3.isPublic();

            for (BytecodeMethodModel v7 : v3.getFields()) {
               if (!v7.isPrivate()) {
                  v4 = v7.isPublic();
                  v7.makePublic();
                  v5 |= !v4 && v7.isPublic();
               }
            }

            for (BytecodeFieldModel var11 : v3.getMethods()) {
               if (!var11.isPrivate()) {
                  v4 = var11.isPublic();
                  var11.makePublic();
                  v5 |= !v4 && var11.isPublic();
               }
            }

            TaskProgressReporter.onClassDone(v3, !v5);
         }
      }

      TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.OPTIMIZATION_MAKE_PUBLIC);
   }
}
