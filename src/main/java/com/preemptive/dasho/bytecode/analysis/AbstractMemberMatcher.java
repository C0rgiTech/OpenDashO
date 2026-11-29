package com.preemptive.dasho.bytecode.analysis;

import com.preemptive.dasho.bytecode.instructions.BlockFrameBuilder;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.instructions.CodeBlock;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;
import com.preemptive.dasho.bytecode.instructions.MethodNodeList;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.bytecode.instructions.OperandStack;
import java.util.HashMap;
import java.util.Map;

public abstract class AbstractMemberMatcher
extends BlockFrameBuilder {
    private final boolean matchAll;

    public AbstractMemberMatcher(BytecodeMethodModel param1, MethodNodeList param2, boolean param3) {
        super(param1, param2);
        this.matchAll = param3;
    }

    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     */
    @Override
   public boolean mergeFrames(
      @NonNull InstructionBlockList param1,
      @NonNull InstructionBlockList param2,
      @NonNull OperandStack param3,
      @NonNull Map<InstructionBlockList, Integer> param4
   ) {
      int v5 = (Integer)param4.get(param2);
      int v6 = (Integer)param4.get(param1);
      if (v6 >= v5 || !param3.isEmpty()) {
         return super.mergeFrames(param1, param2, param3, param4);
      } else if (!this.matchAll) {
         return false;
      } else {
         if (param1.getOwner() == param2.getOwner()) {
            param1.getOwner().replaceEntry(param1, param2);
         } else {
            var v7 = new HashMap();
            CodeBlock v8 = param1;

            MethodNodeList v9;
            do {
               v9 = ((CodeBlock)v8).getOwner();
               v7.put(v9, v8);
               v8 = v9;
            } while (v9 != null);

            v9 = null;
            CodeBlock v10 = param2;
            CodeBlock v11 = param2.getOwner();

            CodeBlock v12;
            do {
               v12 = (CodeBlock)v7.get(v11);
               if (v12 != null) {
                  v9 = (MethodNodeList)v11;
                  break;
               }

               v10 = v11;
               v11 = v11.getOwner();
            } while (v11 != null);

            if (v9 == null) {
               throw new RuntimeException(); // no message in bytecode
            }

            v9.replaceEntry(v12, (CodeBlock)v10);
         }

         return false;
      }
   }
}
