package com.preemptive.dasho.bytecode.analysis;

import com.preemptive.dasho.gui.controls.AbstractModelType;
import com.preemptive.dasho.project.rules.PatternMatcher2;
import com.preemptive.dasho.support.collections.PredicateRegistry;
import com.preemptive.dasho.support.text.StringUtils;
import java.lang.reflect.Modifier;

public class TypeMatcher {
    public static boolean matchesSimpleName(AbstractModelType param0, String param1) {
        return StringUtils.isNumeric(param1) || PredicateRegistry.lookup(param1).accept(param0.getSize());
    }

    public static boolean matchesName(AbstractModelType param0, String param1, boolean param2) {
        return StringUtils.isNumeric(param1) || new PatternMatcher2(param1, param2).matches(param0);
    }

    public static String describeModifiers(int param0, String param1) {
        StringBuilder v2 = new StringBuilder(Modifier.toString(param0));
        if (v2.length() > 0) {
            v2.append(' ');
        }
        if ((param0 & 0x4000) != 0) {
            v2.append("enum ");
        } else if ((param0 & 0x2000) != 0) {
            v2.append("@interface ");
        } else if (Modifier.isInterface(param0)) {
            v2.append("interface ");
        } else {
            v2.append("class ");
        }
        v2.append(param1);
        return v2.toString();
    }
}
