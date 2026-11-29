package com.preemptive.dasho.support.io;

import com.preemptive.dasho.android.dex.AbstractDebugItemView;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.project.rules.PathMatchInfo;
import com.preemptive.dasho.project.rules.PathMatchMode;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.http.UrlPatternRule;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RegexPathSpec
extends AbstractDebugItemView {
    private static final Logger LOG = ResourceLoader.getLogger(UrlPatternRule.class);
    private static final Map<Character, String> patternCache = new HashMap<Character, String>();
    private final String pattern;
    private final PathMatchMode pathSpecGroup;
    private final int groupCount;
    private final int minLength;
    private final Pattern compiledPattern;

   public RegexPathSpec(String param1) {
      String v2;
      if (param1.startsWith("regex|")) {
         v2 = param1.substring(6);
      } else {
         v2 = param1;
      }

      int v3 = v2.length();
      boolean v4 = false;
      boolean v5 = false;
      var v6 = new StringBuilder();
      int v7 = 0;
      int v8 = 0;

      for (int v9 = 0; v9 < v2.length(); v9++) {
         int v10 = v2.charAt(v9);
         switch (v10) {
            case '$':
            case '\'':
            case '(':
            case ')':
            case '^':
               break;
            case '*':
            case '+':
            case '.':
            case '?':
            case '|':
               v6.append('g');
               break;
            case '/':
               if (!v4 && !v5) {
                  v7++;
               }
               break;
            case '[':
               v4 = true;
               break;
            case ']':
               v4 = false;
               v6.append('g');
               break;
            case '{':
               v5 = true;
               break;
            case '}':
               v5 = false;
               break;
            default:
               if (!v4 && !v5 && Character.isLetterOrDigit(v10)) {
                  if (v8 == '\\') {
                     var v11 = patternCache.get(v10);
                     if (v11 != null) {
                        throw new IllegalArgumentException(
                           String.format("%s does not support \\%c (%s) for \"%s\"", this.getClass().getSimpleName(), v10, v11, v2)
                        );
                     }

                     switch (v10) {
                        case 'D':
                        case 'S':
                        case 'W':
                        case 'd':
                        case 'w':
                           v6.append('g');
                           break;
                        default:
                           v6.append('l');
                     }
                  } else {
                     v6.append('l');
                  }
               }
         }

         v8 = v10;
      }

      Pattern var12 = Pattern.compile(v2);
      String var13 = v6.toString();
      PathMatchMode var14;
      if (Pattern.matches("^l*$", var13)) {
         var14 = PathMatchMode.EXACT;
      } else if (Pattern.matches("^l*g+", var13)) {
         var14 = PathMatchMode.PREFIX_GLOB;
      } else if (Pattern.matches("^g+l+.*", var13)) {
         var14 = PathMatchMode.SUFFIX_GLOB;
      } else {
         var14 = PathMatchMode.MIDDLE_GLOB;
      }

      this.pattern = v2;
      this.pathSpecGroup = var14;
      this.groupCount = v7;
      this.minLength = v3;
      this.compiledPattern = var12;
      if (LOG.isDebugEnabled()) {
         LOG.debug("Creating RegexPathSpec[{}] (signature: [{}], group: {})", this.pattern, var13, this.pathSpecGroup);
      }
   }

    public Matcher getMatcher(String param1) {
        int v2 = param1.indexOf(63);
        if (v2 >= 0) {
            return this.compiledPattern.matcher(param1.substring(0, v2));
        }
        return this.compiledPattern.matcher(param1);
    }

    @Override
    public int getMatcherIndex() {
        return this.minLength;
    }

    @Override
    public PathMatchMode getGroup() {
        return this.pathSpecGroup;
    }

    @Override
    public String getDeclaration() {
        return this.pattern;
    }

    @Override
    public String getPrefix() {
        return null;
    }

    @Override
    public String getSuffix() {
        return null;
    }

    @Override
    public PathMatchInfo match(String param1) {
        Matcher v2 = this.getMatcher(param1);
        if (v2.matches()) {
            return new RegexPathMatch(this, param1, v2);
        }
        return null;
    }

    static {
        patternCache.put(Character.valueOf('s'), "any whitespace");
        patternCache.put(Character.valueOf('n'), "newline");
        patternCache.put(Character.valueOf('r'), "carriage return");
        patternCache.put(Character.valueOf('t'), "tab");
        patternCache.put(Character.valueOf('f'), "form-feed");
        patternCache.put(Character.valueOf('b'), "bell");
        patternCache.put(Character.valueOf('e'), "escape");
        patternCache.put(Character.valueOf('c'), "control char");
    }

    private class RegexPathMatch
    implements PathMatchInfo {
        private final RegexPathSpec outerInstance;
        private final String path;
        private final Matcher matcher;

        public RegexPathMatch(RegexPathSpec param2, String param3, Matcher param4) {
            this.outerInstance = param2;
            this.path = param3;
            this.matcher = param4;
        }

        @Override
        public String getPathMatch() {
            try {
                String v1 = this.matcher.group("name");
                if (v1 != null) {
                    return v1;
                }
            }
            catch (IllegalArgumentException illegalArgumentException) {}
            if (this.outerInstance.getGroup() != PathMatchMode.PREFIX_GLOB) return this.path;
            if (this.matcher.groupCount() < 1) return this.path;
            int v1 = this.matcher.start(1);
            if (v1 <= 0) return this.path;
            if (this.path.charAt(v1 - 1) != '/') return this.path.substring(0, v1);
            return this.path.substring(0, v1 += -1);
        }

        @Override
        public String getPathInfo() {
            String v1;
            try {
                v1 = this.matcher.group("info");
                if (v1 != null) {
                    return v1;
                }
            }
            catch (IllegalArgumentException illegalArgumentException) {}
            if (this.outerInstance.getGroup() != PathMatchMode.PREFIX_GLOB) return null;
            if (this.matcher.groupCount() < 1) return null;
            v1 = this.matcher.group(1);
            if (!"".equals(v1)) return v1;
            return "/";
        }

        public String toString() {
            return this.getClass().getSimpleName() + "[pathSpec=" + this.outerInstance + ", path=\"" + this.path + "\", matcher=" + this.matcher + ']';
        }
    }
}
