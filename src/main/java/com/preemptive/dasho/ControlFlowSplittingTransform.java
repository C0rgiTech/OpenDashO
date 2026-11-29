package com.preemptive.dasho;

import com.preemptive.dasho.AbstractLocalVariableRemover;
import com.preemptive.dasho.AccessFlags;
import com.preemptive.dasho.AsmType;
import com.preemptive.dasho.BlockFrameBuilder;
import com.preemptive.dasho.BlockReference;
import com.preemptive.dasho.BytecodeInstruction;
import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassMemberCollector;
import com.preemptive.dasho.CodeAttribute2;
import com.preemptive.dasho.ConstantFactory;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.DexTypeInstructionFactory;
import com.preemptive.dasho.InstructionBlockList;
import com.preemptive.dasho.IntegerConstant;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.LookupSwitchReader;
import com.preemptive.dasho.MethodNodeList;
import com.preemptive.dasho.MethodrefConstant;
import com.preemptive.dasho.MutableBoolean;
import com.preemptive.dasho.NameAndTypeConstant;
import com.preemptive.dasho.NameUsageCollector;
import com.preemptive.dasho.OperandStack;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.RangeRandomizer;
import com.preemptive.dasho.RefConstant;
import com.preemptive.dasho.StringConstant;
import com.preemptive.dasho.TaskProgressReporter;
import com.preemptive.dasho.UnsupportedFormatException;
import com.preemptive.dasho.WildcardTypeReference;
import com.preemptive.exception.DashOError;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ControlFlowSplittingTransform
extends AbstractLocalVariableRemover {
    private final SplittingMode mode;
    private final int splitCount;
    private final BlockSplitter splitter;

    public ControlFlowSplittingTransform(ProjectConfig param1, LogPrintStream param2) {
        super(param1, param2);
        this.mode = param1.isKeepRunnableNamesEnabled() ? SplittingMode.DALVIK_COMPATIBLE : SplittingMode.LOOP_SPLIT_ALT;
        this.splitCount = param1.getEmulatorCheckLevel();
        this.splitter = new BlockSplitter();
    }

    @Override
    public boolean shouldTransformMethod(BytecodeMethodModel param1) {
        if (!super.shouldTransformMethod(param1)) {
            return false;
        }
        CodeAttribute2 v2 = param1.getAttributes();
        if (v2.getCode().length > Short.MAX_VALUE || v2.getMaxLocals() > 253) {
            this.log.printMessage(new UnsupportedFormatException("Block Splitting skipped on large method: " + param1.getNameWithPrefix(true)));
            return false;
        }
        if (param1.isEmpty()) return false;
        if (!param1.isStatic()) return true;
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public boolean apply(ClassMemberCollector param1, ClassInfo param2, BytecodeMethodModel param3, MethodNodeList param4) {
        block4: {
            boolean v52;
            block5: {
                TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.SPLITTING_CONTROL_FLOW);
                this.splitter.reset();
                {
                    Object v6;
                    if (param4.isEmpty()) {
                        v52 = false;
                        break block4;
                    }
                    v52 = this.needsSplitting(param3, param4);
                    if (!v52) break block5;
                    if (this.log.isVerboseEnabled()) {
                        Object[] objectArray = new Object[2];
                        objectArray[0] = this.mode.dalvikCompatible ? " (Dalvik Compatible)" : "";
                        objectArray[1] = param3.getName();
                        v6 = String.format("Control Flow Splitting%s active for %s", objectArray);
                        if (this.log.isEnabled()) {
                            int v7 = this.splitter.getSplitCount() + 1;
                            v6 = (String)v6 + String.format("(split %d times)", v7);
                        }
                        this.log.println((String)v6);
                    }
                    v6 = new BlockFrameBuilder(param3, param4);
                    ((BlockFrameBuilder)v6).hasFailed();
                    param3.getAttributes().setMaxStack(((BlockFrameBuilder)v6).getMaxStack());
                }
            }
            TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.SPLITTING_CONTROL_FLOW);
            return v52;
        }
        TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.SPLITTING_CONTROL_FLOW);
        return false;
    }

   private final boolean needsSplitting(BytecodeMethodModel param1, MethodNodeList param2) {
      final Map<InstructionBlockList, NameUsageCollector> v3 = new HashMap<InstructionBlockList, NameUsageCollector>();
      final Map<Integer, AsmType> v4 = new HashMap<Integer, AsmType>();
      final MutableBoolean v5 = new MutableBoolean(false);
      (new BlockFrameBuilder(param1, param2) {
         public int splitCount = 0;
         public int[] splitRegisters;
         public AsmType instructionList = null;

         @Override
         public void visitStart() {
            super.visitStart();
            this.visitEnd();
         }

         private final void visitEnd() {
            this.splitRegisters = new int[this.method.getAttributes().getMaxLocals()];
         }

         @Override
         public void visitInstruction(InstructionBlockList param1) {
            this.splitCount = 0;
            this.visitEnd();
            var v2 = new NameUsageCollector(ControlFlowSplittingTransform.this.mode);
            v3.put(param1, v2);
            super.visitInstruction(param1);
         }

         @Override
         public boolean handleInstruction(InstructionBlockList param1, BytecodeInstruction param2x, OperandStack param3) {
            if (param2x.isStoreInstruction()) {
               int v4x = param2x.getStoreKind();
               AsmType v5x = param2x.getOperandType();
               if (v5x instanceof WildcardTypeReference && this.instructionList != null) {
                  v5x = this.instructionList;
               }

               AsmType v6 = (AsmType)v4.get(v4x);
               if (v6 != null) {
                  if (v6 != v5x) {
                     v5.setValue(true);
                     v4.put(v4x, v5x);
                     this.splitRegisters[v4x] = 0;
                  }
               } else {
                  v4.put(v4x, v5x);
               }

               if (v5x.getTypeChar() == '*') {
                  ((NameUsageCollector)v3.get(param1)).addLineNumber(v4x);
               }

               if (this.splitRegisters[v4x] == 0) {
                  this.splitRegisters[v4x] = this.splitCount;
                  ((NameUsageCollector)v3.get(param1)).addFirstSite(v4x, this.splitCount, v5x);
               }
            } else if (param2x.isLoadInstruction()) {
               int var10 = param2x.getLoadKind();
               AsmType var12 = param2x.getOperandType();
               ((NameUsageCollector)v3.get(param1)).addSite(var10, this.splitCount, var12);
            } else if (ControlFlowSplittingTransform.this.mode.dalvikCompatible && param2x.isInvokeInstruction()) {
               NameAndTypeConstant var11 = ((RefConstant)param2x.constant).getNameAndType();

               for (AsmType v9 : AsmType.getArgumentTypes(var11.getDescriptor().getValue())) {
                  if (v9 == AsmType.BOOLEAN_TYPE || v9 == AsmType.SHORT_TYPE || v9 == AsmType.CHAR_TYPE || v9 == AsmType.BYTE_TYPE) {
                     ((NameUsageCollector)v3.get(param1)).setEnabled(true);
                     break;
                  }
               }
            }

            switch (param2x.opcode) {
               case 3:
               case 4:
                  param3 = param3.copy();
                  param3.popSecond();
                  param3.push(AsmType.BOOLEAN_TYPE);
               default:
                  ((NameUsageCollector)v3.get(param1)).addMethodName(param3);
                  this.splitCount++;
                  this.instructionList = param3.getMaxSize() > 0 ? param3.peek() : null;
                  return super.handleInstruction(param1, param2x, param3);
            }
         }
      }).hasFailed();
      return !this.mode.splitLoops && v5.isTrue() ? false : this.needsSplittingWithMap(param1, param2, v3);
   }

   private final boolean needsSplittingWithMap(BytecodeMethodModel param1, MethodNodeList param2, Map<InstructionBlockList, NameUsageCollector> param3) {
      boolean v4 = false;

      for (int v5 = 0; v5 < param2.size(); v5++) {
         var v6 = param2.get(v5);
         if (v6 instanceof MethodNodeList) {
            if (this.needsSplittingWithMap(param1, (MethodNodeList)v6, param3)) {
               v4 = true;
            }
         } else if (v6 instanceof InstructionBlockList) {
            var v7 = (InstructionBlockList)v6;
            var v8 = (NameUsageCollector)param3.get(v7);
            if (v8 != null) {
               if (v8.getNameCount() != v7.size()) {
                  throw new DashOError(
                     String.format(
                        "Internal inconsistency: stack metadata mismatch in: %s. You can try working around this issue by excluding this method from Control Flow. Please contact support.",
                        param1.getDisplayName()
                     )
                  );
               }

               var v9 = this.generateSplitCode(param2, v7, param1, v8);
               if (v9 != null && !v9.isEmpty()) {
                  for (InstructionBlockList v11 : v9) {
                     param2.insertAt(++v5, v11);
                  }

                  v4 = true;
               }
            }
         }
      }

      return v4;
   }

   private final List<InstructionBlockList> generateSplitCode(
      MethodNodeList param1, InstructionBlockList param2, BytecodeMethodModel param3, NameUsageCollector param4
   ) {
      if (param4 == null) {
         return null;
      } else if (this.mode.splitSwitches && param2.size() < (this.splitCount << 1) + 3) {
         return null;
      } else if (this.mode.dalvikCompatible && param4.isEnabled()) {
         return null;
      } else {
         List<Integer> v5 = param4.getSitesAt(this.splitCount);
         int v6 = v5.size();
         if (v6 < 3) {
            return null;
         } else {
            int v7 = param2.size();
            var v8 = new ArrayList();
            int v9 = (Integer)v5.get(0) + 1;
            int v10 = Math.min(v6 - 1, 257);

            for (int v11 = 1; v11 < v10; v11++) {
               int v12 = (Integer)v5.get(v11) + 1;
               var v13 = new InstructionBlockList(param1);
               v8.add(v13);
               v13.setEntries(param2.getEntries().subList(v9, v12));
               v9 = v12;
            }

            var var14 = new InstructionBlockList(param1);
            var14.setEntries(param2.getEntries().subList(v9, v7));
            param2.moveEntry((Integer)v5.get(0) + 1, v7);
            v8.add(var14);
            switch (this.mode) {
               case SIMPLE_BLOCKS:
               case SIMPLE:
                  this.applyFirstSplit(param3, param1, v8);
                  break;
               case LOOP_SPLIT:
                  this.applySplits(param3, param1, v8);
                  break;
               case LOOP_SPLIT_ALT:
               case DALVIK_COMPATIBLE:
                  this.collectBlocks(param3, param1, v8, v5, param4);
            }

            return v8;
         }
      }
   }

    private final void applyFirstSplit(BytecodeMethodModel param1, MethodNodeList param2, List<InstructionBlockList> param3) {
        if (ControlFlowSplittingTransform.isCandidate(param1)) {
            return;
        }
        InstructionBlockList v4 = new InstructionBlockList(param2);
        int v5 = param3.size();
        IntegerConstant v6 = ConstantFactory.createIntegerConstant(v5 - 2);
        IntegerConstant v7 = ConstantFactory.createIntegerConstant(-1);
        int v8 = param1.getAttributes().getMaxLocals();
        param1.getAttributes().setMaxLocals(v8 + 1);
        v4.addEntry(BytecodeInstruction.create(19).withConstant(v7));
        v4.addEntry(BytecodeInstruction.create(54).withOperandByte(v8));
        InstructionBlockList v9 = new InstructionBlockList(param2);
        v9.addEntry(BytecodeInstruction.create(132).withOperandByte(v8).withOperand(1, 1));
        v9.addEntry(BytecodeInstruction.create(21).withOperandByte(v8));
        v9.addEntry(BytecodeInstruction.create(19).withConstant(v6));
        v9.addEntry(BytecodeInstruction.create(163).withLabel(param3.get(param3.size() - 1)));
        InstructionBlockList v10 = new InstructionBlockList(param2);
        v10.addEntry(BytecodeInstruction.create(21).withOperandByte(v8));
        ArrayList<InstructionBlockList> v11 = new ArrayList<InstructionBlockList>();
        v11.add(param3.get(v5 - 2));
        for (int v12 = 0; v12 < v5 - 2; ++v12) {
            InstructionBlockList v13 = param3.get(v12);
            v11.add(v13);
            v13.addEntry(BytecodeInstruction.create(167).withLabel(v9));
        }
        LookupSwitchReader v12 = new LookupSwitchReader(170, 0);
        v12.writeSwitchPayload(v11, 0, v11.size() - 2);
        v10.addEntry(v12);
        param3.add(0, v4);
        param3.add(1, v9);
        param3.add(2, v10);
    }

    private final void applySplits(BytecodeMethodModel param1, MethodNodeList param2, List<InstructionBlockList> param3) {
        if (ControlFlowSplittingTransform.isCandidate(param1)) {
            return;
        }
        int v4 = param3.size();
        param3.add(0, this.splitter.createSplitInstructions(param1, param2));
        int v5 = 1;
        while (v5 < v4 - 1) {
            InstructionBlockList v6 = param3.get(v5);
            v6.addEntry(BytecodeInstruction.create(132).withOperandByte(this.splitter.getRegisterCount()).withOperand(1, 1));
            InstructionBlockList v7 = new InstructionBlockList(param2);
            v7.addEntry(BytecodeInstruction.create(21).withOperandByte(this.splitter.getRegisterCount()));
            ArrayList<InstructionBlockList> v8 = new ArrayList<InstructionBlockList>();
            v8.add(v6);
            v8.add(v6);
            LookupSwitchReader v9 = new LookupSwitchReader(170, 0);
            v9.writeSwitchPayload(v8, 0, 0);
            v7.addEntry(v9);
            param3.add(v5++, v7);
            ++v4;
            ++v5;
        }
        return;
    }

   private final void collectBlocks(
      BytecodeMethodModel param1, MethodNodeList param2, List<InstructionBlockList> param3, List<Integer> param4, NameUsageCollector param5
   ) {
      if (!isCandidate(param1)) {
         if (param3.size() >= 2) {
            ArrayList<BytecodeInstruction> v6 = new ArrayList<BytecodeInstruction>();
            param3.add(0, this.splitter.createSplitInstructions(param1, param2));
            var v7 = new BlockReference(new InstructionBlockList(param2));
            int v8 = 0;
            int v9 = 1;

            for (int v10 = 0; v9 < param3.size() - 1; v10++) {
               var v11 = (InstructionBlockList)param3.get(v9);
               int v12 = (Integer)param4.get(v10);
               int v13 = (Integer)param4.get(v10 + 1);
               if (!param5.hasFirstSites() && !param5.hasSites()) {
                  var v14 = new InstructionBlockList(param2);
                  v14.collectEntries(DexTypeInstructionFactory.newObjectInstructions());
                  var v15 = param5.getName(v12);
                  var v16 = param5.getName(v13);
                  var v17 = new ArrayList();
                  if (!v15.equals(v16)) {
                     v17.addAll(DexTypeInstructionFactory.forTypePair(v15, v16));
                  }

                  boolean v18 = false;
                  if (param5.hasFirstSites()) {
                     v18 = true;
                  }

                  if (param5.hasSites()) {
                     v18 = true;
                  }

                  if (v18) {
                     v7.setBlock(v11);
                     v7 = new BlockReference(new InstructionBlockList(param2));
                  } else {
                     v14.collectEntries(v17);
                     var v19 = v7.getBlock();
                     v7 = new BlockReference(new InstructionBlockList(param2));
                     this.splitter.addSplit(v11, v14, v19);
                     var v20 = BytecodeInstruction.create(167).withLocalVariable(v7);
                     v6.add(v20);
                     v14.addEntry(v20);
                     param3.add(v9++, v19);
                     param3.add(v9++, v14);
                     if (++v8 >= 256) {
                        v9++;
                        break;
                     }
                  }
               } else {
                  v7.setBlock(v11);
                  v7 = new BlockReference(new InstructionBlockList(param2));
               }

               v9++;
            }

            if (v9 < param3.size()) {
               v7.setBlock((InstructionBlockList)param3.get(v9));
            } else if (!param3.isEmpty()) {
               v7.setBlock((InstructionBlockList)param3.get(param3.size() - 1));
            }

            for (BytecodeInstruction var23 : v6) {
               if (var23.getPayload() instanceof BlockReference) {
                  var23.setLabelPayload(((BlockReference)var23.getPayload()).getBlock());
               }
            }
         }
      }
   }

    private static boolean isCandidate(BytecodeMethodModel param0) {
        if (param0 == null) return false;
        if (param0.getNestMember() == null) {
            return false;
        }
        if (!((AccessFlags)param0.getNestMember()).isBridge()) {
            if (!"java/lang/Enum".equals(param0.getNestMember().getSuperClassRef())) return false;
        }
        boolean bl = true;
        boolean v1 = bl;
        if (!v1) {
            return false;
        }
        String v2 = param0.computeOriginalName();
        if ("<clinit>".equals(v2)) return true;
        if (v2.startsWith("$values")) return true;
        return false;
    }

    private static class BlockSplitter {
        private int splitRegister;
        private int endRegister;
        private String labelName;
        private StringConstant zeroRegister;
        private StringConstant labelRegister;
        public boolean firstSplit = true;
        private int splitCount;

        private BlockSplitter() {
        }

        private final int getRegisterCount() {
            return this.splitRegister;
        }

        private final int getSplitCount() {
            return this.splitCount;
        }

        private final InstructionBlockList createSplitInstructions(BytecodeMethodModel param1, MethodNodeList param2) {
            this.firstSplit = true;
            InstructionBlockList v3 = new InstructionBlockList(param2);
            IntegerConstant v4 = ConstantFactory.createIntegerConstant(-1);
            if (this.splitRegister < 0) {
                this.splitRegister = param1.getAttributes().getMaxLocals();
                this.endRegister = this.splitRegister + 1;
                param1.getAttributes().setMaxLocals(this.splitRegister + 2);
            }
            v3.addEntry(BytecodeInstruction.create(19).withConstant(v4));
            v3.addEntry(BytecodeInstruction.create(54).withOperandByte(this.splitRegister));
            this.zeroRegister = ConstantFactory.createTypeConstant("0");
            this.labelRegister = ConstantFactory.createTypeConstant(this.labelName);
            if (this.firstSplit) {
                v3.addEntry(BytecodeInstruction.create(19).withConstant(this.zeroRegister));
                v3.addEntry(BytecodeInstruction.create(132).withOperandByte(this.splitRegister).withOperand(1, 1));
            } else {
                v3.addEntry(BytecodeInstruction.create(19).withConstant(this.labelRegister));
            }
            v3.addEntry(BytecodeInstruction.create(58).withOperandByte(this.endRegister));
            return v3;
        }

        private final void reset() {
            this.splitRegister = -1;
            this.endRegister = -1;
            this.labelName = String.valueOf(RangeRandomizer.nextInt(1, 43));
            this.splitCount = 0;
        }

        private final List<BytecodeInstruction> getSplits() {
            ArrayList<BytecodeInstruction> v1 = new ArrayList<BytecodeInstruction>();
            if (this.firstSplit) {
                v1.add(BytecodeInstruction.create(25).withOperandByte(this.endRegister));
                ClassConstant2 v2 = ConstantFactory.createClassConstant("java/lang/Integer");
                NameAndTypeConstant v3 = ConstantFactory.createNameAndTypeConstant("parseInt", "(Ljava/lang/String;)I");
                ConstantPoolItem v4 = new MethodrefConstant(v2, v3).canonicalize();
                v1.add(BytecodeInstruction.create(184).withConstant(v4));
            } else {
                v1.add(BytecodeInstruction.create(21).withOperandByte(this.splitRegister));
            }
            return v1;
        }

        private final void addSplit(InstructionBlockList param1, InstructionBlockList param2, InstructionBlockList param3) {
            ++this.splitCount;
            param3.collectEntries(this.getSplits());
            ArrayList<InstructionBlockList> v4 = new ArrayList<InstructionBlockList>();
            if (this.firstSplit) {
                v4.add(param2);
                v4.add(param1);
                param1.addEntry(BytecodeInstruction.create(132).withOperandByte(this.splitRegister).withOperand(1, RangeRandomizer.nextInt(2, 16)));
                param1.addEntry(BytecodeInstruction.create(19).withConstant(this.labelRegister));
            } else {
                v4.add(param1);
                v4.add(param2);
                param1.addEntry(BytecodeInstruction.create(3));
                param1.addEntry(BytecodeInstruction.create(54).withOperandByte(this.splitRegister));
                param1.addEntry(BytecodeInstruction.create(19).withConstant(this.zeroRegister));
            }
            param1.addEntry(BytecodeInstruction.create(58).withOperandByte(this.endRegister));
            LookupSwitchReader v5 = new LookupSwitchReader(170, 0);
            v5.writeSwitchPayload(v4, 0, 0);
            param3.addEntry(v5);
            this.firstSplit = !this.firstSplit;
        }

        public static /* synthetic */ void addSplitOf(BlockSplitter param0, InstructionBlockList param1, InstructionBlockList param2, InstructionBlockList param3) {
            param0.addSplit(param1, param2, param3);
        }
    }

    public static enum SplittingMode {
        SIMPLE(false, false, true, false, false, false),
        SIMPLE_BLOCKS(true, false, true, false, false, false),
        LOOP_SPLIT(false, true, false, true, false, false),
        LOOP_SPLIT_ALT(false, true, false, true, false, false),
        DALVIK_COMPATIBLE(false, true, false, true, false, true);

        public final boolean splitBlocks;
        public final boolean splitLoops;
        public final boolean splitBranches;
        public final boolean splitSwitches;
        public final boolean legacyMode;
        public final boolean dalvikCompatible;

        private SplittingMode(boolean param3, boolean param4, boolean param5, boolean param6, boolean param7, boolean param8) {
            this.splitBlocks = param3;
            this.splitLoops = param4;
            this.splitBranches = param5;
            this.splitSwitches = param6;
            this.legacyMode = param7;
            this.dalvikCompatible = param8;
        }
    }

}
