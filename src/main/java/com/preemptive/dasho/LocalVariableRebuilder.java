package com.preemptive.dasho;

import com.preemptive.dasho.ByteArrayReader;
import com.preemptive.dasho.BytecodeInstruction;
import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.CodeAttribute2;
import com.preemptive.dasho.ClassMemberCollector;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.DashoCommandRuntime;
import com.preemptive.dasho.InstructionBlockList;
import com.preemptive.dasho.LengthCorrectionAttribute;
import com.preemptive.dasho.LengthWindow;
import com.preemptive.dasho.LineNumberTableAttribute;
import com.preemptive.dasho.LocalVariableTableAttribute;
import com.preemptive.dasho.LocalVariableTableAttribute3;
import com.preemptive.dasho.LookupSwitchPayloadWriter;
import com.preemptive.dasho.LookupSwitchReader;
import com.preemptive.dasho.MethodDebugInfo;
import com.preemptive.dasho.MethodIdItem;
import com.preemptive.dasho.MethodNodeList;
import com.preemptive.dasho.MethodTransformer;
import com.preemptive.dasho.UnsupportedFormatException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.BiConsumer;

public final class LocalVariableRebuilder {
    private final ClassMemberCollector methodNode;
    private final BytecodeMethodModel methodModel;
    private boolean warned;
    private final MethodNodeList wordStack = new MethodNodeList(null);
    private final ArrayList<MethodDebugInfo> instructions = new ArrayList();

    public LocalVariableRebuilder(ClassMemberCollector param1, BytecodeMethodModel param2) {
        this.methodNode = param1;
        this.methodModel = param2;
    }

    private final void resolveLocalVariables() {
        RuntimeException runtimeException;
        if (this.warned) return;
        try {
            LocalVariableRebuilder localVariableRebuilder = this;
            localVariableRebuilder.rebuildFromBlocks(localVariableRebuilder.buildInstructionList());
            this.warned = true;
            return;
        }
        catch (RuntimeException v1) {
            runtimeException = new RuntimeException("While parsing " + this.methodModel.getNameWithPrefix(true), v1);
        }
        throw runtimeException;
    }

    public MethodNodeList getWordStack() {
        this.resolveLocalVariables();
        return this.wordStack;
    }

    public boolean applyLocalVariableTable(List<MethodTransformer> param1) {
        boolean v2 = false;
        Iterator<MethodTransformer> v3 = param1.iterator();
        while (v3.hasNext()) {
            MethodTransformer v4 = v3.next();
            if (!v4.shouldTransformMethod(this.methodModel)) continue;
            this.resolveLocalVariables();
            v2 |= v4.apply(this.methodNode, this.methodModel.ownerClass, this.methodModel, this.wordStack);
        }
        return v2;
    }

    public void rebuildBlocks() {
        this.resolveLocalVariables();
        this.pushWord();
        try {
            if (this.wordStack.size() <= 0) return;
            if (this.wordStack.assignOffsets(0) >= Short.MAX_VALUE) {
                this.resetWordStack();
            }
            this.wordStack.invalidateTargets();
            List v1 = this.wordStack.getBlocks();
            this.validateEntries(v1);
            this.fillGaps(v1);
            if (this.assignOffsets(v1)) return;
            this.methodModel.isAbstract();
            this.methodModel.isNative();
            return;
        }
        catch (RuntimeException v1) {
            throw new RuntimeException("While reconstructing " + this.methodModel.getNameWithPrefix(true), v1);
        }
    }

    private final void resetWordStack() {
        boolean v1;
        do {
            MethodNodeList methodNodeList = this.wordStack;
            v1 = methodNodeList.containsStack(methodNodeList);
            if (!v1) continue;
            this.wordStack.assignOffsets(0);
        } while (v1);
    }

   private static void forEachLocalVariable(List<BytecodeInstruction> param0, BiConsumer<BytecodeInstruction, List<BytecodeInstruction>> param1) {
      boolean v2 = false;

      for (BytecodeInstruction v4 : param0) {
         if (v2) {
            v4.isJumpTarget = true;
            v2 = false;
         }

         switch (v4.opcode) {
            case 168:
            case 201:
               collectLocalVariables(param1, v4, param0);
               break;
            case 194:
               v4.isJumpTarget = true;
               break;
            case 195:
               v2 = true;
               break;
            default:
               if (v4.isReservedOpcode()) {
                  collectLocalVariables(param1, v4, param0);
                  v2 = true;
               } else if (v4.isSpecialOpcode()) {
                  v2 = true;
               }
         }
      }
   }

