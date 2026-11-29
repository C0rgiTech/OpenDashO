package com.preemptive.dasho.engine.optimize;

import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.ClassMemberCollector;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.project.rules.LoggedProjectTask;
import com.preemptive.dasho.bytecode.instructions.MethodNodeList;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.bytecode.constantpool.RefConstant;
import com.preemptive.dasho.engine.TaskProgressReporter;

public final class RuleDispatcher
extends LoggedProjectTask {
    private static final RuleCheck[] classChecks = new RuleCheck[]{new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.firstToken.opcode;
            if (v2 != 1 && v2 != 25 && v2 != 42 && v2 != 43 && v2 != 44) {
                if (v2 != 45) return false;
            }
            if (param1.secondToken.opcode != 87) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.firstToken.opcode;
            if (v2 != 21 && v2 != 26 && v2 != 27 && v2 != 28 && v2 != 29 && v2 != 2 && v2 != 3 && v2 != 4 && v2 != 5 && v2 != 6 && v2 != 7) {
                if (v2 != 8) return false;
            }
            if (param1.secondToken.opcode != 87) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.firstToken.opcode;
            if (v2 != 22 && v2 != 30 && v2 != 31 && v2 != 32 && v2 != 33 && v2 != 9) {
                if (v2 != 10) return false;
            }
            if (param1.secondToken.opcode != 88) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.firstToken.opcode;
            if (v2 != 23 && v2 != 11 && v2 != 12) {
                if (v2 != 13) return false;
            }
            if (param1.secondToken.opcode != 87) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.firstToken.opcode;
            if (v2 != 24 && v2 != 14) {
                if (v2 != 15) return false;
            }
            if (param1.secondToken.opcode != 88) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.firstToken.opcode;
            if (v2 != 16) {
                if (v2 != 17) return false;
            }
            if (param1.secondToken.opcode != 87) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.secondToken.opcode;
            if (param1.firstToken.opcode != 12) return false;
            if (v2 == 106) return true;
            if (v2 != 110) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.secondToken.opcode;
            if (param1.firstToken.opcode != 15) return false;
            if (v2 == 107) return true;
            if (v2 != 111) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            if (param1.firstToken.opcode != 145) return false;
            if (param1.secondToken.opcode != 145) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.secondToken.opcode;
            if (param1.firstToken.opcode != 146) return false;
            if (v2 == 145) return true;
            if (v2 != 146) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.secondToken.opcode;
            if (param1.firstToken.opcode != 147) return false;
            if (v2 == 145) return true;
            if (v2 == 146) return true;
            if (v2 != 147) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            return param1.firstToken.opcode == 133 && param1.secondToken.opcode == 136;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.firstToken.opcode;
            if (v2 != 95 && v2 != 116 && v2 != 117 && v2 != 118) {
                if (v2 != 119) return false;
            }
            if (v2 != param1.secondToken.opcode) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.secondToken.opcode;
            if (param1.firstToken.opcode != 9) return false;
            if (v2 == 105) return true;
            if (v2 != 127) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.firstToken.setOpcode(88);
            param1.secondToken.setOpcode(9);
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.secondToken.opcode;
            if (param1.firstToken.opcode != 9) return false;
            if (v2 == 129) return true;
            if (v2 != 131) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.secondToken.opcode;
            return param1.firstToken.opcode == 10 && (v2 == 105 || v2 == 109);
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            return param1.firstToken.opcode == 10 && param1.secondToken.opcode == 113;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.firstToken.setOpcode(88);
            param1.secondToken.setOpcode(9);
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            if (param1.firstToken.opcode != 2) return false;
            if (param1.secondToken.opcode != 108) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.firstToken.setOpcode(116);
            param1.setPosition(1);
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            if (param1.firstToken.opcode != 2) return false;
            if (param1.secondToken.opcode != 128) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.firstToken.setOpcode(87);
            param1.secondToken.setOpcode(2);
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            if (param1.firstToken.opcode != 2) return false;
            if (param1.secondToken.opcode != 126) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.secondToken.opcode;
            if (param1.firstToken.opcode != 3) return false;
            if (v2 == 128) return true;
            if (v2 == 130) return true;
            if (v2 == 120) return true;
            if (v2 == 122) return true;
            if (v2 == 124) return true;
            if (v2 == 121) return true;
            if (v2 == 123) return true;
            if (v2 != 125) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            return param1.firstToken.opcode == 3 && param1.secondToken.opcode == 126;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.firstToken.setOpcode(87);
            param1.secondToken.setOpcode(3);
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            if (param1.firstToken.opcode != 4) return false;
            if (param1.secondToken.opcode != 108) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.reset();
            param1.reset();
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            if (param1.firstToken.opcode != 4) return false;
            if (param1.secondToken.opcode != 112) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.firstToken.setOpcode(87);
            param1.secondToken.setOpcode(3);
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.firstToken.opcode;
            if (v2 != 25 && v2 != 42 && v2 != 43 && v2 != 44) {
                if (v2 != 45) return false;
            }
            if (param1.secondToken.opcode != 180) return false;
            if (!param1.isFlagSet(3)) return false;
            if (!param1.tokenAt(2).equalsInstruction(param1.firstToken)) return false;
            if (!param1.tokenAt(3).equalsInstruction(param1.secondToken)) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            char v2 = ((RefConstant)param1.secondToken.constant).getNameAndType().getDescriptor().getValue().charAt(0);
            param1.tokenAt(2).setOpcode(v2 == 'D' || v2 == 'J' ? 92 : 89);
            param1.setPosition(3);
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            if (param1.firstToken.opcode == 178) {
                return param1.isExhausted();
            }
            return false;
        }

        @Override
        public void apply(RuleContext param1) {
            char v2 = ((RefConstant)param1.secondToken.constant).getNameAndType().getDescriptor().getValue().charAt(0);
            int v3 = v2 != 'D' && v2 != 'J' ? 89 : 92;
            int v4 = param1.secondIndex;
            while (v4 > 0) {
                param1.tokenAt(v4).setOpcode(v3);
                v4 += -1;
            }
            return;
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.firstToken.opcode;
            if (v2 != 23 && v2 != 34 && v2 != 35 && v2 != 36 && v2 != 37 && v2 != 21 && v2 != 26 && v2 != 27 && v2 != 28 && v2 != 29 && v2 != 16 && v2 != 17 && v2 != 18 && v2 != 19) {
                return false;
            }
            return param1.isExhausted();
        }

        @Override
        public void apply(RuleContext param1) {
            int v2 = param1.secondIndex;
            while (v2 > 0) {
                param1.tokenAt(v2).setOpcode(89);
                v2 += -1;
            }
            return;
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.firstToken.opcode;
            if (v2 == 24 || v2 == 38 || v2 == 39 || v2 == 40 || v2 == 41 || v2 == 22 || v2 == 30 || v2 == 31 || v2 == 32 || v2 == 33 || v2 == 20) {
                return param1.isExhausted();
            }
            return false;
        }

        @Override
        public void apply(RuleContext param1) {
            int v2 = param1.secondIndex;
            while (v2 > 0) {
                param1.tokenAt(v2).setOpcode(92);
                v2 += -1;
            }
            return;
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            if (param1.firstToken.opcode != 5) return false;
            if (param1.secondToken.opcode != 104) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.firstToken.setOpcode(4);
            param1.secondToken.setOpcode(120);
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            if (param1.firstToken.opcode != 7) return false;
            if (param1.secondToken.opcode != 104) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            param1.firstToken.setOpcode(5);
            param1.secondToken.setOpcode(120);
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            if (param1.firstToken.opcode != 16) return false;
            if (param1.secondToken.opcode != 104) return false;
            int v2 = param1.firstToken.getFirstOperand();
            if (v2 == 8) return true;
            if (v2 == 16) return true;
            if (v2 == 32) return true;
            if (v2 != 64) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            switch (param1.firstToken.getFirstOperand()) {
                case 16: {
                    param1.firstToken.setOpcode(7);
                    break;
                }
                case 32: {
                    param1.firstToken.setOpcode(8);
                    break;
                }
                case 64: {
                    param1.firstToken.setOperand(0, 6);
                    break;
                }
                default: {
                    throw new IllegalArgumentException();
                }
                case 8: {
                    param1.firstToken.setOpcode(6);
                }
            }
            param1.secondToken.setOpcode(120);
        }
    }, new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            if (param1.firstToken.opcode != 17) return false;
            if (param1.secondToken.opcode != 104) return false;
            int v2 = param1.firstToken.getShortOperand();
            if (v2 == 128) return true;
            if (v2 == 256) return true;
            if (v2 == 512) return true;
            if (v2 == 1024) return true;
            if (v2 == 2048) return true;
            if (v2 == 4096) return true;
            if (v2 == 8192) return true;
            if (v2 != 16384) return false;
            return true;
        }

        @Override
        public void apply(RuleContext param1) {
            switch (param1.firstToken.getShortOperand()) {
                case 16384: {
                    param1.firstToken.setOpcodeAndOperand(16, 14);
                    break;
                }
                case 128: {
                    param1.firstToken.setOpcodeAndOperand(16, 7);
                    break;
                }
                default: {
                    throw new IllegalArgumentException();
                }
                case 1024: {
                    param1.firstToken.setOpcodeAndOperand(16, 10);
                    break;
                }
                case 8192: {
                    param1.firstToken.setOpcodeAndOperand(16, 13);
                    break;
                }
                case 2048: {
                    param1.firstToken.setOpcodeAndOperand(16, 11);
                    break;
                }
                case 4096: {
                    param1.firstToken.setOpcodeAndOperand(16, 12);
                    break;
                }
                case 256: {
                    param1.firstToken.setOpcodeAndOperand(16, 8);
                    break;
                }
                case 512: {
                    param1.firstToken.setOpcodeAndOperand(16, 9);
                }
            }
            param1.secondToken.setOpcode(120);
        }
    }};
    private static final RuleCheck[] memberChecks = new RuleCheck[]{new RuleCheck(){

        @Override
        public boolean matches(RuleContext param1) {
            int v2 = param1.firstToken.opcode;
            if (v2 != 25 && v2 != 42 && v2 != 43 && v2 != 44 && v2 != 45) {
                return false;
            }
            return param1.isExhausted();
        }

        @Override
        public void apply(RuleContext param1) {
            for (int v2 = param1.secondIndex; v2 > 0; v2 += -1) {
                param1.tokenAt(v2).setOpcode(89);
            }
        }
    }};

    public RuleDispatcher(ProjectConfig param1, LogPrintStream param2) {
        super(param1, param2);
    }

    @Override
    public boolean apply(ClassMemberCollector param1, ClassInfo param2, BytecodeMethodModel param3, MethodNodeList param4) {
        TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.OPTIMIZATION);
        RuleContext v6 = new RuleContext(classChecks);
        RuleContext v7 = new RuleContext(memberChecks);
        for (InstructionBlockList v9 : param4.getBlocks()) {
            v6.setInput(v9);
            v7.setInput(v9);
        }
        int v5 = v6.firstIndex + v7.firstIndex;
        if (v5 != 0 && this.logStream.isVerboseEnabled()) {
            this.logStream.print("Performed ");
            this.logStream.print(v5);
            this.logStream.print(" optimization");
            this.logStream.print(v5 > 1 ? "s on " : " on ");
            this.logStream.println(param3.getName());
        }
        boolean v8 = v5 != 0;
        TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.OPTIMIZATION);
        return v8;
    }

    private static interface RuleCheck {
        public boolean matches(RuleContext var1);

        public void apply(RuleContext var1);
    }

    private static class RuleContext {
        private final RuleCheck[] checks;
        private final int flags;
        private InstructionBlockList input;
        public int position;
        public BytecodeInstruction firstToken;
        public BytecodeInstruction secondToken;
        public int firstIndex;
        private int secondIndex;

        public RuleContext(RuleCheck[] param1) {
            this.checks = param1;
            this.flags = param1.length;
        }

        public final void setInput(InstructionBlockList param1) {
            this.input = param1;
            this.firstIndex = 0;
            this.position = 0;
            while (this.position < this.input.size() - 1) {
                this.firstToken = this.input.getEntry(this.position);
                this.secondToken = this.input.getEntry(this.position + 1);
                boolean v2 = true;
                int v3 = 0;
                while (v2 && v3 < this.flags) {
                    RuleCheck v4 = this.checks[v3++];
                    this.secondIndex = 0;
                    if (!v4.matches(this)) continue;
                    v2 = false;
                    ++this.firstIndex;
                    v4.apply(this);
                    if (this.position <= 0) continue;
                    --this.position;
                }
                if (!v2) continue;
                ++this.position;
            }
        }

        public final void reset() {
            this.input.removeEntry(this.position);
        }

        public final void setPosition(int param1) {
            this.input.removeEntry(this.position + param1);
        }

        public final BytecodeInstruction tokenAt(int param1) {
            return this.input.getEntry(this.position + param1);
        }

        public final boolean isFlagSet(int param1) {
            if (this.position + param1 >= this.input.size()) return false;
            return true;
        }

        public final boolean hasFlag(int param1) {
            BytecodeInstruction v2 = this.tokenAt(param1++);
            int v3 = param1;
            while (this.isFlagSet(v3) && v2.equalsInstruction(this.tokenAt(v3))) {
                ++v3;
            }
            this.secondIndex = v3 - param1;
            return this.secondIndex > 0;
        }

        public final boolean isExhausted() {
            return this.hasFlag(0);
        }
    }
}
