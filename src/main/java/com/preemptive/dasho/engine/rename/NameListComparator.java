package com.preemptive.dasho.engine.rename;

import com.preemptive.dasho.support.collections.Function;
import com.preemptive.dasho.support.collections.Lists;
import com.preemptive.dasho.support.text.ToStringFunctionFactory;
import java.util.List;

public class NameListComparator {
    private static final Function<Object, String> nameCache = ToStringFunctionFactory.createToStringFunction();

    public static boolean areSameNames(List<? extends CharSequence> param0, List<? extends CharSequence> param1) {
        return Lists.transformList(param0, nameCache).equals(Lists.transformList(param1, nameCache));
    }
}
