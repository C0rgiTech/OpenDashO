package com.preemptive.dasho.engine.flow;

import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class RandomInstructionInjector {
    private final List<Integer> primarySequence;
    private final List<Integer> fallbackSequence;

    public RandomInstructionInjector(Random param1) {
        this(Arrays.asList(param1.nextInt(4) + 2, 0), Arrays.asList(1, 0));
    }

    public RandomInstructionInjector(List<Integer> param1, List<Integer> param2) {
        this.primarySequence = Collections.unmodifiableList(new ArrayList<Integer>(param1));
        this.fallbackSequence = Collections.unmodifiableList(new ArrayList<Integer>(param2));
    }

    public int inject(InstructionBlockList param1, int param2) {
        param1.setEntry(param2++, BytecodeInstruction.create(89));
        param2 = this.writeSequence(param1, param2, this.primarySequence);
        param1.setEntry(param2++, BytecodeInstruction.create(95));
        param2 = this.writeSequence(param1, param2, this.fallbackSequence);
        param1.setEntry(param2++, BytecodeInstruction.create(112));
        return param2;
    }

   private final int writeSequence(InstructionBlockList param1, int param2, List<Integer> param3) {
      for (int v4 = 2; v4 < param3.size(); v4++) {
         param1.setEntry(param2++, BytecodeInstruction.create(89));
      }

      int var7 = 0;

      while (true) {
         int v5 = (Integer)param3.get(var7);
         boolean v6 = var7 == 0;
         if (!v6 || v5 != 1) {
            if (v5 != 0) {
               param2 = param1.insertAt(param2, v5);
               if (!v6) {
                  param1.setEntry(param2++, BytecodeInstruction.create(96));
               }
            }

            if (var7 >= param3.size() - 1) {
               return param2;
            }

            param1.setEntry(param2++, BytecodeInstruction.create(104));
         }

         var7++;
      }
   }
}
