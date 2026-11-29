package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.collections.FunctionConverter;
import com.preemptive.dasho.android.dex.ImmutableList;
import com.preemptive.dasho.annotations.NonNull;
import javax.annotation.Nullable;

public final class StringFilterChain {
    private static final FunctionConverter<String, CharSequence> predicate = new FunctionConverter<String, CharSequence>(){

        public String apply(@NonNull CharSequence param1) {
            return param1.toString();
        }

        public boolean test(@NonNull CharSequence param1) {
            return param1 instanceof String;
        }

        @NonNull
        public String extractMatch(@NonNull CharSequence param1) {
            return param1.toString();
        }
    };

    @NonNull
    public static ImmutableList<String> filterIterable(@Nullable Iterable<? extends CharSequence> param0) {
        return predicate.transformIterator(param0);
    }
}
