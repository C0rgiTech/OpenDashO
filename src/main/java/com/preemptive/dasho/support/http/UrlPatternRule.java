package com.preemptive.dasho.support.http;

import com.preemptive.dasho.android.dex.AbstractDebugItemView;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.project.rules.PathMatchInfo;
import com.preemptive.dasho.project.rules.PathMatchMode;
import com.preemptive.dasho.support.io.PathSpec2;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UrlPatternRule
extends AbstractDebugItemView {
    private static final Logger LOG = ResourceLoader.getLogger(UrlPatternRule.class);
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{(.*)\\}");
    private static final Set<String> REGISTERED_RULES = new HashSet<String>();
    private final String patternText = null;
    private final PathMatchMode patternKind = null;
    private final int matchOrder = 0;
    private final Pattern compiledPattern = null;
    private final String sortKey = null;

    @Override
    public int compareTo(PathSpec2 param1) {
        if (param1 instanceof UrlPatternRule) {
            UrlPatternRule v2 = (UrlPatternRule)param1;
            return v2.sortKey.compareTo(this.sortKey);
        }
        return super.compareTo(param1);
    }

    public Matcher matcher(String param1) {
        int v2 = param1.indexOf(63);
        if (v2 >= 0) {
            return this.compiledPattern.matcher(param1.substring(0, v2));
        }
        return this.compiledPattern.matcher(param1);
    }

    @Override
    public int getMatcherIndex() {
        return this.matchOrder;
    }

    @Override
    public PathMatchMode getGroup() {
        return this.patternKind;
    }

    @Override
    public String getDeclaration() {
        return this.patternText;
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
        Matcher v2 = this.matcher(param1);
        if (v2.matches()) {
            return new UrlMatchResult(this, param1, v2);
        }
        return null;
    }

    static {
        REGISTERED_RULES.add("/./");
        REGISTERED_RULES.add("/../");
        REGISTERED_RULES.add("//");
    }

    private static class UrlMatchResult
    implements PathMatchInfo {
        private final UrlPatternRule rule;
        private final String path;
        private final Matcher matcher;

        public UrlMatchResult(UrlPatternRule param1, String param2, Matcher param3) {
            this.rule = param1;
            this.path = param2;
            this.matcher = param3;
        }

        @Override
        public String getPathMatch() {
            int v1;
            if (this.rule.getGroup() == PathMatchMode.PREFIX_GLOB && this.matcher.groupCount() >= 1 && (v1 = this.matcher.start(1)) > 0) {
                if (this.path.charAt(v1 - 1) == '/') {
                    v1 += -1;
                }
                return this.path.substring(0, v1);
            }
            return this.path;
        }

        @Override
        public String getPathInfo() {
            String v1;
            if (this.rule.getGroup() == PathMatchMode.PREFIX_GLOB && this.matcher.groupCount() >= 1) {
                v1 = this.matcher.group(1);
                if ("".equals(v1)) {
                    return "/";
                }
            } else {
                return null;
            }
            return v1;
        }

        public String toString() {
            return this.getClass().getSimpleName() + "[pathSpec=" + this.rule + ", path=\"" + this.path + "\", matcher=" + this.matcher + ']';
        }
    }
}
