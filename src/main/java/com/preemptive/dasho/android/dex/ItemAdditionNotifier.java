package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.support.collections.ListValue;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.RowItemFactory;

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
