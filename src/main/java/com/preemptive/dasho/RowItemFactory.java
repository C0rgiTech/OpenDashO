package com.preemptive.dasho;

import com.preemptive.dasho.AbstractChoiceElement;
import com.preemptive.dasho.AbstractObjectElement;
import com.preemptive.dasho.AbstractRegexElement;
import com.preemptive.dasho.DiagnosticLocation;
import com.preemptive.dasho.IndexedTypeItem;
import com.preemptive.dasho.ListValue;
import com.preemptive.dasho.Lists;
import com.preemptive.dasho.MethodNameTypeConstant;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.QualifiedName;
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

