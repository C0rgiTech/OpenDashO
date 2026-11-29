package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.android.dex.AbstractObjectElement;
import com.preemptive.dasho.android.dex.ClassMetadata;
import com.preemptive.dasho.support.collections.FluentIterable;
import com.preemptive.dasho.support.collections.Function;
import com.preemptive.dasho.bytecode.instructions.InstructionValueUtil;
import com.preemptive.dasho.support.collections.IterableComparisonUtils;
import com.preemptive.dasho.support.collections.IteratorBackedList;
import com.preemptive.dasho.support.collections.ListValue;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.Predicate;
import com.preemptive.dasho.support.collections.PriorityValue;
import java.util.Iterator;
import java.util.List;
import java.util.SortedSet;
import javax.annotation.Nullable;

public class ConstantPoolEntrySelector {
    private static final Predicate<ClassMetadata> valueFilter = new Predicate<ClassMetadata>(){

        @Override
        public boolean test(ClassMetadata param1) {
            PriorityValue v2 = param1.getDeclaringClass();
            if (v2 == null) return false;
            if (InstructionValueUtil.isZero(v2)) return false;
            return true;
        }
    };
    private static final Function<ClassMetadata, PriorityValue> valueMapper = new Function<ClassMetadata, PriorityValue>(){

        @Override
        public PriorityValue apply(ClassMetadata param1) {
            PriorityValue v2 = param1.getDeclaringClass();
            if (v2 == null) {
                return ConstantValueFactory.parseValue(param1.getType());
            }
            return v2;
        }
    };

    @Nullable
    public static ListValue selectEntries(final @NonNull SortedSet<? extends ClassMetadata> param0) {
        final int v1 = IterableComparisonUtils.indexOf(param0, valueFilter);
        if (v1 > -1) {
            return new AbstractObjectElement(){

                @Override
                @NonNull
                public List<? extends PriorityValue> getEntries() {
                    return new IteratorBackedList<PriorityValue>(){

                        @Override
                        @NonNull
                        public Iterator<PriorityValue> iterator() {
                            return FluentIterable.createmy(param0).limit(v1 + 1).filter(valueMapper).iterator();
                        }

                        @Override
                        public int size() {
                            return v1 + 1;
                        }
                    };
                }
            };
        }
        return null;
    }
}
