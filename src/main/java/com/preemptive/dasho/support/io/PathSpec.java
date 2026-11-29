package com.preemptive.dasho.support.io;

import com.preemptive.dasho.android.dex.AbstractDebugItemView;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.project.rules.PathMatchInfo;
import com.preemptive.dasho.project.rules.PathMatchMode;
import com.preemptive.dasho.support.http.server.ResourceLoader;

public class PathSpec
extends AbstractDebugItemView {
    private static final Logger LOG = ResourceLoader.getLogger(PathSpec.class);
    private final String pathSpec;
    private final PathMatchMode group;
    private final int segmentCount;
    private final int pathDepth;
    private final int prefixLength;
    private final String prefix;
    private final String suffix;
    private final PathMatchInfo matchedPath;

   public PathSpec(String param1) {
      if (param1 == null) {
         param1 = "";
      }

      if (param1.startsWith("servlet|")) {
         param1 = param1.substring(8);
      }

      validatePathSpec(param1);
      if (param1.isEmpty()) {
         this.pathSpec = "";
         this.group = PathMatchMode.ROOT;
         this.segmentCount = -1;
         this.pathDepth = 1;
         this.prefixLength = 0;
         this.prefix = null;
         this.suffix = null;
         this.matchedPath = PathMatchInfo.createFrom("", "/");
      } else if ("/".equals(param1)) {
         this.pathSpec = "/";
         this.group = PathMatchMode.DEFAULT;
         this.segmentCount = -1;
         this.pathDepth = 1;
         this.prefixLength = 0;
         this.prefix = null;
         this.suffix = null;
         this.matchedPath = null;
      } else {
         int v2 = param1.length();
         PathMatchMode v3;
         String v4;
         String v5;
         PathMatchInfo v6;
         if (param1.charAt(0) == '/' && param1.endsWith("/*")) {
            v3 = PathMatchMode.PREFIX_GLOB;
            v4 = param1.substring(0, v2 - 2);
            v5 = null;
            v6 = PathMatchInfo.createFrom(v4, null);
         } else if (param1.charAt(0) == '*' && param1.length() > 1) {
            v3 = PathMatchMode.SUFFIX_GLOB;
            v4 = null;
            v5 = param1.substring(2, v2);
            v6 = null;
         } else {
            v3 = PathMatchMode.EXACT;
            v4 = param1;
            v5 = null;
            if (param1.endsWith("*")) {
               LOG.debug2("Suspicious URL pattern: '{}'; see sections 12.1 and 12.2 of the Servlet specification", param1);
            }

            v6 = PathMatchInfo.createFrom(param1, null);
         }

         int v7 = 0;

         for (int v8 = 0; v8 < v2; v8++) {
            int v9 = param1.charAt(v8);
            if (v9 < 128 && v9 == '/') {
               v7++;
            }
         }

         this.pathSpec = param1;
         this.group = v3;
         this.segmentCount = v7;
         this.pathDepth = v2;
         this.prefixLength = v4 == null ? 0 : v4.length();
         this.prefix = v4;
         this.suffix = v5;
         this.matchedPath = v6;
         if (LOG.isDebugEnabled()) {
            LOG.debug(
               "Creating {}[{}] (group: {}, prefix: \"{}\", suffix: \"{}\")",
               this.getClass().getSimpleName(),
               this.pathSpec,
               this.group,
               this.prefix,
               this.suffix
            );
         }
      }
   }

    private static void validatePathSpec(String param0) {
        int v22 = 0;
        if (param0 == null) return;
        if (param0.equals("")) {
            return;
        }
        int v1 = param0.length();
        if (param0.charAt(0) == '/') {
            if (v1 == 1) {
                return;
            }
            v22 = param0.indexOf(42);
            if (v22 < 0) {
                return;
            }
        } else {
            if (!param0.startsWith("*.")) throw new IllegalArgumentException("Servlet Spec 12.2 violation: path spec must start with \"/\" or \"*.\": bad spec \"" + param0 + "\"");
            if (v22 >= 0) {
                throw new IllegalArgumentException("Servlet Spec 12.2 violation: suffix based path spec cannot have path separators: bad spec \"" + param0 + "\"");
            }
            v22 = param0.indexOf(42, 2);
            if (v22 < 1) return;
            throw new IllegalArgumentException("Servlet Spec 12.2 violation: suffix based path spec cannot have multiple glob '*': bad spec \"" + param0 + "\"");
        }
        if (v22 == v1 - 1) return;
        throw new IllegalArgumentException("Servlet Spec 12.2 violation: glob '*' can only exist at end of prefix based matches: bad spec \"" + param0 + "\"");
    }

    @Override
    public int getMatcherIndex() {
        return this.pathDepth;
    }

    @Override
    public PathMatchMode getGroup() {
        return this.group;
    }

    @Override
    public String getDeclaration() {
        return this.pathSpec;
    }

    @Override
    public String getPrefix() {
        return this.prefix;
    }

    @Override
    public String getSuffix() {
        return this.suffix;
    }

    private final boolean matchesPrefix(String param1) {
        if (this.group != PathMatchMode.PREFIX_GLOB) return false;
        if (param1.length() < this.prefixLength) return false;
        if (!param1.regionMatches(0, this.pathSpec, 0, this.prefixLength)) return false;
        if (param1.length() == this.prefixLength) return true;
        if (param1.charAt(this.prefixLength) != '/') return false;
        return true;
    }

    @Override
    public PathMatchInfo match(String param1) {
        switch (this.group.ordinal()) {
            case 2: {
                if (!this.matchesPrefix(param1)) return null;
                if (param1.length() != this.prefixLength) return PathMatchInfo.createFrom(param1.substring(0, this.prefixLength), param1.substring(this.prefixLength));
                return this.matchedPath;
            }
            case 5: {
                return PathMatchInfo.createFrom(param1, null);
            }
            case 1: {
                if (!"/".equals(param1)) return null;
                return this.matchedPath;
            }
            case 4: {
                if (!param1.regionMatches(param1.length() - this.pathDepth + 1, this.pathSpec, 1, this.pathDepth - 1)) return null;
                return PathMatchInfo.createFrom(param1, null);
            }
            default: {
                return null;
            }
            case 3:
        }
        if (!this.pathSpec.equals(param1)) return null;
        return this.matchedPath;
    }
}
