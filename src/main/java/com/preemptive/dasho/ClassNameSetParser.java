package com.preemptive.dasho;

import com.preemptive.dasho.ClassRuleFormatter;
import com.preemptive.dasho.HtmlTextUtils;
import com.preemptive.dasho.InvalidSupertypeExpressionException;
import com.preemptive.dasho.PatternSpec;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;
import javax.lang.model.SourceVersion;

public class ClassNameSetParser {
    public Set<PatternSpec> parse(String param12, boolean param2) {
        if (HtmlTextUtils.emptyToNull(param12) == null) {
            return Collections.emptySet();
        }
        Set<String> v3 = Arrays.stream(param12.trim().split("\\s*;\\s*")).collect(Collectors.toSet());
        if (!param2) {
            for (String v5 : v3) {
                if (ClassRuleFormatter.isPattern(v5) || SourceVersion.isName(v5)) continue;
                throw new InvalidSupertypeExpressionException(param12);
            }
        }
        return v3.stream().map(param1 -> new PatternSpec((String)param1, param2, ClassRuleFormatter.WildcardPattern.SINGLE_SEGMENT)).collect(Collectors.toSet());
    }
}

