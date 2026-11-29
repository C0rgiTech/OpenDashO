package com.preemptive.dasho.engine.flow;

import com.preemptive.dasho.bytecode.attributes.AbstractLocalVariableRemover;
import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;
import com.preemptive.dasho.bytecode.instructions.CodeBlock;
import com.preemptive.dasho.bytecode.instructions.MethodNodeList;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.ClassMemberCollector;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.support.logging.LogPrintStream;
import java.util.ArrayList;
import java.util.List;

/** Splits straight-line blocks and links their fragments in execution order. */
public class ControlFlowSplittingTransform extends AbstractLocalVariableRemover {
    private final int blockSize;

    public ControlFlowSplittingTransform(ProjectConfig config, LogPrintStream log) {
        super(config, log);
        blockSize = Math.max(1, config.getEmulatorCheckLevel());
    }

    @Override
    public boolean shouldTransformMethod(BytecodeMethodModel method) {
        return super.shouldTransformMethod(method) && !method.isEmpty()
            && !method.isStaticInitializer() && method.getAttributes().getCode().length < 16000;
    }

    @Override
    public boolean apply(ClassMemberCollector collector, ClassInfo owner,
                         BytecodeMethodModel method, MethodNodeList body) {
        TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.SPLITTING_CONTROL_FLOW);
        try {
            boolean changed = split(body);
            if (changed && log.isVerboseEnabled()) {
                log.println("Control Flow Splitting active for " + method.getName());
            }
            return changed;
        } finally {
            TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.SPLITTING_CONTROL_FLOW);
        }
    }

    private boolean split(MethodNodeList body) {
        boolean changed = false;
        for (int index = 0; index < body.size(); index++) {
            CodeBlock child = body.get(index);
            if (child instanceof MethodNodeList) {
                // Keep all fragments inside the original exception-handler region.
                changed |= split((MethodNodeList) child);
                continue;
            }
            InstructionBlockList original = (InstructionBlockList) child;
            List<BytecodeInstruction> instructions = original.getEntries();
            if (instructions.size() <= blockSize) { continue; }
            List<InstructionBlockList> fragments = new ArrayList<>();
            fragments.add(original);
            original.setEntries(instructions.subList(0, blockSize));
            for (int start = blockSize; start < instructions.size(); start += blockSize) {
                InstructionBlockList fragment = new InstructionBlockList(body);
                fragment.setEntries(instructions.subList(start, Math.min(start + blockSize, instructions.size())));
                fragments.add(fragment);
            }
            // Explicit edges preserve the operand stack and local-variable state.
            // Unlike the recovered dispatcher, they never invent an incoming path
            // on which a local has not yet been initialized.
            for (int i = 0; i < fragments.size() - 1; i++) {
                fragments.get(i).addEntry(BytecodeInstruction.create(167).withLabel(fragments.get(i + 1)));
            }
            // Keep entry and exit in place; reverse the interior physical layout.
            // The last fragment retains the original branch or fall-through edge.
            for (int i = fragments.size() - 2; i >= 1; i--) {
                body.insertAt(++index, fragments.get(i));
            }
            body.insertAt(++index, fragments.get(fragments.size() - 1));
            changed = true;
        }
        return changed;
    }

    /** Modes retained for stack/site metadata consumers. */
    public enum SplittingMode {
        SIMPLE(false, false, true, false, false, false),
        SIMPLE_BLOCKS(true, false, true, false, false, false),
        LOOP_SPLIT(false, true, false, true, false, false),
        LOOP_SPLIT_ALT(false, true, false, true, false, false),
        DALVIK_COMPATIBLE(false, true, false, true, false, true);

        public final boolean splitBlocks, splitLoops, splitBranches, splitSwitches, legacyMode, dalvikCompatible;

        SplittingMode(boolean blocks, boolean loops, boolean branches, boolean switches, boolean legacy, boolean dalvik) {
            splitBlocks = blocks;
            splitLoops = loops;
            splitBranches = branches;
            splitSwitches = switches;
            legacyMode = legacy;
            dalvikCompatible = dalvik;
        }
    }
}
