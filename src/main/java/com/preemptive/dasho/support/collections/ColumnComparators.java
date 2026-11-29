package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.http.server.AbstractResourceHandle;
import java.text.Collator;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;

public class ColumnComparators {
    private static Comparator<? super AbstractResourceHandle> NAME_COMPARATOR = new Comparator<AbstractResourceHandle>(){
        private final Collator collator = Collator.getInstance(Locale.ENGLISH);

        @Override
        public int compare(AbstractResourceHandle param1, AbstractResourceHandle param2) {
            return this.collator.compare(param1.getName2(), param2.getName2());
        }
    };
    private static Comparator<? super AbstractResourceHandle> REVERSE_NAME_COMPARATOR = Collections.reverseOrder(NAME_COMPARATOR);
    private static Comparator<? super AbstractResourceHandle> SIZE_COMPARATOR = new Comparator<AbstractResourceHandle>(){

        @Override
        public int compare(AbstractResourceHandle param1, AbstractResourceHandle param2) {
            return Long.compare(param1.getSize(), param2.getSize());
        }
    };
    private static Comparator<? super AbstractResourceHandle> REVERSE_SIZE_COMPARATOR = Collections.reverseOrder(SIZE_COMPARATOR);
    private static Comparator<? super AbstractResourceHandle> TIME_COMPARATOR = new Comparator<AbstractResourceHandle>(){

        @Override
        public int compare(AbstractResourceHandle param1, AbstractResourceHandle param2) {
            return Long.compare(param1.getLastModified(), param2.getLastModified());
        }
    };
    private static Comparator<? super AbstractResourceHandle> REVERSE_TIME_COMPARATOR = Collections.reverseOrder(TIME_COMPARATOR);

    public static Comparator<? super AbstractResourceHandle> bySize(boolean param0) {
        if (param0) {
            return SIZE_COMPARATOR;
        }
        return REVERSE_SIZE_COMPARATOR;
    }

    public static Comparator<? super AbstractResourceHandle> byName(boolean param0) {
        if (param0) {
            return NAME_COMPARATOR;
        }
        return REVERSE_NAME_COMPARATOR;
    }

    public static Comparator<? super AbstractResourceHandle> byTime(boolean param0) {
        if (param0) {
            return TIME_COMPARATOR;
        }
        return REVERSE_TIME_COMPARATOR;
    }
}
