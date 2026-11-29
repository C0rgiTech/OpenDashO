package org.yaml.snakeyaml.resolver;

import com.preemptive.dasho.support.yaml.ResolverTuple;
import com.preemptive.dasho.support.yaml.YamlNodeKind;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.yaml.snakeyaml.nodes.Tags;

public class Resolver {
    public static final Pattern BOOL_PATTERN = Pattern.compile("^(?:yes|Yes|YES|no|No|NO|true|True|TRUE|false|False|FALSE|on|On|ON|off|Off|OFF)$");
    public static final Pattern FLOAT_PATTERN = Pattern.compile("^([-+]?(\\.[0-9]+|[0-9_]+(\\.[0-9_]*)?)([eE][-+]?[0-9]+)?|[-+]?[0-9][0-9_]*(?::[0-5]?[0-9])+\\.[0-9_]*|[-+]?\\.(?:inf|Inf|INF)|\\.(?:nan|NaN|NAN))$");
    public static final Pattern INT_PATTERN = Pattern.compile("^(?:[-+]?0b[0-1_]+|[-+]?0[0-7_]+|[-+]?(?:0|[1-9][0-9_]*)|[-+]?0x[0-9a-fA-F_]+|[-+]?[1-9][0-9_]*(?::[0-5]?[0-9])+)$");
    public static final Pattern MERGE_PATTERN = Pattern.compile("^(?:<<)$");
    public static final Pattern NULL_PATTERN = Pattern.compile("^(?:~|null|Null|NULL| )$");
    public static final Pattern EMPTY_PATTERN = Pattern.compile("^$");
    public static final Pattern TIMESTAMP_PATTERN = Pattern.compile("^(?:[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]|[0-9][0-9][0-9][0-9]-[0-9][0-9]?-[0-9][0-9]?(?:[Tt]|[ \t]+)[0-9][0-9]?:[0-9][0-9]:[0-9][0-9](?:\\.[0-9]*)?(?:[ \t]*(?:Z|[-+][0-9][0-9]?(?::[0-9][0-9])?))?)$");
    public static final Pattern VALUE_PATTERN = Pattern.compile("^(?:=)$");
    public static final Pattern TAG_MARKER_PATTERN = Pattern.compile("^(?:!|&|\\*)$");
    public Map<Character, List<ResolverTuple>> resolvers = new HashMap<Character, List<ResolverTuple>>();

    public void addImplicitResolvers() {
        this.addImplicitResolver(Tags.BOOL, BOOL_PATTERN, "yYnNtTfFoO");
        this.addImplicitResolver(Tags.INT, INT_PATTERN, "-+0123456789");
        this.addImplicitResolver(Tags.FLOAT, FLOAT_PATTERN, "-+0123456789.");
        this.addImplicitResolver(Tags.MERGE, MERGE_PATTERN, "<");
        this.addImplicitResolver(Tags.NULL, NULL_PATTERN, "~nN\u0000");
        this.addImplicitResolver(Tags.NULL, EMPTY_PATTERN, null);
        this.addImplicitResolver(Tags.TIMESTAMP, TIMESTAMP_PATTERN, "0123456789");
        this.addImplicitResolver(Tags.YAML, TAG_MARKER_PATTERN, "!&*");
    }

    public Resolver() {
        this.addImplicitResolvers();
    }

    public void addImplicitResolver(Tags param1, Pattern param2, String param3) {
        if (param3 == null) {
            List<ResolverTuple> v4 = this.resolvers.get(null);
            if (v4 == null) {
                v4 = new ArrayList<ResolverTuple>();
                this.resolvers.put(null, v4);
            }
            v4.add(new ResolverTuple(param1, param2));
            return;
        }
        char[] v4 = param3.toCharArray();
        int v5 = 0;
        int v6 = v4.length;
        while (v5 < v6) {
            List<ResolverTuple> v8;
            Character v7 = Character.valueOf(v4[v5]);
            if (v7.charValue() == '\u0000') {
                v7 = null;
            }
            if ((v8 = this.resolvers.get(v7)) == null) {
                v8 = new ArrayList<ResolverTuple>();
                this.resolvers.put(v7, v8);
            }
            v8.add(new ResolverTuple(param1, param2));
            ++v5;
        }
    }

   public Tags resolve(YamlNodeKind param1, String param2, boolean param3) {
      if (param1 == YamlNodeKind.scalar && param3) {
         List<ResolverTuple> v4;
         if (param2.length() == 0) {
            v4 = this.resolvers.get('\u0000');
         } else {
            v4 = this.resolvers.get(param2.charAt(0));
         }

         if (v4 != null) {
            for (ResolverTuple v6 : v4) {
               var v7 = v6.getTags();
               var v8 = v6.getPattern();
               if (v8.matcher(param2).matches()) {
                  return v7;
               }
            }
         }

         if (this.resolvers.containsKey(null)) {
            for (ResolverTuple var10 : this.resolvers.get(null)) {
               var var11 = var10.getTags();
               var var12 = var10.getPattern();
               if (var12.matcher(param2).matches()) {
                  return var11;
               }
            }
         }
      }

      switch (param1) {
         case scalar:
            return Tags.STR;
         case sequence:
            return Tags.SEQ;
         default:
            return Tags.MAP;
      }
   }
}

