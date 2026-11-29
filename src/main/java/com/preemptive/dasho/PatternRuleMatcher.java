package com.preemptive.dasho;

import com.preemptive.dasho.NamedFeature;
import com.preemptive.dasho.PatternMatchType;
import com.preemptive.dasho.PatternMatcher2;
import com.preemptive.dasho.TextAndEscape;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class PatternRuleMatcher {
    private final PatternMatcher2 ruleContext;
    private final Pattern pattern;

    public PatternRuleMatcher(TextAndEscape param1) throws PatternSyntaxException {
        this.ruleContext = new PatternMatcher2(param1.escapeSource(), PatternMatchType.REGULAR_EXPRESSION);
        this.pattern = Pattern.compile(param1.getEscapedText());
    }

    public boolean matchesRule(NamedFeature param1) {
        if (!this.ruleContext.matches(param1)) return false;
        if (!this.pattern.matcher(param1.getName2()).matches()) return false;
        return true;
    }
}

