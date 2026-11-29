package com.preemptive.dasho;

import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ClassRuleFormatter;
import com.preemptive.dasho.NonNull;
import java.util.Collection;
import java.util.Iterator;
import java.util.regex.Pattern;

public class PatternSpec {
    private final Pattern pattern;
    private final String literal;

    public PatternSpec(@NonNull String param1, boolean param2, @NonNull ClassRuleFormatter.WildcardPattern param3) {
        if (param2) {
            this.literal = null;
            this.pattern = Pattern.compile(param1);
            return;
        }
        if (!ClassRuleFormatter.isPattern(param1)) {
            this.pattern = null;
            this.literal = param1;
            return;
        }
        this.literal = null;
        this.pattern = Pattern.compile(ClassRuleFormatter.globToRegex(param1, param3));
    }

    public int hashCode() {
        if (this.isRegex()) {
            return this.pattern.hashCode();
        }
        return this.literal.hashCode();
    }

    public boolean equals(Object param1) {
        if (param1 instanceof PatternSpec) {
            PatternSpec v2 = (PatternSpec)param1;
            if (this.isRegex()) {
                if (!v2.isRegex()) {
                    return false;
                }
            } else {
                return this.literal.equals(v2.literal);
            }
            return this.pattern.pattern().equals(v2.pattern.pattern());
        }
        return false;
    }

    public boolean isRegex() {
        if (this.pattern == null) return false;
        return true;
    }

    public boolean matches(String param1) {
        if (this.isRegex()) {
            return this.pattern.matcher(param1).matches();
        }
        return this.literal.equals(param1);
    }

    public static boolean equalsPattern(@NonNull PatternSpec param0, ClassName param1) {
        return param0.matches(param1.getDottedName());
    }

    public static boolean containsMatch(@NonNull Collection<PatternSpec> param0, @NonNull ClassName param1) {
        PatternSpec v3;
        Iterator<PatternSpec> v2 = param0.iterator();
        do {
            if (v2.hasNext()) continue;
            return false;
        } while (!(v3 = v2.next()).matches(param1.getDottedName()));
        return true;
    }

    public static boolean matchesAnyOf(@NonNull Collection<PatternSpec> param0, @NonNull Collection<ClassName> param1) {
        for (PatternSpec v3 : param0) {
            boolean v4 = false;
            for (ClassName v6 : param1) {
                if (!PatternSpec.equalsPattern(v3, v6)) continue;
                v4 = true;
            }
            if (!v4) {
                return false;
            }
        }
        return true;
    }
}

