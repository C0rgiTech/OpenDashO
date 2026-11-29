package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.project.model.JavaTypeProperty;
import com.preemptive.dasho.support.text.StringUtils;
import java.util.Comparator;

public class NamedEntryComparator
implements Comparator<JavaTypeProperty> {
    @Override
    public int compare(JavaTypeProperty param1, JavaTypeProperty param2) {
        if (param1 == null && param2 == null) {
            return 0;
        }
        if (param1 == null) {
            return -1;
        }
        if (param2 == null) {
            return 1;
        }
        int v3 = StringUtils.indexOf(param1.getName(), param2.getName());
        if (v3 != 0) return v3;
        return StringUtils.indexOf(param1.getSignature(), param2.getSignature());
    }
}
