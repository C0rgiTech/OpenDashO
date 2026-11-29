package com.preemptive.dasho.engine.flow;

import com.preemptive.dasho.bytecode.attributes.AbstractLocalVariableRemover;
import com.preemptive.dasho.bytecode.analysis.BlockingFuture;
import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.ClassMemberCollector;
import com.preemptive.dasho.bytecode.instructions.CodeBlock;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;
import com.preemptive.dasho.support.collections.ItemShuffler;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.bytecode.constantpool.MemberRefItem;
import com.preemptive.dasho.bytecode.instructions.MethodNodeList;
import com.preemptive.dasho.bytecode.analysis.NonBlockingFuture;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.bytecode.constantpool.RefConstant;
import com.preemptive.dasho.engine.TaskProgressReporter;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class ControlFlowJumblingPass
extends AbstractLocalVariableRemover {
    private final Random random;
    private final boolean checkBackwardsBranches;

    public ControlFlowJumblingPass(ProjectConfig param1, LogPrintStream param2, Random param3) {
        super(param1, param2);
        this.random = param3;
        this.checkBackwardsBranches = Boolean.parseBoolean(param1.getProperty("${CHECK_BACKWARDS_BRANCH}"));
    }

    @Override
    public boolean apply(ClassMemberCollector param1, ClassInfo param2, BytecodeMethodModel param3, MethodNodeList param4) {
        TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.BASIC_CONTROL_FLOW);
        if (!(param4.isEmpty() || !ControlFlowJumblingPass.canJumble(param4) || this.checkBackwardsBranches && this.hasBackwardsBranch(param3, param4))) {
            if (this.log.isVerboseEnabled()) {
                String v5 = String.format("Control Flow Jumbling active for %s", param3.getName());
                if (this.log.isEnabled()) {
                    v5 = v5 + String.format("(%d blocks available)", param4.getBlocks().size());
                }
                this.log.println(v5);
            }
            ControlFlowJumblingPass.recomputeOffsets(param4);
            if (param2.isJava7OrLater() && param3.isEmpty()) {
                this.jumbleAfterLoopEntry(param4, param2);
            } else {
                this.jumbleBlocks(param4);
            }
            if (this.checkBackwardsBranches) {
                this.checkBackwardsBranch(param3, param4);
            }
            ControlFlowJumblingPass.recomputeHandlerBlocks(param4);
            ControlFlowJumblingPass.recomputeOffsets(param4);
            TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.BASIC_CONTROL_FLOW);
            return true;
        }
        TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.BASIC_CONTROL_FLOW);
        return false;
    }

    public void checkBackwardsBranch(BytecodeMethodModel param1, MethodNodeList param2) {
        new BlockingFuture(param1, param2).awaitCompletion();
    }

    public boolean hasBackwardsBranch(BytecodeMethodModel param1, MethodNodeList param2) {
        return new NonBlockingFuture(param1, param2).isDone();
    }

    private static boolean canJumble(MethodNodeList param0) {
        CodeBlock v2;
        if (param0.size() >= 3) {
            return true;
        }
        Iterator<CodeBlock> v1 = param0.iterator();
        do {
            if (v1.hasNext()) continue;
            return false;
        } while (!((v2 = v1.next()) instanceof MethodNodeList) || !ControlFlowJumblingPass.canJumble((MethodNodeList)v2));
        return true;
    }

    private final void jumbleBlocks(MethodNodeList param1) {
        int v2 = param1.size();
        if (v2 > 3) {
            new ItemShuffler<CodeBlock>(param1, this.random).shuffleFrom(1);
        } else if (v2 == 3) {
            param1.swapEntries(1, 2);
        }
        Iterator<CodeBlock> v3 = param1.iterator();
        while (v3.hasNext()) {
            CodeBlock v4 = v3.next();
            if (!(v4 instanceof MethodNodeList)) continue;
            this.jumbleBlocks((MethodNodeList)v4);
        }
        return;
    }

    private final void jumbleAfterLoopEntry(MethodNodeList param1, ClassInfo param2) {
        int v4;
        int v3 = ControlFlowJumblingPass.findLoopEntryBlock(param1, param2);
        if (v3 == -1) {
            v3 = 0;
        }
        if ((v4 = param1.size()) > v3 + 3) {
            new ItemShuffler<CodeBlock>(param1, this.random).shuffleFrom(v3 + 1);
        } else if (v4 == v3 + 3) {
            param1.swapEntries(v3 + 1, v3 + 2);
        }
        int v5 = v3 + 1;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v5;
            }
            if (v5 >= v4) {
                return;
            }
            if (!(param1.get(v5) instanceof MethodNodeList)) continue;
            this.jumbleBlocks((MethodNodeList)param1.get(v5));
        }
    }

   private static int findLoopEntryBlock(MethodNodeList param0, ClassInfo param1) {
      int v2 = -1;
      int v3 = param0.size();

      for (int v4 = v3 - 1; v4 >= 0; v4 += -1) {
         var v5 = param0.get(v4);
         if (v5 instanceof MethodNodeList) {
            var var12 = findLoopEntryBlock((MethodNodeList)v5, param1);
            if (var12 != -1) {
               v2 = v4;
               break;
            }
         } else {
            var v6 = (InstructionBlockList)v5;

            for (BytecodeInstruction v8 : v6.getEntries()) {
               if (v8.opcode == 183) {
                  var v9 = v8.constant;
                  if (v9 instanceof MemberRefItem) {
                     v9 = ((MemberRefItem)v9).getReference();
                  }

                  if (v9 instanceof RefConstant) {
                     var v10 = (RefConstant)v9;
                     if (v10.getNameAndType().getKey().equals("<init>")) {
                        var v11 = v10.getClassName();
                        if (v11.equals(param1.getBinaryName()) || v11.equals(param1.getSuperClassRef())) {
                           return v4;
                        }
                     }
                  }
               }
            }
         }
      }

      return v2;
   }

    private static void recomputeHandlerBlocks(MethodNodeList param0) {
        InstructionBlockList v1 = null;
        List<InstructionBlockList> v2 = param0.getBlocks();
        for (int v3 = v2.size() - 1; v3 >= 0; v3 += -1) {
            InstructionBlockList v4 = v2.get(v3);
            List<BytecodeInstruction> v5 = v4.getEntries();
            int v6 = v5.size();
            BytecodeInstruction v7 = v5.get(v6 - 1);
            if (v7.opcode == 167) {
                if (v1 != null && v7.getPayload() == v1) {
                    if (v6 != 1 && !v7.isConsumed()) {
                        v4.removeEntry(v6 - 1);
                    } else {
                        v7.setOpcode(0);
                    }
                } else if (v6 >= 2 && v5.get(v6 - 2).getOpcodeInfo().description) {
                    v4.removeEntry(v6 - 1);
                    MethodNodeList v8 = v4.getOwner();
                    InstructionBlockList v9 = new InstructionBlockList(v8);
                    v9.addEntry(v7);
                    int v10 = v8.indexOf(v4);
                    v8.insertAt(v10 + 1, v9);
                }
            }
            v1 = v4;
        }
    }

    private static void recomputeOffsets(MethodNodeList param0) {
        Iterator v1 = param0.getBlocks().iterator();
        if (!v1.hasNext()) return;
        InstructionBlockList v2 = (InstructionBlockList)v1.next();
        while (v1.hasNext()) {
            InstructionBlockList v3 = (InstructionBlockList)v1.next();
            ControlFlowJumblingPass.swapBlocks(v2, v3);
            v2 = v3;
        }
        return;
    }

    private static void swapBlocks(InstructionBlockList param0, InstructionBlockList param1) {
        BytecodeInstruction v2 = param0.getLastInstruction();
        switch (v2.opcode) {
            default: {
                param0.swapEntries(v2, BytecodeInstruction.create(167).withLabel(param1));
                return;
            }
            case 167:
            case 169:
            case 170:
            case 171:
            case 172:
            case 173:
            case 174:
            case 175:
            case 176:
            case 177:
            case 191:
            case 200:
            case 210:
        }
    }
}