    private static void collectLocalVariables(BiConsumer<BytecodeInstruction, List<BytecodeInstruction>> param0, BytecodeInstruction param1, List<BytecodeInstruction> param2) {
        if (param0 != null) {
            param0.accept(param1, param2);
        }
    }

    private static void addLocalVariable(List<BytecodeInstruction> param0) {
        LocalVariableRebuilder.forEachLocalVariable(param0, BytecodeInstruction::resolveJumpTarget);
    }

   public static List<Integer> mergeIntervals(List<BytecodeInstruction> param0) {
      forEachLocalVariable(param0, null);
      var v1 = new ArrayList();

      for (int v2 = 1; v2 < param0.size(); v2++) {
         var v3 = (BytecodeInstruction)param0.get(v2);
         if (v3.isJumpTarget || v3.isConsumed()) {
            v1.add(v2);
         }
      }

      return v1;
   }

    private final void reorderEntries(ArrayList<BytecodeInstruction> param1) {
        LineNumberTableAttribute v2 = this.methodModel.getAttributes().getExceptions();
        if (v2 == null || !v2.isResolved()) return;
        Iterator<BytecodeInstruction> v3 = param1.iterator();
        while (v3.hasNext()) {
            BytecodeInstruction v4 = v3.next();
            v4.setLineNumber(v2.getLineNumber(v4.offset));
        }
        return;
    }

    private final void fillGaps(List<InstructionBlockList> param1) {
        LineNumberTableAttribute v2 = this.methodModel.getAttributes().getExceptions();
        if (v2 == null) return;
        if (!v2.isResolved()) return;
        ArrayList<LineNumberTableAttribute.LineNumberEntry> v3 = new ArrayList<LineNumberTableAttribute.LineNumberEntry>();
        EntryIterator v4 = new EntryIterator(param1);
        BytecodeInstruction v5 = null;
        while (v5 == null && v4.hasNext()) {
            BytecodeInstruction v6 = (BytecodeInstruction)v4.next();
            if (v6.getLineNumber() <= 0) continue;
            v5 = v6;
        }
        if (v5 == null) {
            v3.add(new LineNumberTableAttribute.LineNumberEntry(0, v2.getFirstLine()));
        } else {
            int v6 = v5.getLineNumber();
            v3.add(new LineNumberTableAttribute.LineNumberEntry(0, v6));
            while (v4.hasNext()) {
                v5 = (BytecodeInstruction)v4.next();
                int v7 = v5.getLineNumber();
                if (v7 <= 0 || v7 == v6) continue;
                v6 = v7;
                v3.add(new LineNumberTableAttribute.LineNumberEntry(v5.offset, v6));
            }
        }
        v2.setEntries(v3);
    }

    private final boolean assignOffsets(List<InstructionBlockList> param1) {
        boolean v5;
        LocalVariableTableAttribute v2 = this.methodModel.getAttributes().getLineNumbers();
        boolean v3 = v2 != null && v2.isResolved();
        LocalVariableTableAttribute3 v4 = this.methodModel.getAttributes().getLocalVariables();
        boolean bl = v5 = v4 != null && v4.isResolved();
        if (v3 || v5) {
            EntryIterator v6 = new EntryIterator(param1);
            HashMap<Integer, BytecodeInstruction> v7 = new HashMap<Integer, BytecodeInstruction>();
            BytecodeInstruction v8 = null;
            while (v6.hasNext()) {
                v8 = (BytecodeInstruction)v6.next();
                if (v8.getOriginalOpcode() == 0) continue;
                v7.put(v8.getOriginalOpcode(), v8);
            }
            if (v8 == null) {
                return false;
            }
            int v9 = v8.offset + v8.getExpectedOperandCount();
            if (v3) {
                for (LengthWindow v11 : v2) {
                    if (!this.matchLocalVariable(v11, v7, v9)) continue;
                    return false;
                }
            }
            if (v5) {
                for (LengthWindow v11 : v4) {
                    if (!this.matchLocalVariable(v11, v7, v9)) continue;
                    return false;
                }
            }
        }
        return true;
    }

