package com.preemptive.dasho.bytecode.instructions;
import com.preemptive.dasho.bytecode.constantpool.ClassConstant2;
import com.preemptive.dasho.bytecode.constantpool.ConstantPoolItem;
import com.preemptive.dasho.bytecode.constantpool.DoubleConstant2;
import com.preemptive.dasho.bytecode.constantpool.FloatConstant;
import com.preemptive.dasho.bytecode.constantpool.IntegerConstant;
import com.preemptive.dasho.bytecode.constantpool.LongConstant;
import com.preemptive.dasho.bytecode.constantpool.StringConstant;


import com.preemptive.dasho.bytecode.model.AsmType;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.CharNode;
import com.preemptive.dasho.bytecode.constantpool.NameAndTypeConstant;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.bytecode.constantpool.RefConstant;
import com.preemptive.dasho.bytecode.model.WildcardTypeReference;
import com.preemptive.exception.DashOError;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BlockFrameBuilder {
    private static final AsmType currentFrame = AsmType.getType("Ljava/lang/Throwable;");
    public final BytecodeMethodModel method;
    private final MethodNodeList registry;
    public final boolean failed;
    public final WildcardTypeReference typeReference;
    private int maxStack = 0;

    public BlockFrameBuilder(BytecodeMethodModel param1, MethodNodeList param2) {
        this.method = param1;
        this.registry = param2;
        this.failed = param1.isStatic();
        this.typeReference = this.failed ? null : new WildcardTypeReference(param1.ownerClass.getBinaryName(), true);
    }

    public int getMaxStack() {
        return this.maxStack;
    }

    public final boolean hasFailed() {
        String v6;
        AsmType v7;
        InstructionBlockList v5;
        HashSet<InstructionBlockList> v1 = new HashSet<InstructionBlockList>();
        List<InstructionBlockList> v2 = Collections.unmodifiableList(this.registry.getBlocks());
        HashMap<InstructionBlockList, Integer> v3 = new HashMap<InstructionBlockList, Integer>();
        for (int v4 = 0; v4 < v2.size(); ++v4) {
            v3.put((InstructionBlockList)v2.get(v4), v4);
        }
        this.visitStart();
        if (!this.buildBlocks((InstructionBlockList)v2.get(0), v1, v2, v3, null)) {
            return false;
        }
        Iterator<InstructionBlockList> v4 = v2.iterator();
        do {
            if (v4.hasNext()) continue;
            return true;
        } while (!(v5 = v4.next()).isEmpty() || v1.contains(v5) || this.buildBlocks(v5, v1, v2, v3, v7 = (v6 = v5.getName()) == null ? currentFrame : AsmType.getType("L" + v6 + ";")));
        return false;
    }

   public boolean buildBlocks(
      InstructionBlockList param1,
      Set<InstructionBlockList> param2,
      List<InstructionBlockList> param3,
      Map<InstructionBlockList, Integer> param4,
      AsmType param5
   ) {
      var v6 = new ArrayList();
      var v7 = new BlockFrameBuilder.BlockFrame();
      v7.frames.add(param1);
      var v8 = new OperandStack();
      if (param5 != null) {
         v8.push(param5);
      }

      v7.frame = v8;
      v6.add(v7);

      while (!v6.isEmpty()) {
         int v9 = v6.size() - 1;
         var v10 = (BlockFrameBuilder.BlockFrame)v6.get(v9);
         var v11 = v10.frames;
         var v12 = v10.frame;
         var v13 = (InstructionBlockList)v11.getFirst();
         if (v10.startIndex < 0) {
            BlockFrameBuilder.BlockFrame v14 = null;
            if (v9 > 0) {
               v14 = (BlockFrameBuilder.BlockFrame)v6.get(v9 - 1);
               var v15 = v14.frames.peekFirst();
               if (v15 == null) {
                  throw new DashOError("Block frame was unexpectedly empty");
               }

               if (!this.mergeFrames(v13, v15, v14.frame, param4)) {
                  return false;
               }
            }

            if (param2.contains(v13)) {
               this.visitBlock(v6, v9, v11);
               continue;
            }

            param2.add(v13);
            if (v14 != null) {
               v10.frame = v14.frame.copy();
               v12 = v10.frame;
            }

            this.visitInstruction(v13);
            v10.startIndex = 0;
         }

         if (v10.startIndex >= v13.size()) {
            this.popFrame(v13, v12);
            this.maxStack = Math.max(this.maxStack, v12.size());
            v10.startIndex = -1;
            this.visitBlock(v6, v9, v11);
         } else {
            var var18 = v13.getEntry(v10.startIndex++);
            var var19 = var18.getOpcodeInfo();
            this.recordLocal(var19, var18, v12);
            if (!this.handleInstruction(v13, var18, v12)) {
               return false;
            }

            BlockFrameBuilder.BlockFrame v16 = null;
            if (var19.description) {
               var v17 = var18.getPayload();
               v16 = new BlockFrameBuilder.BlockFrame();
               if (v17 instanceof InstructionBlockList) {
                  v16.frames.add((InstructionBlockList)v17);
               } else {
                  if (!(v17 instanceof List)) {
                     throw new RuntimeException("Unexpected type: " + v17.getClass().toString());
                  }

                  v16.frames.addAll((List)v17);
               }
            }

            if (v10.startIndex >= v13.size() && !var18.isBranchInstruction()) {
               if (v16 == null) {
                  v16 = new BlockFrameBuilder.BlockFrame();
               }

               v16.frames.add((InstructionBlockList)param3.get((Integer)param4.get(v13) + 1));
            }

            if (v16 != null) {
               v6.add(v16);
            }
         }
      }

      return true;
   }

    private final void visitBlock(List<BlockFrame> param1, int param2, Deque<InstructionBlockList> param3) {
        param3.removeFirst();
        if (param3.isEmpty()) {
            param1.remove(param2);
        }
    }

    private final AsmType createFrame(BytecodeInstruction param1) {
        if (!(param1.constant instanceof RefConstant)) {
            return AsmType.getType("Ljava/lang/Object;");
        }
        return AsmType.getType(((RefConstant)param1.constant).getNameAndType().getDescriptor().getValue());
    }

    public void visitStart() {
    }

    public boolean mergeFrames(@NonNull InstructionBlockList param1, @NonNull InstructionBlockList param2, @NonNull OperandStack param3, @NonNull Map<InstructionBlockList, Integer> param4) {
        return true;
    }

    public void visitInstruction(InstructionBlockList param1) {
    }

    public void popFrame(InstructionBlockList param1, OperandStack param2) {
    }

    public boolean handleInstruction(InstructionBlockList param1, BytecodeInstruction param2, OperandStack param3) {
        return true;
    }

    private final void updateStack(BytecodeInstruction param1, OperandStack param2) {
        // NOTE(deobf): opcode-only stack effect, used when a constant could not be resolved.
        try {
            OpcodeDescriptor v3 = param1.getOpcodeInfo();
            if (v3.operandKind == 196) {
                v3 = OpcodeDescriptor.forOpcode(param1.getFirstOperand());
            }
            int v4 = v3.getOpcode();
            assert (v4 >= 0);
            while (true) {
                int n = v4;
                v4 += -1;
                if (n <= 0) break;
                param2.pop();
            }
            AsmType v5 = v3.getOperandType();
            assert (v5 != null);
            if (v5 == AsmType.VOID_TYPE) return;
            param2.push(v5);
            return;
        }
        catch (RuntimeException v3) {
            throw new RuntimeException(param1.toString(), v3);
        }
    }

    private final void pushOperand(BytecodeInstruction param1, OperandStack param2) {
        AsmType v4;
        // NOTE(deobf): the frame builder only feeds the control-flow splitting decision.  A method model
        // adopted from another class (string cipher templates) can still carry an unresolved constant
        // here, and aborting the whole build for that would be wrong - degrade to the opcode-only
        // stack effect instead and let the transform decline to split this method.
        if (!(param1.constant instanceof RefConstant)) {
            return;
        }
        NameAndTypeConstant v3 = ((RefConstant)param1.constant).getNameAndType();
        param2.pushAll(AsmType.getArgumentTypes(v3.getDescriptor().getValue()));
        if (param1.opcode != 184 && param1.opcode != 186) {
            // NOTE(deobf): popSecond() returns AsmType - only a wildcard receiver can be made
            // concrete, and a mis-resolved constant must not abort the whole frame build.
            AsmType v5x = param2.popSecond();
            if (v5x instanceof WildcardTypeReference && v3.getDescriptorRef().getValue().equals("<init>")) {
                ((WildcardTypeReference)v5x).makeConcrete();
            }
        }
        if ((v4 = AsmType.getTypeByName(v3.getDescriptor().getValue())) != AsmType.VOID_TYPE) {
            param2.push(v4);
        }
    }

    /*
     * Exception decompiling
     */
    private final void recordLocal(OpcodeDescriptor param1, BytecodeInstruction param2, OperandStack param3) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         *
         * org.benf.cfr.reader.util.ConfusedCFRException: Extractable last case doesn't follow previous, and can't clone.
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op3rewriters.SwitchReplacer.examineSwitchContiguity(SwitchReplacer.java:611)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op3rewriters.SwitchReplacer.replaceRawSwitches(SwitchReplacer.java:94)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:517)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        switch (param1.operandKind) {
            case 18:
            case 19:
            case 20: {
                ConstantPoolItem v4 = param2.constant;
                if (v4 instanceof IntegerConstant) {
                    param3.push(AsmType.INT_TYPE);
                    return;
                }
                if (v4 instanceof LongConstant) {
                    param3.push(AsmType.LONG_TYPE);
                    return;
                }
                if (v4 instanceof StringConstant) {
                    param3.push(AsmType.descriptorConverter);
                    return;
                }
                if (v4 instanceof DoubleConstant2) {
                    param3.push(AsmType.DOUBLE_TYPE);
                    return;
                }
                if (v4 instanceof FloatConstant) {
                    param3.push(AsmType.FLOAT_TYPE);
                    return;
                }
                if (v4 instanceof ClassConstant2) {
                    param3.push(AsmType.descriptorCache);
                    return;
                }
                if (v4 instanceof RefConstant) {
                    param3.push(AsmType.getType(((RefConstant)v4).getNameAndType().getDisplayName()));
                    return;
                }
                throw new RuntimeException(v4.getClass().getName());
            }
            case 25: {
                if (param2.getFirstOperand() != 0) break;
                if (this.failed) break;
                param3.push(this.typeReference);
                return;
            }
            case 42: {
                if (this.failed) {
                    this.updateStack(param2, param3);
                    return;
                }
                param3.push(this.typeReference);
                return;
            }
            case 87: {
                param3.popSecond();
                return;
            }
            case 88: {
                param3.peekSecond();
                return;
            }
            case 89: {
                param3.clear();
                return;
            }
            case 90: {
                param3.duplicate();
                return;
            }
            case 91: {
                param3.duplicateTwo();
                return;
            }
            case 92: {
                param3.swap();
                return;
            }
            case 93: {
                param3.popTwo();
                return;
            }
            case 94: {
                param3.popAll();
                return;
            }
            case 95: {
                param3.normalize();
                return;
            }
            case 178: {
                param3.push(this.createFrame(param2));
                return;
            }
            case 179: {
                param3.pushFrame(this.createFrame(param2));
                return;
            }
            case 180: {
                param3.popSecond();
                param3.push(this.createFrame(param2));
                return;
            }
            case 181: {
                param3.pushFrame(this.createFrame(param2));
                param3.popSecond();
                return;
            }
            case 182:
            case 183:
            case 184:
            case 185:
            case 186: {
                this.pushOperand(param2, param3);
                return;
            }
            case 187: {
                if (param2.constant instanceof ClassConstant2) {
                    param3.push(new WildcardTypeReference(((ClassConstant2)param2.constant).getClassName(), false));
                } else {
                    param3.push(new WildcardTypeReference("java.lang.Object", false));
                }
                return;
            }
            case 188: {
                param3.popSecond();
                switch (param2.getFirstOperand()) {
                    case 4: {
                        param3.push(AsmType.BOOLEAN_ARRAY_TYPE);
                        return;
                    }
                    case 5: {
                        param3.push(AsmType.CHAR_ARRAY_TYPE);
                        return;
                    }
                    case 6: {
                        param3.push(AsmType.FLOAT_ARRAY_TYPE);
                        return;
                    }
                    case 7: {
                        param3.push(AsmType.DOUBLE_ARRAY_TYPE);
                        return;
                    }
                    case 8: {
                        param3.push(AsmType.BYTE_ARRAY_TYPE);
                        return;
                    }
                    case 9: {
                        param3.push(AsmType.SHORT_ARRAY_TYPE);
                        return;
                    }
                    case 10: {
                        param3.push(AsmType.INT_ARRAY_TYPE);
                        return;
                    }
                    case 11: {
                        param3.push(AsmType.LONG_ARRAY_TYPE);
                        return;
                    }
                    default: {
                        throw new RuntimeException();
                    }
                }
            }
            case 189: {
                param3.popSecond();
                param3.push(AsmType.newObjectType(1, ((ClassConstant2)param2.constant).getUtf8Constant().getValue()));
                return;
            }
            case 192: {
                param3.popSecond();
                param3.push(AsmType.newObjectType(0, ((ClassConstant2)param2.constant).getUtf8Constant().getValue()));
                return;
            }
            case 197: {
                int v5 = param2.getOperand(2);
                while (v5-- > 0) {
                    param3.popSecond();
                }
                param3.push(AsmType.getType(((ClassConstant2)param2.constant).getUtf8Constant().getValue()));
                return;
            }
        }
        this.updateStack(param2, param3);
    }

    private static class BlockFrame {
        public final Deque<InstructionBlockList> frames = new ArrayDeque<InstructionBlockList>();
        public OperandStack frame;
        public int startIndex = -1;

        private BlockFrame() {
        }

    }

}
