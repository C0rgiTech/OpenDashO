package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.android.dex.AbstractChoiceElement;
import com.preemptive.dasho.android.dex.AbstractObjectElement;
import com.preemptive.dasho.android.dex.AbstractRegexElement;
import com.preemptive.dasho.android.dex.DiagnosticLocation;
import com.preemptive.dasho.android.dex.IndexedTypeItem;
import com.preemptive.dasho.android.dex.MethodNameTypeConstant;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.QualifiedName;
import java.util.ArrayList;
import java.util.List;

public class RowItemFactory {
    public static ListValue createRow(final DiagnosticLocation param0) {
        return new AbstractObjectElement(){

            @Override
            @NonNull
            public List<? extends PriorityValue> getEntries() {
                ArrayList<PriorityValue> v1 = Lists.newArrayList();
                v1.add(new AbstractChoiceElement(){

                    @Override
                    @NonNull
                    public IndexedTypeItem getMethodHandle() {
                        return param0.getSeverity();
                    }
                });
                v1.add(new MethodNameTypeConstant(param0.getDescriptor()));
                v1.add(new AbstractRegexElement(){

                    @Override
                    @NonNull
                    public QualifiedName getPrototype() {
                        return param0.getLocation();
                    }
                });
                v1.addAll(param0.getEntryList());
                return v1;
            }
        };
    }
}