    private final boolean matchLocalVariable(LengthWindow param1, Map<Integer, BytecodeInstruction> param2, int param3) {
        int v4 = param1.getStartPc();
        int v5 = param1.getStartPc() + param1.getLength();
        if (v4 == 0) {
            v5 = param3;
        } else {
            BytecodeInstruction v6 = param2.get(v4);
            if (v6 == null) {
                this.reportMissingLocalVariable("no start");
                return true;
            }
            v4 = v6.offset;
            BytecodeInstruction v7 = null;
            int v8 = 0;
            while (v7 == null && v8 < 10) {
                v7 = param2.get(v5 - ++v8);
            }
            if (v7 == null) {
                this.reportMissingLocalVariable("no end");
                return true;
            }
            boolean v9 = false;
            if (v8 != v7.getExpectedOperandCount()) {
                this.reportMissingLocalVariable("not correct length");
                v9 = true;
            }
            if ((v5 = v7.offset + v7.getExpectedOperandCount()) > param3) {
                this.reportMissingLocalVariable("too long");
                v9 = true;
            }
            if (v4 >= v5) {
                this.reportMissingLocalVariable("ends before starts");
                return true;
            }
            if (v9) {
                return true;
            }
        }
        param1.setRange(v4, v5 - v4);
        return false;
    }

    private final void reportMissingLocalVariable(String param1) {
        DashoCommandRuntime.logger.printMessage(new UnsupportedFormatException("Unable to find correct information for local variable table entry (" + param1 + ") in " + this.methodModel.getNameWithPrefix(true) + ". Local variable tables not output."));
    }

    private final void rebuildFromBlocks(ArrayList<BytecodeInstruction> param1) {
        this.wordStack.copyRange(param1, 0, param1.size(), this.instructions);
        for (Object v3 : param1) {
            ((BytecodeInstruction)v3).remapOperands(this.wordStack);
        }
        Iterator<MethodDebugInfo> v2 = this.instructions.iterator();
        while (v2.hasNext()) {
            MethodDebugInfo v3 = v2.next();
            ((MethodDebugInfo)v3).collectLocalVariables(this.wordStack, param1);
        }
        return;
    }

    // NOTE(deobf): an adopted method model addresses constants by its own pool's slot numbers, so a
    // miss in the target pool has to fall back to the pool of the class the model came from.
    private static ConstantPoolItem lookup(ConstantPoolItem[] param0, ConstantPoolItem[] param1, int param2) {
        if (param2 > 0) {
            if (param0 != null && param2 < param0.length && param0[param2] != null) return param0[param2];
            if (param1 != null && param2 < param1.length && param1[param2] != null) return param1[param2];
        }
        return null;
    }

    private final void sortBlocks(ArrayList<BytecodeInstruction> param1) {
        // NOTE(deobf): a method model can be adopted by another class (string decrypter holders pull the
        // cipher method out of the generated StringCipher class). Its code attribute still addresses
        // constants through the slot numbers of the class it was originally read from, so the lookup
        // falls back to that pool. writeTo()/computeFrames() later rewrite the slots to the new pool.
        ConstantPoolItem[] v2 = this.methodModel.ownerClass.getInnerClassTable().toArray();
        ConstantPoolItem[] v98 = this.methodModel.__sourceSlots;
        Iterator<BytecodeInstruction> v3 = param1.iterator();
        block4: while (v3.hasNext()) {
            BytecodeInstruction v4 = v3.next();
            if (v4.constant != null) {
                continue;
            }
            switch (v4.opcode) {
                case 18: {
                    int v10 = v4.getFirstOperand();
                    v4.opcode = 19;
                    ConstantPoolItem v97 = LocalVariableRebuilder.pick(v2, v98, v10);
                    if (v97 != null) {
                        v4.constant = v97;
                    }
                    continue block4;
                }
                case 19:
                case 20:
                case 178:
                case 179:
                case 180:
                case 181:
                case 182:
                case 183:
                case 184:
                case 185:
                case 186:
                case 187:
                case 189:
                case 192:
                case 193:
                case 197: {
                    int v11 = v4.getShortOperand();
                    ConstantPoolItem v96 = LocalVariableRebuilder.pick(v2, v98, v11);
                    if (v96 != null) {
                        v4.constant = v96;
                    }
                    break;
                }
            }
        }
        return;
    }

    // NOTE(deobf): pick prefers the owner pool - the class member collector fills the target pool
    // (via ClassInfo.writeTo) before the blocks are rebuilt, so a matching slot there is already the
    // constant the emitted index has to point at. The snapshot of the pool the method model was read
    // from is only used for slots the target pool does not cover yet.
    private static ConstantPoolItem pick(ConstantPoolItem[] param0, ConstantPoolItem[] param1, int param2) {
        if (param2 <= 0) {
            return null;
        }
        if (param0 != null && param2 < param0.length && param0[param2] != null) {
            return param0[param2];
        }
        if (param1 != null && param2 < param1.length && param1[param2] != null) {
            return param1[param2];
        }
        return null;
    }

