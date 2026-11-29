package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.android.dex.instructions.AbstractInstruction;
import com.preemptive.dasho.android.dex.instructions.ArrayPayload;
import com.preemptive.dasho.android.dex.instructions.ArrayPayloadInstruction;
import com.preemptive.dasho.android.dex.instructions.BoundedElement;
import com.preemptive.dasho.android.dex.instructions.ByteBranchInstruction;
import com.preemptive.dasho.android.dex.instructions.ConstantOperandInstruction;
import com.preemptive.dasho.android.dex.instructions.DimensionedInstruction;
import com.preemptive.dasho.android.dex.instructions.FieldInstruction;
import com.preemptive.dasho.android.dex.instructions.FiveRegisterInstruction;
import com.preemptive.dasho.android.dex.instructions.FiveRegisterInstructionImpl;
import com.preemptive.dasho.support.collections.Function;
import com.preemptive.dasho.android.dex.instructions.GotoInstruction16;
import com.preemptive.dasho.android.dex.instructions.GotoInstruction32;
import com.preemptive.dasho.android.dex.instructions.GotoInstruction8;
import com.preemptive.dasho.android.dex.instructions.IndexedElement;
import com.preemptive.dasho.android.dex.instructions.IndexedInstruction;
import com.preemptive.dasho.android.dex.instructions.IndexedItem;
import com.preemptive.dasho.android.dex.instructions.Instruction;
import com.preemptive.dasho.android.dex.instructions.IntBranchInstruction;
import com.preemptive.dasho.android.dex.instructions.IntOperandInstruction;
import com.preemptive.dasho.android.dex.instructions.IntOperandInstruction2;
import com.preemptive.dasho.android.dex.instructions.IntPairInstruction;
import com.preemptive.dasho.android.dex.instructions.InvokeDynamicInstruction;
import com.preemptive.dasho.android.dex.instructions.ItemSection;
import com.preemptive.dasho.support.collections.Iterables;
import com.preemptive.dasho.android.dex.instructions.JumboReferenceInstruction;
import com.preemptive.dasho.support.collections.Lists;
import com.preemptive.dasho.android.dex.instructions.LocalVariableInstruction;
import com.preemptive.dasho.android.dex.instructions.LocalVariableSpan;
import com.preemptive.dasho.android.dex.instructions.LongOperandInstruction;
import com.preemptive.dasho.android.dex.instructions.LongOperandInstruction2;
import com.preemptive.dasho.support.logging.MessageException;
import com.preemptive.dasho.android.dex.instructions.MethodInstruction;
import com.preemptive.dasho.android.dex.instructions.NamedElement;
import com.preemptive.dasho.android.dex.instructions.NibbleLiteralInstruction;
import com.preemptive.dasho.android.dex.instructions.NoOperandInstruction;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.instructions.NopInstruction;
import com.preemptive.dasho.android.dex.instructions.OneRegisterInstruction2;
import com.preemptive.dasho.android.dex.instructions.PackedSwitchPayload;
import com.preemptive.dasho.android.dex.instructions.ReferenceInstruction;
import com.preemptive.dasho.android.dex.instructions.ReferenceOffsetInstruction;
import com.preemptive.dasho.android.dex.instructions.RegisterCountLiteralInstruction;
import com.preemptive.dasho.android.dex.instructions.RegisterCountOffsetInstruction;
import com.preemptive.dasho.android.dex.instructions.RegisterHigh16LiteralInstruction;
import com.preemptive.dasho.android.dex.instructions.RegisterIndexInstruction;
import com.preemptive.dasho.android.dex.instructions.RegisterLiteralInstruction;
import com.preemptive.dasho.android.dex.instructions.RegisterRangeInstruction2;
import com.preemptive.dasho.android.dex.instructions.RegisterReferenceInstruction;
import com.preemptive.dasho.android.dex.instructions.RegisterShortLiteralInstruction;
import com.preemptive.dasho.android.dex.instructions.RegisterShortLiteralInstruction2;
import com.preemptive.dasho.support.collections.SetUtils;
import com.preemptive.dasho.android.dex.instructions.SevenIntInstruction;
import com.preemptive.dasho.android.dex.instructions.SevenIntInstructionAlt;
import com.preemptive.dasho.android.dex.instructions.ShortBranchInstruction;
import com.preemptive.dasho.android.dex.instructions.ShortLiteralInstruction;
import com.preemptive.dasho.android.dex.instructions.ShortReferenceInstruction;
import com.preemptive.dasho.android.dex.instructions.SingleRegisterInstruction;
import com.preemptive.dasho.android.dex.instructions.SingleRegisterInstruction2;
import com.preemptive.dasho.android.dex.instructions.SourceRangeInfo;
import com.preemptive.dasho.project.rules.SwitchCaseEntry;
import com.preemptive.dasho.android.dex.instructions.SwitchEntryItem;
import com.preemptive.dasho.android.dex.instructions.SwitchInstruction;
import com.preemptive.dasho.android.dex.instructions.SwitchPayloadInstruction;
import com.preemptive.dasho.android.dex.instructions.ThreeIntInstruction;
import com.preemptive.dasho.android.dex.instructions.ThreeIntInstructionAlt;
import com.preemptive.dasho.android.dex.instructions.ThreeRegisterInstruction;
import com.preemptive.dasho.android.dex.instructions.ThreeRegisterInstruction2;
import com.preemptive.dasho.android.dex.instructions.ThrowVerificationErrorInstruction;
import com.preemptive.dasho.android.dex.instructions.TwoNibbleRegisterInstruction;
import com.preemptive.dasho.android.dex.instructions.TwoOperandTypeInstruction;
import com.preemptive.dasho.android.dex.instructions.TwoRegisterBranchInstruction;
import com.preemptive.dasho.android.dex.instructions.TwoRegisterCountInstruction;
import com.preemptive.dasho.android.dex.instructions.TwoRegisterOffsetInstruction;
import com.preemptive.dasho.android.dex.instructions.TwoRegisterReferenceInstruction;
import com.preemptive.dasho.android.dex.instructions.TwoWideRegisterInstruction;
import com.preemptive.dasho.android.dex.instructions.TypeAndIndexInstruction;
import com.preemptive.dasho.android.dex.instructions.TypeReferenceInstruction2;
import com.preemptive.dasho.android.dex.instructions.TypedElement;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.HashSet;
import java.util.List;
import javax.annotation.Nullable;

