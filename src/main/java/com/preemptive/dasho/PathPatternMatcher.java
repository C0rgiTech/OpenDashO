package com.preemptive.dasho;

import com.preemptive.dasho.ClassRuleFormatter;
import com.preemptive.dasho.NonNull;
import com.preemptive.exception.DashOError;
import java.util.regex.Pattern;

public class PathPatternMatcher {
    private static final Pattern WINDOWS_ABSOLUTE_PATH = Pattern.compile("^[a-zA-Z]:[\\\\/].*");
    private final String patternText;
    private Pattern pattern;

    public PathPatternMatcher(boolean param1, @NonNull String param2, boolean param3) {
        this.patternText = this.normalizePattern(param2, param3);
        if (param1) {
            this.pattern = Pattern.compile(param2);
            return;
        }
        if (!ClassRuleFormatter.isPattern(param2)) return;
        this.pattern = Pattern.compile(ClassRuleFormatter.globToRegex(param2, ClassRuleFormatter.WildcardPattern.SINGLE_PATH));
    }

    public boolean matches(@NonNull String param1) {
        boolean bl;
        if (this.pattern == null) {
            bl = this.patternText.equals(param1);
            return bl;
        }
        bl = this.pattern.matcher(param1).matches();
        return bl;
    }

    private final String normalizePattern(String param1, boolean param2) {
        if (!(param1.startsWith("/") || param1.startsWith("\\") || WINDOWS_ABSOLUTE_PATH.matcher(param1).matches() || !param2 && param1.contains("/"))) {
            return param1;
        }
        throw new DashOError("Invalid items name: " + param1);
    }
}

