package com.preemptive.dasho.support.http.server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.eclipse.jetty.util.component.Dumpable;

public class PathMatcher
implements Dumpable {
    public final String pattern;
    public final PatternList excludes = new PatternList("Enabled");
    public final PatternList includes = new PatternList("Disabled");

    public PathMatcher(String param1, String[] param2, String[] param3, String[] param4, String[] param5) {
        this.pattern = param1;
        List<String> v6 = Arrays.asList(param3);
        List v7 = Arrays.stream(param4).map(param0 -> Pattern.compile(param0)).collect(Collectors.toList());
        List v8 = Arrays.stream(param5).map(param0 -> Pattern.compile(param0)).collect(Collectors.toList());
        Arrays.stream(param2).sorted(Comparator.naturalOrder()).forEach(arg_0 -> this.setPatterns(v7, v8, v6, arg_0));
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        Dumpable.dump(param1, param2, this, this.excludes, this.includes);
    }

   public String toString() {
      return String.format("%s Selections", this.pattern);
   }

    private final /* synthetic */ void setPatterns(List param1, List param2, List param3, String param4) {
        boolean v5 = true;
        StringBuilder v6 = new StringBuilder();
        v6.append(param4);
        for (Object v7 : param1) {
            Pattern v8 = (Pattern)v7;
            if (!v8.matcher(param4).matches()) continue;
            if (v5) {
                v6.append(" -");
                v5 = false;
            } else {
                v6.append(",");
            }
            v6.append(" ConfigExcluded:'").append(v8.pattern()).append('\'');
        }
        boolean v9 = false;
        if (!param2.isEmpty()) {
            for (Object v10 : param2) {
                Pattern v11 = (Pattern)v10;
                if (!v11.matcher(param4).matches()) continue;
                v9 = true;
                break;
            }
            if (!v9) {
                if (v5) {
                    v6.append(" -");
                    v5 = false;
                } else {
                    v6.append(",");
                }
                v6.append(" ConfigIncluded:NotSelected");
            }
        }
        if (!v9 && !param3.contains(param4)) {
            if (v5) {
                v6.append(" -");
                v5 = false;
            }
            v6.append(" JVM:disabled");
        }
        if (v5) {
            this.excludes.add(v6.toString());
        } else {
            this.includes.add(v6.toString());
        }
    }

    public static class PatternList
    extends ArrayList<String>
    implements Dumpable {
        private final String label;

        public PatternList(String param1) {
            this.label = param1;
        }

        @Override
        public void dump(Appendable param1, String param2) throws IOException {
            Object[] v3 = this.toArray();
            Dumpable.dump(param1, param2, this.label + " size=" + v3.length, v3);
        }
    }
}
