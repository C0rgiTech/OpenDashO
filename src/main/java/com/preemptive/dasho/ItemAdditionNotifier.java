package com.preemptive.dasho;

import com.preemptive.dasho.CallSiteArrayLookup;
import com.preemptive.dasho.DiagnosticLocation;
import com.preemptive.dasho.DiagnosticSink;
import com.preemptive.dasho.ListValue;
import com.preemptive.dasho.MemberCollectionMap;
import com.preemptive.dasho.MutableDexPool;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.RowItemFactory;

public class ItemAdditionNotifier
extends MemberCollectionMap<DiagnosticLocation>
implements CallSiteArrayLookup<DiagnosticLocation, ListValue> {
    public ItemAdditionNotifier(@NonNull MutableDexPool param1) {
        super(param1);
    }

    public void notifyAdded(DiagnosticLocation param1) {
        Integer v2 = this.values.put(param1, 0);
        if (v2 == null) {
            ((DiagnosticSink)this.owner.encodedArrayPool).addDiagnostic(this.resolveElement(param1));
        }
    }

    public ListValue resolveElement(DiagnosticLocation param1) {
        return RowItemFactory.createRow(param1);
    }

    @Override
    public ListValue getEncodedArrayKey(@NonNull DiagnosticLocation param1) {
        return this.resolveElement(param1);
    }

}

