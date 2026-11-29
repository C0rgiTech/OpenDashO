package com.preemptive.dasho;

import com.preemptive.dasho.ClassModel;
import com.preemptive.dasho.StringUtils;
import java.util.Comparator;

public class IndexComparator
implements Comparator<ClassModel> {
    @Override
    public int compare(ClassModel param1, ClassModel param2) {
        if (param1 == null && param2 == null) {
            return 0;
        }
        if (param1 == null) {
            return -1;
        }
        if (param2 == null) {
            return 1;
        }
        return StringUtils.indexOf(param1.getName(), param2.getName());
    }
}