public class BytecodeAssembler
implements ItemCollection {
    private final int instructionCount;
    public final ArrayList<AttributeContainer2> instructions = Lists.newArrayListFromArray(new AttributeContainer2(null, 0, 0));
    private final ArrayList<BranchTableInstruction> switchEntries = Lists.newArrayList();
    private boolean sorted = true;

   public BytecodeAssembler(@NonNull ItemCollection param1) {
      this.instructionCount = param1.getRegistersSize();
      int v2 = 0;
      int v3 = 0;

      for (Instruction v5 : param1.getInstructions()) {
         v2 += v5.getSize();
         this.instructions.add(new AttributeContainer2(null, v2, ++v3));
      }

      final int[] var13 = new int[v2 + 1];
      Arrays.fill(var13, -1);
      int var14 = 0;

      while (var14 < this.instructions.size()) {
         var13[this.instructions.get(var14).key] = var14++;
      }

      List<BytecodeAssembler.InstructionTask> var15 = Lists.newArrayList();
      v3 = 0;

      for (final Instruction v7 : param1.getInstructions()) {
         final AttributeContainer2 v8 = this.instructions.get(v3);
         Opcode v9 = v7.getOpcode();
         if (v9 != Opcode.PACKED_SWITCH_PAYLOAD && v9 != Opcode.SPARSE_SWITCH_PAYLOAD) {
            this.resolveSwitches(v8, var13, v7);
         } else {
            var15.add(new BytecodeAssembler.InstructionTask() {
               public void run() {
                  BytecodeAssembler.this.resolveSwitches(v8, var13, v7);
               }
            });
         }

         v3++;
      }

      for (BytecodeAssembler.InstructionTask var19 : var15) {
         var19.run();
      }

      for (DebugItem2 var20 : param1.getSecondaryItems()) {
         int var22 = var20.getCodeAddress();
         int var24 = this.findInsertionIndex(var13, var22);
         AttributeContainer2 v10 = this.instructions.get(var24);
         BuilderDebugItem v11 = this.createDebugInstruction(var20);
         v10.getDebugItems().add(v11);
         v11.ownerMethod = v10;
      }

      for (MemberContainer<? extends MemberReferenceEntry> var21 : param1.getSwitchEntries()) {
         LabelInstruction var23 = this.lookupInstruction(var13, var21.getStartAddress());
         LabelInstruction var25 = this.lookupInstruction(var13, var21.getStartAddress() + var21.getInstructionCount());

         for (MemberReferenceEntry var27 : var21.getHandlers()) {
            this.switchEntries.add(new BranchTableInstruction(var23, var25, var27.getNameProvider(), this.lookupInstruction(var13, var27.getPosition())));
         }
      }
   }

    @Override
    public int getRegistersSize() {
        return this.instructionCount;
    }

    @NonNull
    public List<AbstractInstruction> getInstructions() {
        if (this.sorted) {
            this.rebuild();
        }
        return new AbstractList<AbstractInstruction>(){

            public AbstractInstruction get(int param1) {
                if (param1 >= this.size()) {
                    throw new IndexOutOfBoundsException();
                }
                if (BytecodeAssembler.this.sorted) {
                    BytecodeAssembler.this.rebuild();
                }
                return BytecodeAssembler.this.instructions.get((int)param1).owner;
            }

            @Override
            public int size() {
                if (BytecodeAssembler.this.sorted) {
                    BytecodeAssembler.this.rebuild();
                }
                return BytecodeAssembler.this.instructions.size() - 1;
            }
        };
    }

    @NonNull
    public List<BranchTableInstruction> getSwitchEntries() {
        if (this.sorted) {
            this.rebuild();
        }
        return Collections.unmodifiableList(this.switchEntries);
    }

    @Override
    @NonNull
    public Iterable<? extends DebugItem2> getSecondaryItems() {
        if (this.sorted) {
            this.rebuild();
        }
        return Iterables.concatAll(Iterables.transform(this.instructions, new Function<AttributeContainer2, Iterable<? extends DebugItem2>>(){

            @Nullable
            public Iterable<? extends DebugItem2> apply(@Nullable AttributeContainer2 param1) {
                assert (param1 != null);
                if (BytecodeAssembler.this.sorted) {
                    throw new IllegalStateException("This iterator was invalidated by a change to this MutableMethodImplementation.");
                }
                return param1.getDebugItems();
            }
        }));
    }

    public void insertInstruction(int param1, AbstractInstruction param2) {
        if (param1 >= this.instructions.size()) {
            throw new IndexOutOfBoundsException();
        }
        if (param1 == this.instructions.size() - 1) {
            this.addInstruction(param2);
            return;
        }
        int v3 = this.instructions.get(param1).getKey();
        AttributeContainer2 v4 = new AttributeContainer2(param2, v3, param1);
        this.instructions.add(param1, v4);
        param2.location = v4;
        v3 += param2.getSize();
        int v5 = param1 + 1;
        while (true) {
            if (v5 >= this.instructions.size()) {
                this.sorted = true;
                return;
            }
            AttributeContainer2 v6 = this.instructions.get(v5);
            ++v6.subKey;
            v6.key = v3;
            if (v6.owner != null) {
                v3 += v6.owner.getSize();
            } else assert (v5 == this.instructions.size() - 1);
            ++v5;
        }
    }

    public void addInstruction(@NonNull AbstractInstruction param1) {
        ArrayList<AttributeContainer2> arrayList = this.instructions;
        AttributeContainer2 v2 = arrayList.get(arrayList.size() - 1);
        v2.owner = param1;
        param1.location = v2;
        int v3 = v2.key + param1.getSize();
        this.instructions.add(new AttributeContainer2(null, v3, this.instructions.size()));
        this.sorted = true;
    }

   public void replaceInstruction(int param1, @NonNull AbstractInstruction param2) {
      if (param1 >= this.instructions.size() - 1) {
         throw new IndexOutOfBoundsException();
      } else {
         var v3 = this.instructions.get(param1);
         param2.location = v3;
         var v4 = v3.owner;

         assert v4 != null;

         v4.location = null;
         v3.owner = param2;
         int v5 = v3.key + v3.owner.getSize();

         for (int v6 = param1 + 1; v6 < this.instructions.size(); v6++) {
            var v7 = this.instructions.get(v6);
            v7.key = v5;
            var v8 = v7.getOwner();
            if (v8 != null) {
               v5 += v8.getSize();
            } else {
               assert v6 == this.instructions.size() - 1;
            }
         }

         this.sorted = true;
      }
   }

    public void removeInstruction(int param1) {
        if (param1 >= this.instructions.size() - 1) {
            throw new IndexOutOfBoundsException();
        }
        AttributeContainer2 v2 = this.instructions.get(param1);
        v2.owner = null;
        AttributeContainer2 v3 = this.instructions.get(param1 + 1);
        v2.mergeFrom(v3);
        this.instructions.remove(param1);
        int v4 = v2.key;
        int v5 = param1;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v5;
            }
            if (v5 >= this.instructions.size()) {
                this.sorted = true;
                return;
            }
            AttributeContainer2 v6 = this.instructions.get(v5);
            v6.subKey = v5;
            v6.key = v4;
            Instruction v7 = v6.getOwner();
            if (v7 != null) {
                v4 += v7.getSize();
                continue;
            }
            assert v5 == this.instructions.size() - 1;
        }
    }

    @Nullable
    private final AbstractInstruction getInstruction(int param1) {
        AbstractInstruction v3;
        int v2 = param1;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 >= this.instructions.size() - 1) {
                return null;
            }
            v3 = this.instructions.get((int)v2).owner;
            assert (v3 != null);
        } while (v3.getOpcode() == Opcode.NOP);
        return v3;
    }

   private final void rebuild() {
      HashSet<Object> v1 = SetUtils.newHashSet();

      for (AttributeContainer2 v3 : this.instructions) {
         AbstractInstruction v4 = v3.owner;
         if (v4 == null) continue;
         switch (v4.getOpcode()) {
            case SPARSE_SWITCH:
            case PACKED_SWITCH:
               AttributeContainer2 v5 = ((LocalVariableSpan)v4).getVariableDescriptor().getLocation();
               AbstractInstruction v6 = v5.owner;
               if (v6 == null) {
                  throw new IllegalStateException(String.format("Switch instruction at address/index 0x%x/%d points to the end of the method.", v3.key, v3.subKey));
               }
               if (v6.getOpcode() == Opcode.NOP) {
                  v6 = this.getInstruction(v5.subKey + 1);
               }
               if (v6 != null && v6 instanceof SourceRangeInfo) {
                  if ((v4.getOpcode() != Opcode.PACKED_SWITCH || v6.getOpcode() == Opcode.PACKED_SWITCH_PAYLOAD)
                      && (v4.getOpcode() != Opcode.SPARSE_SWITCH || v6.getOpcode() == Opcode.SPARSE_SWITCH_PAYLOAD)) {
                     if (!v1.add(v5)) {
                        throw new IllegalStateException("Multiple switch instructions refer to the same payload. This is not currently supported. Please file a bug :)");
                     }
                     ((SourceRangeInfo)v6).startPosition = v3;
                     continue;
                  }
                  throw new IllegalStateException(String.format("Switch instruction at address/index 0x%x/%d refers to the wrong type of payload instruction.", v3.key, v3.subKey));
               }
               throw new IllegalStateException(String.format("Switch instruction at address/index 0x%x/%d does not refer to a payload instruction.", v3.key, v3.subKey));
            default:
               break;
         }
      }

      boolean v9;
      do {
         v9 = false;

         for (int v10 = 0; v10 < this.instructions.size(); ++v10) {
            AttributeContainer2 v11 = this.instructions.get(v10);
            AbstractInstruction v12 = v11.owner;
            if (v12 == null) continue;
            switch (v12.getOpcode()) {
               case GOTO: {
                  int v15 = ((LocalVariableSpan)v12).getEndOffset();
                  if (v15 < -128 || v15 > 127) {
                     AbstractInstruction v17;
                     if (v15 >= -32768 && v15 <= 32767) {
                        v17 = new GotoInstruction16(Opcode.GOTO_16, ((LocalVariableSpan)v12).getVariableDescriptor());
                     } else {
                        v17 = new GotoInstruction32(Opcode.GOTO_32, ((LocalVariableSpan)v12).getVariableDescriptor());
                     }
                     this.replaceInstruction(v11.subKey, v17);
                     v9 = true;
                  }
                  break;
               }
               case GOTO_16: {
                  int v14 = ((LocalVariableSpan)v12).getEndOffset();
                  if (v14 < -32768 || v14 > 32767) {
                     GotoInstruction32 v16 = new GotoInstruction32(Opcode.GOTO_32, ((LocalVariableSpan)v12).getVariableDescriptor());
                     this.replaceInstruction(v11.subKey, v16);
                     v9 = true;
                  }
                  break;
               }
               case SPARSE_SWITCH_PAYLOAD:
               case PACKED_SWITCH_PAYLOAD:
                  if (((SourceRangeInfo)v12).startPosition == null) {
                     this.removeInstruction(v10);
                     v10 += -1;
                     v9 = true;
                     break;
                  }
               case ARRAY_PAYLOAD:
                  if ((v11.key & 1) != 0) {
                     int v13 = v11.subKey - 1;
                     AttributeContainer2 v7 = this.instructions.get(v13);
                     AbstractInstruction v8 = v7.owner;
                     assert v8 != null;
                     if (v8.getOpcode() == Opcode.NOP) {
                        this.removeInstruction(v13);
                        v10 += -1;
                     } else {
                        this.insertInstruction(v11.subKey, new NopInstruction(Opcode.NOP));
                        ++v10;
                     }
                     v9 = true;
                  }
                  break;
               default:
                  break;
            }
         }
      } while (v9);

      this.sorted = false;
   }

    private final int findInsertionIndex(@NonNull int[] param1, int param2) {
        int v3;
        while (true) {
            if (param2 >= param1.length) {
                param2 = param1.length - 1;
            }
            if ((v3 = param1[param2]) >= 0) break;
            param2 += -1;
        }
        return v3;
    }

    @NonNull
    private final LabelInstruction lookupInstruction(@NonNull int[] param1, int param2) {
        AttributeContainer2 v3 = this.instructions.get(this.findInsertionIndex(param1, param2));
        return v3.createAttribute();
    }

    @NonNull
    public LabelInstruction lookupInstructionAt(@NonNull AttributeContainer2 param1, @NonNull int[] param2, int param3) {
        AttributeContainer2 v4 = this.instructions.get(this.findInsertionIndex(param2, param3));
        InstructionAnchor v5 = new InstructionAnchor();
        v5.anchor = param1;
        v4.getAttributes().add(v5);
        return v5;
    }

    private final void linkInstruction(@NonNull AttributeContainer2 param1, @NonNull AbstractInstruction param2) {
        param1.owner = param2;
        param2.location = param1;
    }

    private final void resolveSwitches(@NonNull AttributeContainer2 param1, int[] param2, @NonNull Instruction param3) {
        switch (param3.getOpcode().format) {
            case Format10x: {
                this.linkInstruction(param1, this.createNoOperandInstruction((NoOperandInstruction)param3));
                return;
            }
            case Format21s: {
                this.linkInstruction(param1, this.createCompoundInstruction((ShortLiteralInstruction)param3));
                return;
            }
            case Format20bc: {
                this.linkInstruction(param1, this.createIndexedInstruction((IndexedItem)param3));
                return;
            }
            case Format23x: {
                this.linkInstruction(param1, this.createMethodInstruction((ThreeRegisterInstruction2)param3));
                return;
            }
            case Format3rc: {
                this.linkInstruction(param1, this.createFrameInstruction((ReferenceOffsetInstruction)param3));
                return;
            }
            case Format22x: {
                this.linkInstruction(param1, this.createStringInstruction((RegisterIndexInstruction)param3));
                return;
            }
            case Format11x: {
                this.linkInstruction(param1, this.createIntInstruction((OneRegisterInstruction2)param3));
                return;
            }
            case Format22c: {
                this.linkInstruction(param1, this.createLabelInstruction((TwoRegisterReferenceInstruction)param3));
                return;
            }
            case Format21ih: {
                this.linkInstruction(param1, this.createShortPairInstruction((RegisterShortLiteralInstruction)param3));
                return;
            }
            case Format21c: {
                this.linkInstruction(param1, this.createShortInstruction((RegisterReferenceInstruction)param3));
                return;
            }
            case Format30t: {
                this.linkInstruction(param1, this.createInvokeInstruction(param1.key, param2, (ShortBranchInstruction)param3));
                return;
            }
            case Format3rms: {
                this.linkInstruction(param1, this.createTryCatchInstruction((FieldInstruction)param3));
                return;
            }
            case PackedSwitchPayload: {
                this.linkInstruction(param1, this.createNestHostInstruction((ArrayPayloadInstruction)param3));
                return;
            }
            case Format21lh: {
                this.linkInstruction(param1, this.createShortTripleInstruction((RegisterHigh16LiteralInstruction)param3));
                return;
            }
            case Format11n: {
                this.linkInstruction(param1, this.createConditionalBranchInstruction((NibbleLiteralInstruction)param3));
                return;
            }
            case Format31t: {
                this.linkInstruction(param1, this.createConstantDynamicInstruction(param1, param2, (SingleRegisterInstruction2)param3));
                return;
            }
            case Format20t: {
                this.linkInstruction(param1, this.createByteInstruction(param1.key, param2, (IntBranchInstruction)param3));
                return;
            }
            case Format51l: {
                this.linkInstruction(param1, this.createInnerClassInstruction((BoundedElement)param3));
                return;
            }
            case Format21t: {
                this.linkInstruction(param1, this.createSwitchEntryInstruction(param1.key, param2, (SwitchEntryItem)param3));
                return;
            }
            case SparseSwitchPayload: {
                this.linkInstruction(param1, this.createClassInstruction(param1, param2, (ItemSection)param3));
                return;
            }
            case Format22b: {
                this.linkInstruction(param1, this.createTableInstruction((InvokeDynamicInstruction)param3));
                return;
            }
            case Format31i: {
                this.linkInstruction(param1, this.createMethodHandleInstruction((RegisterShortLiteralInstruction2)param3));
                return;
            }
            default: {
                throw new MessageException("Instruction format %s not supported", new Object[]{param3.getOpcode().format});
            }
            case Format22cs: {
                this.linkInstruction(param1, this.createConstantInstruction((TwoRegisterOffsetInstruction)param3));
                return;
            }
            case Format35c: {
                this.linkInstruction(param1, this.createAnnotationInstruction((FiveRegisterInstruction)param3));
                return;
            }
            case Format32x: {
                this.linkInstruction(param1, this.createTypeOperandInstruction((TwoWideRegisterInstruction)param3));
                return;
            }
            case ArrayPayload: {
                this.linkInstruction(param1, this.createPermissionInstruction(param1, param2, (SwitchPayloadInstruction)param3));
                return;
            }
            case Format3rmi: {
                this.linkInstruction(param1, this.createLocalVariableInstruction((RegisterRangeInstruction2)param3));
                return;
            }
            case Format22t: {
                this.linkInstruction(param1, this.createTypeInstruction(param1.key, param2, (TwoRegisterBranchInstruction)param3));
                return;
            }
            case Format12x: {
                this.linkInstruction(param1, this.createGotoInstruction((TwoNibbleRegisterInstruction)param3));
                return;
            }
            case Format35ms: {
                this.linkInstruction(param1, this.createRecordComponentInstruction((IndexedElement)param3));
                return;
            }
            case Format31c: {
                this.linkInstruction(param1, this.createInterfaceMethodInstruction((TypedElement)param3));
                return;
            }
            case Format35mi: {
                this.linkInstruction(param1, this.createAnnotationValueInstruction((MethodInstruction)param3));
                return;
            }
            case Format10t: {
                this.linkInstruction(param1, this.createSimpleInstruction(param1.key, param2, (ByteBranchInstruction)param3));
                return;
            }
            case Format22s:
        }
        this.linkInstruction(param1, this.createFieldInstruction((NamedElement)param3));
    }

    @NonNull
    private final GotoInstruction8 createSimpleInstruction(int param1, int[] param2, @NonNull ByteBranchInstruction param3) {
        return new GotoInstruction8(param3.getOpcode(), this.lookupInstruction(param2, param1 + param3.getOperandIndex()));
    }

    @NonNull
    private final NopInstruction createNoOperandInstruction(@NonNull NoOperandInstruction param1) {
        return new NopInstruction(param1.getOpcode());
    }

    @NonNull
    private final IntOperandInstruction2 createConditionalBranchInstruction(@NonNull NibbleLiteralInstruction param1) {
        return new IntOperandInstruction2(param1.getOpcode(), param1.getRegisterA(), param1.getLiteral());
    }

    @NonNull
    private final SingleRegisterInstruction createIntInstruction(@NonNull OneRegisterInstruction2 param1) {
        return new SingleRegisterInstruction(param1.getOpcode(), param1.getRegisterA());
    }

    @NonNull
    private final DimensionedInstruction createGotoInstruction(@NonNull TwoNibbleRegisterInstruction param1) {
        return new DimensionedInstruction(param1.getOpcode(), param1.getRegisterA(), param1.getRegisterB());
    }

    @NonNull
    private final ThrowVerificationErrorInstruction createIndexedInstruction(@NonNull IndexedItem param1) {
        return new ThrowVerificationErrorInstruction(param1.getOpcode(), param1.getVerificationErrorType(), param1.getReference());
    }

    @NonNull
    private final GotoInstruction16 createByteInstruction(int param1, int[] param2, @NonNull IntBranchInstruction param3) {
        return new GotoInstruction16(param3.getOpcode(), this.lookupInstruction(param2, param1 + param3.getOperandIndex()));
    }

    @NonNull
    private final ShortReferenceInstruction createShortInstruction(@NonNull RegisterReferenceInstruction param1) {
        return new ShortReferenceInstruction(param1.getOpcode(), param1.getRegisterA(), param1.getReference());
    }

    @NonNull
    private final RegisterLiteralInstruction createShortPairInstruction(@NonNull RegisterShortLiteralInstruction param1) {
        return new RegisterLiteralInstruction(param1.getOpcode(), param1.getRegisterA(), param1.getLiteral());
    }

    @NonNull
    private final LongOperandInstruction2 createShortTripleInstruction(@NonNull RegisterHigh16LiteralInstruction param1) {
        return new LongOperandInstruction2(param1.getOpcode(), param1.getRegisterA(), param1.getWideLiteral());
    }

    @NonNull
    private final IntPairInstruction createCompoundInstruction(@NonNull ShortLiteralInstruction param1) {
        return new IntPairInstruction(param1.getOpcode(), param1.getRegisterA(), param1.getLiteral());
    }

    @NonNull
    private final TypeReferenceInstruction2 createSwitchEntryInstruction(int param1, int[] param2, @NonNull SwitchEntryItem param3) {
        return new TypeReferenceInstruction2(param3.getOpcode(), param3.getRegisterA(), this.lookupInstruction(param2, param1 + param3.getOperandIndex()));
    }

    @NonNull
    private final ThreeIntInstructionAlt createTableInstruction(@NonNull InvokeDynamicInstruction param1) {
        return new ThreeIntInstructionAlt(param1.getOpcode(), param1.getRegisterA(), param1.getRegisterB(), param1.getLiteral());
    }

    @NonNull
    private final TypeAndIndexInstruction createLabelInstruction(@NonNull TwoRegisterReferenceInstruction param1) {
        return new TypeAndIndexInstruction(param1.getOpcode(), param1.getRegisterA(), param1.getRegisterB(), param1.getReference());
    }

    @NonNull
    private final TwoRegisterCountInstruction createConstantInstruction(@NonNull TwoRegisterOffsetInstruction param1) {
        return new TwoRegisterCountInstruction(param1.getOpcode(), param1.getRegisterA(), param1.getRegisterB(), param1.getRegisterCount());
    }

    @NonNull
    private final ThreeIntInstruction createFieldInstruction(@NonNull NamedElement param1) {
        return new ThreeIntInstruction(param1.getOpcode(), param1.getRegisterA(), param1.getRegisterB(), param1.getLiteral());
    }

    @NonNull
    private final IntOperandInstruction createTypeInstruction(int param1, int[] param2, @NonNull TwoRegisterBranchInstruction param3) {
        return new IntOperandInstruction(param3.getOpcode(), param3.getRegisterA(), param3.getRegisterB(), this.lookupInstruction(param2, param1 + param3.getOperandIndex()));
    }

    @NonNull
    private final IndexedInstruction createStringInstruction(@NonNull RegisterIndexInstruction param1) {
        return new IndexedInstruction(param1.getOpcode(), param1.getRegisterA(), param1.getRegisterB());
    }

    @NonNull
    private final ThreeRegisterInstruction createMethodInstruction(@NonNull ThreeRegisterInstruction2 param1) {
        return new ThreeRegisterInstruction(param1.getOpcode(), param1.getRegisterA(), param1.getRegisterB(), param1.getRegisterC());
    }

    @NonNull
    private final GotoInstruction32 createInvokeInstruction(int param1, int[] param2, @NonNull ShortBranchInstruction param3) {
        return new GotoInstruction32(param3.getOpcode(), this.lookupInstruction(param2, param1 + param3.getOperandIndex()));
    }

    @NonNull
    private final JumboReferenceInstruction createInterfaceMethodInstruction(@NonNull TypedElement param1) {
        return new JumboReferenceInstruction(param1.getOpcode(), param1.getRegisterA(), param1.getReference());
    }

    @NonNull
    private final ConstantOperandInstruction createMethodHandleInstruction(@NonNull RegisterShortLiteralInstruction2 param1) {
        return new ConstantOperandInstruction(param1.getOpcode(), param1.getRegisterA(), param1.getLiteral());
    }

    @NonNull
    private final ReferenceInstruction createConstantDynamicInstruction(@NonNull AttributeContainer2 param1, int[] param2, @NonNull SingleRegisterInstruction2 param3) {
        LabelInstruction v5;
        int v4 = param1.getKey();
        if (param3.getOpcode() != Opcode.FILL_ARRAY_DATA) {
            v5 = this.lookupInstructionAt(param1, param2, v4 + param3.getOperandIndex());
            return new ReferenceInstruction(param3.getOpcode(), param3.getRegisterA(), v5);
        }
        v5 = this.lookupInstruction(param2, v4 + param3.getOperandIndex());
        return new ReferenceInstruction(param3.getOpcode(), param3.getRegisterA(), v5);
    }

    @NonNull
    private final LocalVariableInstruction createTypeOperandInstruction(@NonNull TwoWideRegisterInstruction param1) {
        return new LocalVariableInstruction(param1.getOpcode(), param1.getRegisterA(), param1.getRegisterB());
    }

    @NonNull
    private final FiveRegisterInstructionImpl createAnnotationInstruction(@NonNull FiveRegisterInstruction param1) {
        return new FiveRegisterInstructionImpl(param1.getOpcode(), param1.getRegisterCount(), param1.getSecondOperand(), param1.getThirdOperand(), param1.getFourthOperand(), param1.getFifthOperand(), param1.getSixthOperand(), param1.getReference());
    }

    @NonNull
    private final SevenIntInstructionAlt createAnnotationValueInstruction(@NonNull MethodInstruction param1) {
        return new SevenIntInstructionAlt(param1.getOpcode(), param1.getRegisterCount(), param1.getSecondOperand(), param1.getThirdOperand(), param1.getFourthOperand(), param1.getFifthOperand(), param1.getSixthOperand(), param1.getVerificationError());
    }

    @NonNull
    private final SevenIntInstruction createRecordComponentInstruction(@NonNull IndexedElement param1) {
        return new SevenIntInstruction(param1.getOpcode(), param1.getRegisterCount(), param1.getSecondOperand(), param1.getThirdOperand(), param1.getFourthOperand(), param1.getFifthOperand(), param1.getSixthOperand(), param1.getCodeOffset());
    }

    @NonNull
    private final TwoOperandTypeInstruction createFrameInstruction(@NonNull ReferenceOffsetInstruction param1) {
        return new TwoOperandTypeInstruction(param1.getOpcode(), param1.getRegisterCount2(), param1.getRegisterCount(), param1.getReference());
    }

    @NonNull
    private final RegisterCountLiteralInstruction createLocalVariableInstruction(@NonNull RegisterRangeInstruction2 param1) {
        return new RegisterCountLiteralInstruction(param1.getOpcode(), param1.getRegisterCount2(), param1.getRegisterCount(), param1.getVerificationError());
    }

    @NonNull
    private final RegisterCountOffsetInstruction createTryCatchInstruction(@NonNull FieldInstruction param1) {
        return new RegisterCountOffsetInstruction(param1.getOpcode(), param1.getRegisterCount2(), param1.getRegisterCount(), param1.getCodeOffset());
    }

    @NonNull
    private final LongOperandInstruction createInnerClassInstruction(@NonNull BoundedElement param1) {
        return new LongOperandInstruction(param1.getOpcode(), param1.getRegisterA(), param1.getWideLiteral());
    }

    @Nullable
    private final AttributeContainer2 createResolvedInstruction(@NonNull AttributeContainer2 param1) {
        Iterator<LabelInstruction> v4;
        AttributeContainer2 v2 = param1;
        AttributeContainer2 v3 = null;
        if (true) {
            v4 = v2.getAttributes().iterator();
        }
        while (true) {
            if (v4.hasNext()) {
                LabelInstruction v5 = v4.next();
                if (!(v5 instanceof InstructionAnchor)) continue;
                if (v3 != null) {
                    throw new IllegalStateException("Multiple switch instructions refer to the same payload. This is not currently supported. Please file a bug :)");
                }
                v3 = ((InstructionAnchor)v5).anchor;
                continue;
            }
            if (v2.subKey == 0) {
                return v3;
            }
            v2 = this.instructions.get(v2.subKey - 1);
            if (v2.owner == null) return v3;
            if (v2.owner.getOpcode() != Opcode.NOP) {
                return v3;
            }
            v4 = v2.getAttributes().iterator();
        }
    }

    @NonNull
    private final ArrayPayload createClassInstruction(@NonNull AttributeContainer2 param1, @NonNull int[] param2, @NonNull ItemSection param3) {
        List<? extends SectionSpan> v4 = param3.getItems();
        if (v4.size() == 0) {
            return new ArrayPayload(0, null);
        }
        AttributeContainer2 v5 = this.createResolvedInstruction(param1);
        int v6 = v5 == null ? 0 : v5.key;
        ArrayList<LabelInstruction> v7 = Lists.newArrayList();
        Iterator<? extends SectionSpan> v8 = v4.iterator();
        while (v8.hasNext()) {
            SectionSpan v9 = v8.next();
            v7.add(this.lookupInstruction(param2, v9.getColumnOffset() + v6));
        }
        return new ArrayPayload(v4.get(0).getLabelIndex(), v7);
    }

    @NonNull
    private final SwitchInstruction createPermissionInstruction(@NonNull AttributeContainer2 param1, @NonNull int[] param2, @NonNull SwitchPayloadInstruction param3) {
        List v4 = param3.getItems();
        if (v4.size() == 0) {
            return new SwitchInstruction(null);
        }
        AttributeContainer2 v5 = this.createResolvedInstruction(param1);
        int v6 = v5 == null ? 0 : v5.key;
        ArrayList<SwitchCaseEntry> v7 = Lists.newArrayList();
        Iterator v8 = v4.iterator();
        while (v8.hasNext()) {
            SectionSpan v9 = (SectionSpan)v8.next();
            v7.add(new SwitchCaseEntry(v9.getLabelIndex(), this.lookupInstruction(param2, v9.getColumnOffset() + v6)));
        }
        return new SwitchInstruction(v7);
    }

    @NonNull
    private final PackedSwitchPayload createNestHostInstruction(@NonNull ArrayPayloadInstruction param1) {
        return new PackedSwitchPayload(param1.getElementWidth(), param1.getArrayElements());
    }

    @NonNull
    private final BuilderDebugItem createDebugInstruction(@NonNull DebugItem2 param1) {
        switch (param1.getDebugItemType()) {
            case 9: {
                NamedNode v2 = (NamedNode)param1;
                return new SetSourceFileDebugItem(v2.getSourceFileReference());
            }
            case 5: {
                LocalVariableDebugItem v2 = (LocalVariableDebugItem)param1;
                return new SimpleVariableDebugItem(v2.getVariableIndex());
            }
            case 10: {
                LineNumberDebugItem3 v2 = (LineNumberDebugItem3)param1;
                return new LineNumberDebugItem2(v2.getLineNumber());
            }
            case 8: {
                return new EpilogueBeginDebugItem2();
            }
            case 3: {
                MethodSignature v2 = (MethodSignature)param1;
                return new MemberDeclaration(v2.getAccessFlags(), v2.getDeclaringType(), v2.getDeclaringTypeRef(), v2.getDescriptorReference());
            }
            case 7: {
                return new PrologueEndDebugItem();
            }
            case 6: {
                InstructionDebugItem v2 = (InstructionDebugItem)param1;
                return new SimpleInstructionDebugItem(v2.getInstructionOffset());
            }
        }
        throw new MessageException("Invalid debug item type: " + param1.getDebugItemType(), new Object[0]);
    }

    private static class InstructionAnchor
    extends LabelInstruction {
        @NonNull
        public AttributeContainer2 anchor;

        private InstructionAnchor() {
        }

    }

    private static interface InstructionTask {
        public void run();
    }

    public static boolean access$isSorted(BytecodeAssembler inst) {
        return inst.sorted;
    }
}
