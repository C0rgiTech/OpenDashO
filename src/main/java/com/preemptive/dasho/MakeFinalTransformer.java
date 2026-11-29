package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassMemberCollector;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.LoggedProjectTask;
import com.preemptive.dasho.MethodNodeList;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.TaskProgressReporter;
import java.util.Set;

public final class MakeFinalTransformer
extends LoggedProjectTask {
    public MakeFinalTransformer(ProjectConfig param1, LogPrintStream param2) {
        super(param1, param2);
    }

    @Override
    public boolean apply(ClassMemberCollector param1, ClassInfo param2, BytecodeMethodModel param3, MethodNodeList param4) {
        return false;
    }

   public final void collectNames(Set<ClassInfo> param1) {
      TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.OPTIMIZATION_MAKE_FINAL);
      boolean v2 = this.logStream.isVerboseEnabled();

      for (ClassInfo v4 : param1) {
         TaskProgressReporter.onClassStart(v4);
         boolean v5 = false;
         boolean v6 = v4.isInstrumentationClass();
         if (!v4.isInterface()) {
            for (BytecodeMethodModel v8 : v4.getFields()) {
               if (!v8.isFinal() && !v8.hasFrames() && !v8.isAbstract() && !v8.isStatic() && !v8.isPublic() && !v8.isProtected() && !v8.isEmpty() && !v8.isStatic() && this.shouldTransformMethod(v8)) {
                  if (v2 && !v6) {
                     this.logStream.print("Making ");
                     this.logStream.print(v8.getName());
                     this.logStream.println(" final");
                  }

                  v8.setFinal();
                  v5 = true;
               }
            }
         }

         TaskProgressReporter.onClassDone(v4, !v5);
      }

      TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.OPTIMIZATION_MAKE_FINAL);
   }
}