    public void applyOffsets(ClassRepository param1, CompactMap param2) {
        this.resolveLocalVariables();
        this.methodModel.writeTo(param1, param2);
        this.methodModel.writeAttributes(param1, param2);
        Iterator v3 = this.wordStack.getBlocks().iterator();
        block0: while (v3.hasNext()) {
            InstructionBlockList v4 = (InstructionBlockList)v3.next();
            Iterator<BytecodeInstruction> v5 = v4.iterator();
            while (true) {
                if (!v5.hasNext()) continue block0;
                BytecodeInstruction v6 = v5.next();
                if (v6.constant == null) continue;
                v6.constant.accept(param1, param2);
            }
        }
        return;
    }

   private final void pushWord() {
      for (InstructionBlockList v2 : this.wordStack.getBlocks()) {
         for (BytecodeInstruction v4 : v2) {
            if (v4.constant != null) {
               ConstantPool v0 = this.targetPool();
               int v5 = v0 == null ? -1 : v0.indexOf(v4.constant);
               if (v5 <= 0 && v0 != null) v5 = ConstantPool.appendConstant(v0, v4.constant);
               if (v5 <= 0) v5 = v4.constant.getIndex();
               // NOTE(deobf): a constant without a pool slot would be emitted as index -1
               // (0xFFFF) and the verifier rejects the class - give it a real slot first.
               if (v5 <= 0 && this.methodModel.ownerClass != null) {
                  v5 = ConstantPool.appendConstant(this.methodModel.ownerClass.getInnerClassTable(), v4.constant);
               }
               if (v4.opcode == 19 && v5 < 256) {
                  v4.opcode = 18;
                  v4.operands.set(0, v5);
               } else {
                  if (v4.getOperandCount() < 2) {
                     v4.operands.add(0);
                  }

                  v4.operands.set(0, v5 >> 8 & 0xFF);
                  v4.operands.set(1, v5 & 0xFF);
               }
            }
         }
      }
   }

   private final ArrayList<BytecodeInstruction> buildInstructionList() {
      var v1 = new ArrayList();
      var v2 = this.methodModel.getAttributes();
      if (v2 != null) {
         var v3 = v2.getCode();
         var v4 = new ByteArrayReader(v3);

         while (!v4.isExhausted()) {
            int v5 = v4.getPosition();
            int v6 = v4.readUnsignedByte();
            Object v7;
            switch (v6) {
               case 170:
                  v7 = new LookupSwitchReader(v6, v5);
                  break;
               case 171:
                  v7 = new LookupSwitchPayloadWriter(v6, v5);
                  break;
               case 196:
                  v7 = new LengthCorrectionAttribute(v6, v5);
                  break;
               default:
                  v7 = new BytecodeInstruction(v6, v5);
            }

            ((BytecodeInstruction)v7).setSwitchData(v4);
            v1.add(v7);
         }

         this.sortBlocks(v1);
         addLocalVariable(v1);

         for (MethodIdItem var9 : v2.getExceptionTable()) {
            BytecodeInstruction.findByOffset(var9.getNameIndex(), v1);
            this.instructions.add(new MethodDebugInfo(var9, v1, v3.length));
         }

         this.reorderEntries(v1);
      }

      return v1;
   }

    /*
     * Exception decompiling
     */
   private final void validateEntries(List<InstructionBlockList> param1) {
      OffsetAccumulator v2 = new LocalVariableRebuilder.OffsetAccumulator();
      LocalVariableRebuilder.POOL_OWNER = this.methodModel.ownerClass == null ? null : this.methodModel.ownerClass.getInnerClassTable();

      for (InstructionBlockList v4 : param1) {
         for (BytecodeInstruction v6 : v4) {
            // NOTE(deobf): syncConstant - last chance to give the instruction a real pool slot
            // and to write that slot into its operands before the code bytes are emitted.
            this.syncConstant(v6);
            v2.append(v6.opcode);
            if (v6.opcode == 170 || v6.opcode == 171) {
               for (int v7 = v6.offset + 1; v7 % 4 != 0; v7++) {
                  v2.append(0);
               }
            }

            int var12 = OpcodeDescriptor.forOpcode(v6.opcode).operandCount == 0 ? v6.getOperandCount() : v6.getExpectedOperandCount() - 1;

            for (int v8 = 0; v8 < var12; v8++) {
               try {
                  v2.append(v6.getOperand(v8));
               } catch (Exception var10) {
                  throw new IllegalStateException(v6 + " had wrong number of operands : " + v6.getOperandCount(), var10);
               }
            }
         }
      }

      CodeAttribute2 var11 = this.methodModel.getAttributes();
      var11.setCode(v2.toByteArray());
      this.wordStack.resetBlocks(param1);
      var11.setExceptionTable(this.wordStack.getProtectedRanges());
   }

