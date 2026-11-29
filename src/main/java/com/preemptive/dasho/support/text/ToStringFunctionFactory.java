package com.preemptive.dasho.support.text;

import com.preemptive.dasho.support.collections.Function;
import com.preemptive.dasho.support.validation.Preconditions;

public final class ToStringFunctionFactory {
    public static Function<Object, String> createToStringFunction() {
        return ToStringFunction.INSTANCE;
    }

    private static final class ToStringFunction
    implements Function<Object, String> {
        public static final ToStringFunction INSTANCE = new ToStringFunction();

        public static ToStringFunction[] values() {
            return new ToStringFunction[]{INSTANCE};
        }

        public static ToStringFunction valueOf(String param0) {
            if (param0 == null || !param0.equals("INSTANCE")) {
                throw new IllegalArgumentException("No enum constant " + param0);
            }
            return INSTANCE;
        }

        @Override
        public String apply(Object param1) {
            Preconditions.checkNotNull(param1);
            return param1.toString();
        }

        @Override
        public String toString() {
            return "Functions.toStringFunction()";
        }
    }
}
