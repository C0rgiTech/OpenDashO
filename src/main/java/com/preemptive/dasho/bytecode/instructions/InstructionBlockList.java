package com.preemptive.dasho.bytecode.instructions;

import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.constantpool.ConstantFactory;
import com.preemptive.dasho.bytecode.instructions.InstructionLocation;
import com.preemptive.dasho.bytecode.attributes.LocalVariableRebuilder;
import com.preemptive.dasho.bytecode.attributes.MethodDebugInfo;
import com.preemptive.dasho.bytecode.attributes.ExceptionTableEntry;
import com.preemptive.exception.DashOError;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

public final class InstructionBlockList
extends CodeBlock
implements Iterable<BytecodeInstruction> {
    private final List<BytecodeInstruction> blocks = new ArrayList<BytecodeInstruction>();
    private final List<MethodDebugInfo> entries = new ArrayList<MethodDebugInfo>();
    private final List<InstructionLocation> variables = new ArrayList<InstructionLocation>();
    private static final List<Integer> blockComparator = Collections.unmodifiableList(Arrays.asList(2, 3, 4, 5, 6, 7, 8));

    public InstructionBlockList(MethodNodeList param1) {
        super(param1);
    }

    @Override
    public BytecodeInstruction getFirstInstruction() {
        return this.getEntry(0);
    }

    @Override
    public BytecodeInstruction getLastInstruction() {
        return this.getEntry(this.size() - 1);
    }

    @Override
    public List<InstructionBlockList> collectBlocks(List<InstructionBlockList> param1) {
        param1.add(this);
        return param1;
    }

    @Override
    public List<ExceptionTableEntry> collectProtectedRanges(List<ExceptionTableEntry> param1) {
        param1.addAll(this.variables);
        return param1;
    }

    public final void addVariable(InstructionLocation param1) {
        this.variables.add(param1);
    }

    @Override
    public final void addProtectedRange(MethodDebugInfo param1) {
        assert (param1 != null);
        this.entries.add(param1);
    }

    public void addVariableEntry(InstructionLocation param1) {
        MethodDebugInfo v2 = new MethodDebugInfo(param1, this.blocks);
        this.addProtectedRange(v2);
        this.addVariable(param1);
    }

    @Override
    public final void resetBlocks(List<InstructionBlockList> param1) {
        Iterator<InstructionLocation> v2 = this.variables.iterator();
        while (v2.hasNext()) {
            InstructionLocation v3 = v2.next();
            v3.applyPosition();
        }
        return;
    }

    public boolean isEmpty() {
        return !this.entries.isEmpty();
    }

    public String getName() {
        if (this.entries.isEmpty()) {
            return null;
        }
        String string = this.entries.get(0).getSourceFile();
        return string;
    }

    public void addEntry(BytecodeInstruction param1) {
        this.blocks.add(param1);
    }

    public List<BytecodeInstruction> getEntries() {
        return new ArrayList<BytecodeInstruction>(this.blocks);
    }

    public void setEntries(List<BytecodeInstruction> param1) {
        this.blocks.clear();
        this.blocks.addAll(param1);
    }

    public void collectEntries(List<BytecodeInstruction> param1) {
        this.blocks.addAll(param1);
    }

    public void setEntry(int param1, BytecodeInstruction param2) {
        if (param1 >= this.size()) {
            this.blocks.add(param2);
            return;
        }
        this.blocks.add(param1, param2);
    }

    public void removeEntry(int param1) {
        this.blocks.remove(param1);
    }

    public void moveEntry(int param1, int param2) {
        this.blocks.subList(param1, param2).clear();
    }

    public final int size() {
        return this.blocks.size();
    }

    public BytecodeInstruction getEntry(int param1) {
        return this.blocks.get(param1);
    }

    public void swapEntries(BytecodeInstruction param1, BytecodeInstruction param2) {
        int v3 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if (v3 < this.blocks.size()) continue;
            throw new IllegalStateException("Bad insert: " + param1 + "  " + param2);
        } while (this.getEntry(v3) != param1);
        this.setEntry(v3 + 1, param2);
    }

    @Override
    public final int assignOffsets(int param1) {
        int v2 = param1;
        Iterator<BytecodeInstruction> v3 = this.iterator();
        while (v3.hasNext()) {
            BytecodeInstruction v4 = v3.next();
            v4.offset = v2;
            if (v4.opcode == 170 || v4.opcode == 171) {
                while ((v2 + 1) % 4 != 0) {
                    ++v2;
                }
            }
            v2 += v4.getExpectedOperandCount();
        }
        return v2;
    }

    @Override
   public boolean containsStack(MethodNodeList param1) {
      int v2 = this.size();

      for (int v3 = 0; v3 < v2; v3++) {
         var v4 = this.getEntry(v3);
         var v5 = v4.getPayload();
         switch (v4.opcode) {
            case 153:
            case 154:
            case 155:
            case 156:
            case 157:
            case 158:
            case 159:
            case 160:
            case 161:
            case 162:
            case 163:
            case 164:
            case 165:
            case 166:
            case 198:
            case 199:
               int v8 = ((InstructionBlockList)v5).getEntry(0).offset - v4.offset;
               if (v8 >= -32768 && v8 <= 32767) {
                  break;
               }

               var v9 = new InstructionBlockList(this.owner);
               v9.addEntry(BytecodeInstruction.create(200).withLabel((InstructionBlockList)v5));
               v4.setLabelPayload(v9);
               int v10 = this.owner.indexOf((CodeBlock)this) + 1;
               if (v3 != v2 - 1) {
                  throw new DashOError("Expected conditional to be the last instruction in the block");
               }

               var v11 = new InstructionBlockList(this.owner);
               var v12 = param1.getBlocks();
               int v13 = v12.indexOf(this) + 1;
               if (v13 >= v12.size()) {
                  throw new DashOError("Unexpected instruction in final block of method");
               }

               v11.addEntry(BytecodeInstruction.create(167).withLabel((InstructionBlockList)v12.get(v13)));
               this.owner.insertAt(v10++, v11);
               this.owner.insertAt(v10, v9);
               return true;
            case 167:
            case 168:
               int v6 = (v5 instanceof InstructionBlockList ? ((InstructionBlockList)v5).getEntry(0).offset : ((BytecodeInstruction)v5).offset) - v4.offset;
               if (v6 < -32768 || v6 > 32767) {
                  v4.setOpcodeWithOperands(v4.opcode == 167 ? 200 : 201);
                  return true;
               }
            case 169:
            case 170:
            case 171:
            case 172:
            case 173:
            case 174:
            case 175:
            case 176:
            case 177:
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
            case 188:
            case 189:
            case 190:
            case 191:
            case 192:
            case 193:
            case 194:
            case 195:
            case 196:
            case 197:
            default:
               break;
            case 200:
            case 201:
               int v7 = (v5 instanceof InstructionBlockList ? ((InstructionBlockList)v5).getEntry(0).offset : ((BytecodeInstruction)v5).offset) - v4.offset;
               if (v7 >= -32768 && v7 <= 32767) {
                  v4.setOpcodeWithOperands(v4.opcode == 200 ? 167 : 168);
                  return true;
               }
         }
      }

      return false;
   }

    public int insertAt(int param1, int param2) {
        if (param2 >= -1 && param2 <= 5) {
            this.setEntry(param1++, BytecodeInstruction.create(blockComparator.get(param2 + 1)));
            return param1;
        }
        if (param2 >= -128 && param2 <= 127) {
            this.setEntry(param1++, BytecodeInstruction.create(16).withOperandByte(param2));
            return param1;
        }
        if (param2 >= Short.MIN_VALUE && param2 <= Short.MAX_VALUE) {
            this.setEntry(param1++, BytecodeInstruction.create(17).withShortOperand(param2));
            return param1;
        }
        this.setEntry(param1++, BytecodeInstruction.create(19).withConstant(ConstantFactory.createIntegerConstant(param2)));
        return param1;
    }

    // NOTE(deobf): official a.z6a.q() walks every instruction and only re-resolves the ones that
    // carry a jump target. The CFR output hoisted getFirstInstruction() into the loop, so the first
    // instruction (which has no payload) was passed to updateJumpOffset() and blew up with a NPE.
    @Override
    public final void invalidateTargets() {
        for (BytecodeInstruction v2 : this) {
            if (v2.getPayload() != null) {
                v2.flattenOperands();
                v2.updateJumpOffset();
            }
        }
    }

    @Override
    public Iterator<BytecodeInstruction> iterator() {
        return this.blocks.iterator();
    }

   public int fillVariables(BytecodeMethodModel param1, MethodNodeList param2, List<CodeBlock> param3, int param4) {
      var v5 = LocalVariableRebuilder.mergeIntervals(this.blocks);
      if (v5.isEmpty()) {
         return param4;
      } else {
         var v6 = new ArrayList();
         int v7 = 0;
         v5.add(this.blocks.size());
         var v8 = new ArrayList<>(this.blocks);
         var v9 = new HashMap();

         for (int v11 : v5) {
            var v12 = v8.subList(v7, v11);
            InstructionBlockList v13;
            if (v7 == 0) {
               v13 = this;
               this.blocks.clear();
            } else {
               v13 = new InstructionBlockList(param2);
               v6.add(v13);
            }

            v13.blocks.addAll(v12);
            v9.put(v13.getFirstInstruction(), v13);
            v7 = v11;
         }

         for (BytecodeInstruction var19 : v8) {
            var var21 = var19.getPayload();
            if (var21 != null) {
               if (var21 instanceof BytecodeInstruction) {
                  var var23 = (InstructionBlockList)v9.get(var21);
                  this.mergeBlocks(param1, var23);
                  var19.setLabelPayload(var23);
               } else if (var21 instanceof List) {
                  var var22 = (List)var21;
                  if (!var22.isEmpty() && var22.get(0) instanceof BytecodeInstruction) {
                     for (int v14 = 0; v14 < var22.size(); v14++) {
                        var v15 = var22.get(v14);
                        if (v15 instanceof BytecodeInstruction) {
                           var v16 = (InstructionBlockList)v9.get(v15);
                           this.mergeBlocks(param1, v16);
                           var22.set(v14, v16);
                        }
                     }
                  }
               }
            }
         }

         for (InstructionBlockList var20 : (java.util.List<InstructionBlockList>)v6) {
            if (var20.getFirstInstruction().opcode == 0 && var20.blocks.size() >= 2) {
               var20.removeEntry(0);
            }
         }

         param3.addAll(param4 + 1, v6);
         return param4 + v6.size();
      }
   }

    private final void mergeBlocks(BytecodeMethodModel param1, InstructionBlockList param2) {
        if (param2 == null) {
            throw new DashOError(String.format("Internal inconsistency: jump map mismatch in: %s. You can try working around this issue by excluding this method from obfuscation. Please contact support.", param1.getGenericSignature()));
        }
    }
}
