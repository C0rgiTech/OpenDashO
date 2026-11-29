package com.preemptive.dasho.engine.optimize;
import com.preemptive.dasho.project.model.PrimitiveTypeReference;
import com.preemptive.dasho.support.collections.IntList;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;


import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.ClassMemberCollector;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;
import com.preemptive.dasho.support.logging.InvalidInputException;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.bytecode.constantpool.MemberRefItem;
import com.preemptive.dasho.bytecode.instructions.MethodNodeList;
import com.preemptive.dasho.bytecode.model.MethodTransformer;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.bytecode.model.ParsedMethodDescriptor;
import com.preemptive.dasho.project.model.ProjectClass;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.bytecode.constantpool.RefConstant;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.exception.DashOError;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

public class MethodCallRemovalAction
implements MethodTransformer {
    private static final Pattern classPattern = Pattern.compile(" *([^ ,]*) *");
    private Map<MethodCallEntry, ParsedMethodDescriptor> methodPattern;
    private LogPrintStream removalList;
    private ClassRepository logger;

    public MethodCallRemovalAction(ProjectConfig param1, ClassRepository param2, LogPrintStream param3) {
        this.removalList = param3;
        this.logger = param2;
        this.collectNames(param1.getExcludedClassEntries());
    }

    @Override
    public boolean shouldTransformMethod(BytecodeMethodModel param1) {
        return !this.methodPattern.isEmpty();
    }

    @Override
   public boolean apply(ClassMemberCollector param1, ClassInfo param2, BytecodeMethodModel param3, MethodNodeList param4) {
      TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.REMOVAL_METHOD_CALLS);
      boolean v5 = false;

      for (InstructionBlockList v7 : param4.getBlocks()) {
         ArrayList v8 = new ArrayList();

         for (int v9 = 0; v9 < v7.size(); v9++) {
            BytecodeInstruction v10 = v7.getEntry(v9);
            IntList v11 = v10.operands;
            var v12 = -1;
            var v13 = false;
            switch (v10.opcode) {
               case 182:
               case 183:
               case 185:
                  v13 = true;
               case 184:
               case 186:
                  v12 = v11.get(0) << 8 | v11.get(1);
            }

            if (v12 != -1) {
               var v14 = param2.getInnerClass(v12);
               if (v14 instanceof MemberRefItem) {
                  v14 = ((MemberRefItem)v14).getReference();
               }

               if (v14 instanceof RefConstant) {
                  RefConstant v15 = (RefConstant)v14;
                  String v16 = v15.getClassName();
                  String v17 = v15.getNameAndType().getKey();
                  var v18 = v15.getNameAndType().getDisplayName();
                  MethodCallRemovalAction.MethodCallEntry v19 = new MethodCallRemovalAction.MethodCallEntry(v16, v17, v18);
                  var v20 = this.methodPattern.get(v19);
                  if (v20 != null) {
                     if (!v20.isProcessed() && v20.getReturnType() != ParsedMethodDescriptor.ReturnTypeKind.VOID) {
                        this.removalList
                           .printMessage(
                              new UnsupportedFormatException(
                                 "Removing one or more non-void-return method calls, replacing result with default value (zero/false/null): " + v20
                              )
                           );
                     }

                     v20.setProcessed(true);
                     this.removalList
                        .printMessage(new InvalidInputException("Removing call to " + v20 + " from " + param2.getInternalName() + "." + param3.getOriginalName() + "()"));
                     v8.add(new MethodCallRemovalAction.MethodCallPattern(v9, v13, v20));
                  }
               }
            }
         }

         for (int var21 = v8.size() - 1; var21 >= 0; var21 += -1) {
            v5 = true;
            var var22 = (MethodCallRemovalAction.MethodCallPattern)v8.get(var21);
            int var23 = var22.classPattern;
            if (v7.getEntry(var23).isConsumed()) {
               v7.getEntry(var23++).setOpcode(0);
            } else {
               v7.removeEntry(var23);
            }

            var var24 = var22.wildcard;
            var var25 = var24.getReturnType();
            if (var25 != ParsedMethodDescriptor.ReturnTypeKind.VOID) {
               v7.setEntry(var23, BytecodeInstruction.create(var25.getTypeCode()));
            }

            if (var22.methodPattern) {
               v7.setEntry(var23, BytecodeInstruction.create(87));
            }

            for (boolean var29 : var24.getParameterMask()) {
               v7.setEntry(var23, BytecodeInstruction.create(var29 ? 88 : 87));
            }
         }
      }

      TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.REMOVAL_METHOD_CALLS);
      return v5;
   }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   private final void collectNames(List<ProjectClass> param1) {
      this.methodPattern = new HashMap<>();

      for (ProjectClass v3 : param1) {
         for (PrimitiveTypeReference v5 : v3.getMethods()) {
            if (v5.getName().startsWith("<")) {
               throw new DashOError("Constructor and class initialization methods cannot be removed: " + v5.getDescriptor() + "." + v5);
            }

            if (v5.getDescriptor().equals("**")) {
               throw new DashOError("Wildcard method call removal is no longer supported: " + v5.getDescriptor() + "." + v5);
            }

            try {
               var v6 = this.logger.findClass(v5.getDescriptor());
               var v7 = v6.getRenamedName();
               if (v7 == null) {
                  v7 = v5.getInternalName();
               }

               var v8 = this.parsePattern(v5.getSignature());
               var v9 = v6.findFields(v5.getName(), v8);
               if (v9.isEmpty()) {
                  throw new DashOError("Unable to find method call to remove: " + v5.getDescriptor() + "." + v5);
               }

               for (BytecodeMethodModel v11 : v9) {
                  var v12 = v11.getRenamedName();
                  if (v12 == null) {
                     v12 = v5.getName();
                  }

                  var v13 = v11.getDescriptorText();
                  this.methodPattern.put(new MethodCallRemovalAction.MethodCallEntry(v7, v12, v13), new ParsedMethodDescriptor(v6, v11, v8));
               }
            } catch (com.preemptive.exception.DashOException var14) {
               throw new DashOError("Unable to find class containing method call to remove: " + v5.getDescriptor() + "." + v5, var14);
            }
         }
      }
   }

    private final String parsePattern(String param1) {
        return classPattern.matcher(param1).replaceAll("$1");
    }

    public static final class MethodCallEntry {
        private final String className;
        private final String methodName;
        private final String descriptor;

        public MethodCallEntry(@NonNull String param1, @NonNull String param2, @NonNull String param3) {
            this.className = param1;
            this.methodName = param2;
            this.descriptor = param3;
        }

        public boolean equals(Object param1) {
            if (this == param1) {
                return true;
            }
            if (param1 == null) return false;
            if (this.getClass() != param1.getClass()) {
                return false;
            }
            MethodCallEntry v2 = (MethodCallEntry)param1;
            if (!Objects.equals(this.className, v2.className)) return false;
            if (!Objects.equals(this.methodName, v2.methodName)) return false;
            if (!Objects.equals(this.descriptor, v2.descriptor)) return false;
            return true;
        }

        public int hashCode() {
            return Objects.hash(this.className, this.methodName, this.descriptor);
        }
    }

    private static class MethodCallPattern {
        private final int classPattern;
        private final boolean methodPattern;
        private final ParsedMethodDescriptor wildcard;

        public MethodCallPattern(int param1, boolean param2, ParsedMethodDescriptor param3) {
            this.classPattern = param1;
            this.methodPattern = param2;
            this.wildcard = param3;
        }

        public static /* synthetic */ int compareTo(MethodCallPattern param0) {
            return param0.classPattern;
        }

        public static /* synthetic */ ParsedMethodDescriptor match(MethodCallPattern param0) {
            return param0.wildcard;
        }

        public static /* synthetic */ boolean matches(MethodCallPattern param0) {
            return param0.methodPattern;
        }
    }
}