   private void syncConstant(BytecodeInstruction param0) {
      if (param0.constant == null) return;
      ConstantPool v0 = this.targetPool();
      int v1 = v0 == null ? -1 : v0.indexOf(param0.constant);
      if (v1 <= 0 && v0 != null) v1 = ConstantPool.appendConstant(v0, param0.constant);
      if (v1 <= 0) v1 = param0.constant.getIndex();
      if (v1 <= 0 && LocalVariableRebuilder.POOL_OWNER != null) {
         v1 = ConstantPool.appendConstant(LocalVariableRebuilder.POOL_OWNER, param0.constant);
      }
      if (v1 <= 0) {
         return;
      }
      if (param0.opcode == 18 || param0.opcode == 20) {
         if (param0.getOperandCount() < 1) { param0.addOperandByte(0); }
         param0.setOperand(0, v1 & 0xFF);
         return;
      }
      if (param0.opcode == 19 && v1 < 256) {
         param0.opcode = 18;
         if (param0.getOperandCount() < 1) { param0.addOperandByte(0); }
         param0.setOperand(0, v1 & 0xFF);
         return;
      }
      if (param0.getOperandCount() < 2) {
         while (param0.getOperandCount() < 2) { param0.addOperandByte(0); }
      }
      param0.setOperand(0, v1 >> 8 & 0xFF);
      param0.setOperand(1, v1 & 0xFF);
   }

   public static ConstantPool POOL_OWNER;

   // NOTE(deobf): the pool the constant must be stamped into. Adopted method models
   // (string cipher templates) have ownerClass == null, so walk to the collector's class.
   private ConstantPool targetPool() {
      if (this.methodModel != null && this.methodModel.ownerClass != null) {
         return this.methodModel.ownerClass.getInnerClassTable();
      }
      if (this.methodNode != null && this.methodNode.getClassModel() != null) {
         return this.methodNode.getClassModel().getInnerClassTable();
      }
      return LocalVariableRebuilder.POOL_OWNER;
   }
   public static int DBG;

    private static class EntryIterator
    implements Iterator<BytecodeInstruction> {
        private final Iterator<InstructionBlockList> blockIterator;
        private Iterator<BytecodeInstruction> localIterator;

        public EntryIterator(List<InstructionBlockList> param1) {
            this.blockIterator = param1.iterator();
            if (this.blockIterator.hasNext()) {
                this.localIterator = this.blockIterator.next().iterator();
            }
        }

        @Override
        public boolean hasNext() {
            if (this.localIterator != null && !this.localIterator.hasNext()) {
                this.localIterator = this.blockIterator.hasNext() ? this.blockIterator.next().iterator() : null;
            }
            if (this.localIterator == null) return false;
            if (!this.localIterator.hasNext()) return false;
            return true;
        }

        @Override
        public BytecodeInstruction next() {
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            }
            return this.localIterator.next();
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException();
        }
    }

    private static final class OffsetAccumulator {
        private byte[] buffer = new byte[128];
        private int limit = this.buffer.length;
        private int size;

        private OffsetAccumulator() {
        }

        private final void append(int param1) {
            if (this.size >= this.limit) {
                int v2 = Math.min(256, this.limit / 2);
                this.limit += v2;
                byte[] v3 = new byte[this.limit];
                System.arraycopy(this.buffer, 0, v3, 0, this.limit - v2);
                this.buffer = v3;
            }
            this.buffer[this.size++] = (byte)param1;
        }

        private final byte[] toByteArray() {
            byte[] v1 = new byte[this.size];
            System.arraycopy(this.buffer, 0, v1, 0, this.size);
            return v1;
        }

        public static /* synthetic */ void accessAppendLength(OffsetAccumulator param0, int param1) {
            param0.append(param1);
        }

        public static /* synthetic */ byte[] accessBuffer(OffsetAccumulator param0) {
            return param0.toByteArray();
        }
    }
}

