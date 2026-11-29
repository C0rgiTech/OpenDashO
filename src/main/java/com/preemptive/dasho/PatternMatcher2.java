package com.preemptive.dasho;

import com.preemptive.dasho.ClassRuleFormatter;
import com.preemptive.dasho.HtmlTextUtils;
import com.preemptive.dasho.NamedFeature;
import com.preemptive.dasho.PatternMatchType;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class PatternMatcher2 {
    private final boolean caseSensitive;
    private Set<String> patternCache;
    private List<Pattern> patternList;

    public PatternMatcher2(String param1, boolean param2) {
        this(param1, param2 ? PatternMatchType.REGULAR_EXPRESSION : (ClassRuleFormatter.isPattern(param1) ? PatternMatchType.GLOB : PatternMatchType.PLAIN));
    }

   public PatternMatcher2(String param1, PatternMatchType param2) {
      if (HtmlTextUtils.emptyToNull(param1) == null) {
         this.caseSensitive = true;
      } else {
         var v3 = Arrays.stream(param1.trim().split(";")).map(String::trim).collect(Collectors.toSet());
         if (v3.remove("") && v3.size() == 0) {
            throw new IllegalArgumentException("Invalid annotation criteria: " + param1);
         } else {
            switch (param2) {
               case REGULAR_EXPRESSION:
               case GLOB:
                  this.patternList = v3.stream()
                     .map(
                        param1x -> param2 == PatternMatchType.REGULAR_EXPRESSION
                           ? Pattern.compile(param1x)
                           : Pattern.compile(ClassRuleFormatter.globToRegex(param1x, ClassRuleFormatter.WildcardPattern.SINGLE_SEGMENT))
                     )
                     .collect(Collectors.toList());
                  this.caseSensitive = this.patternList.isEmpty();
                  break;
               case PLAIN:
               default:
                  this.patternCache = v3;
                  this.caseSensitive = this.patternCache.isEmpty();
            }
         }
      }
   }

    public boolean matches(NamedFeature param1) {
        if (this.caseSensitive) {
            return true;
        }
        Set<String> v2 = param1.getClassNames();
        if (this.patternList == null) {
            return v2.containsAll(this.patternCache);
        }
        if (v2.size() == 0) {
            return false;
        }
        for (Pattern v4 : this.patternList) {
            boolean v5 = false;
            for (String v7 : v2) {
                if (!v4.matcher(v7).matches()) continue;
                v5 = true;
                break;
            }
            if (v5) continue;
            return false;
        }
        return true;
    }
}

