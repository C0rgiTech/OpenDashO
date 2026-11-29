package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeInstruction;
import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassMemberCollector;
import com.preemptive.dasho.InstructionBlockList;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.LoggedProjectTask;
import com.preemptive.dasho.MethodNodeList;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.TaskProgressReporter;

public final class FinalMemberTransformer
extends LoggedProjectTask {
    public FinalMemberTransformer(ProjectConfig param1, LogPrintStream param2) {
        super(param1, param2);
    }

    @Override
    public boolean apply(ClassMemberCollector param1, ClassInfo param2, BytecodeMethodModel param3, MethodNodeList param4) {
        TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.OPTIMIZATION);
        boolean v5 = false;
        for (InstructionBlockList v7 : param4.getBlocks()) {
            v5 |= this.shouldTransform(v7);
        }
        TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.OPTIMIZATION);
        return v5;
    }

    private final boolean shouldTransform(InstructionBlockList param1) {
        boolean v2 = false;
        int v3 = param1.size();
        if (v3 <= 1) return v2;
        int v4 = 0;
        while (true) {
            if (v4 >= v3) {
                if (!v2) return v2;
                if (param1.size() != 0) return v2;
                param1.addEntry(BytecodeInstruction.create(0));
                return v2;
            }
            if (param1.getEntry((int)v4).opcode == 0 && !param1.getEntry(v4).isConsumed()) {
                param1.removeEntry(v4);
                v3 += -1;
                v2 = true;
                continue;
            }
            ++v4;
        }
    }
}

