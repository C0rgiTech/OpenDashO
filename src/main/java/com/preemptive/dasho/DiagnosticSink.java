package com.preemptive.dasho;

import com.preemptive.dasho.EncodedArrayLookup;
import com.preemptive.dasho.ListValue;
import com.preemptive.dasho.MemberLookupMap;
import com.preemptive.dasho.MutableDexPool;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import java.util.List;

public class DiagnosticSink
extends MemberLookupMap<ListValue>
implements EncodedArrayLookup<ListValue, PriorityValue> {
    public DiagnosticSink(@NonNull MutableDexPool param1) {
        super(param1);
    }

    public void addDiagnostic(@NonNull ListValue param1) {
        Integer v2 = this.values.put(param1, 0);
        if (v2 == null) {
            for (PriorityValue priorityValue : param1.getEntries()) {
                this.owner.visitValue(priorityValue);
            }
        }
    }

    @Override
   public List<? extends PriorityValue> collectDiagnostics(ListValue param1) {
      return this.getDiagnostics(param1);
   }

   public List<? extends PriorityValue> getDiagnostics(ListValue param1) {
        return param1.getEntries();
    }
}

