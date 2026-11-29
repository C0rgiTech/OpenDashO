package org.yaml.snakeyaml.constructor;

import com.preemptive.dasho.DuplicateKeyException;
import com.preemptive.dasho.NodeTuple;
import com.preemptive.dasho.NodeValueHolder;
import com.preemptive.dasho.YamlConstructorOptions;
import com.preemptive.dasho.YamlNodeKind;
import com.preemptive.dasho.YamlSequenceNodeView;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import org.yaml.snakeyaml.constructor.BaseConstructor;
import org.yaml.snakeyaml.constructor.ConstructUndefined;
import org.yaml.snakeyaml.constructor.ConstructYamlBinary;
import org.yaml.snakeyaml.constructor.ConstructYamlBool;
import org.yaml.snakeyaml.constructor.ConstructYamlFloat;
import org.yaml.snakeyaml.constructor.ConstructYamlInt;
import org.yaml.snakeyaml.constructor.ConstructYamlMap;
import org.yaml.snakeyaml.constructor.ConstructYamlNull;
import org.yaml.snakeyaml.constructor.ConstructYamlOmap;
import org.yaml.snakeyaml.constructor.ConstructYamlPairs;
import org.yaml.snakeyaml.constructor.ConstructYamlSeq;
import org.yaml.snakeyaml.constructor.ConstructYamlSet;
import org.yaml.snakeyaml.constructor.ConstructYamlStr;
import org.yaml.snakeyaml.constructor.ConstructYamlTimestamp;
import org.yaml.snakeyaml.constructor.ConstructorException;
import org.yaml.snakeyaml.nodes.Tags;

public class SafeConstructor
extends BaseConstructor {
    public static final ConstructUndefined UNDEFINED = new ConstructUndefined();
    private static final Map<String, Boolean> BOOL_VALUES = new HashMap<String, Boolean>();
    private static final int[][] MAX_DIGIT_COUNTS;
    private static final Pattern TIMESTAMP_PATTERN;
    private static final Pattern DATE_PATTERN;

    public SafeConstructor() {
        this(new YamlConstructorOptions());
    }

    public SafeConstructor(YamlConstructorOptions param1) {
        super(param1);
        this.constructorsByTag.put(Tags.NULL, new ConstructYamlNull(this));
        this.constructorsByTag.put(Tags.BOOL, new ConstructYamlBool(this));
        this.constructorsByTag.put(Tags.INT, new ConstructYamlInt(this));
        this.constructorsByTag.put(Tags.FLOAT, new ConstructYamlFloat(this));
        this.constructorsByTag.put(Tags.BINARY, new ConstructYamlBinary(this));
        this.constructorsByTag.put(Tags.TIMESTAMP, new ConstructYamlTimestamp());
        this.constructorsByTag.put(Tags.OMAP, new ConstructYamlOmap(this));
        this.constructorsByTag.put(Tags.PAIRS, new ConstructYamlPairs(this));
        this.constructorsByTag.put(Tags.SET, new ConstructYamlSet(this));
        this.constructorsByTag.put(Tags.STR, new ConstructYamlStr(this));
        this.constructorsByTag.put(Tags.SEQ, new ConstructYamlSeq(this));
        this.constructorsByTag.put(Tags.MAP, new ConstructYamlMap(this));
        this.constructorsByTag.put(null, UNDEFINED);
        this.constructorsByNodeId.put(YamlNodeKind.scalar, UNDEFINED);
        this.constructorsByNodeId.put(YamlNodeKind.sequence, UNDEFINED);
        this.constructorsByNodeId.put(YamlNodeKind.mapping, UNDEFINED);
    }

    public void construct(NodeValueHolder param1) {
        this.flattenMapping(param1);
        if (param1.isValueRequired()) {
            param1.setChildren(this.flattenMappingEntries(param1, true, new HashMap<Object, Integer>(), new ArrayList<NodeTuple>()));
        }
    }

   public void flattenMapping(NodeValueHolder param1) {
      var v2 = param1.getChildren();
      var v3 = new HashMap(v2.size());
      var v4 = new TreeSet();
      int v5 = 0;

      for (NodeTuple v7 : v2) {
         var v8 = v7.getKeyNode();
         if (!v8.getTag().equals(Tags.MERGE)) {
            var v9 = this.getConstructedObject(v8);
            if (v9 != null) {
               try {
                  v9.hashCode();
               } catch (Exception var11) {
                  throw new ConstructorException(
                     "while constructing a mapping", param1.getStartMark(), "found unacceptable key " + v9, v7.getKeyNode().getStartMark(), var11
                  );
               }
            }

            var v10 = v3.put(v9, v5);
            if (v10 != null) {
               if (!this.isAllowDuplicateKeys()) {
                  throw new DuplicateKeyException(param1.getStartMark(), v9, v7.getKeyNode().getStartMark());
               }

               v4.add(v10);
            }
         }

         v5++;
      }

      var var12 = v4.descendingIterator();

      while (var12.hasNext()) {
         v2.remove(((Integer)var12.next()).intValue());
      }
   }

   private final List<NodeTuple> flattenMappingEntries(NodeValueHolder param1, boolean param2, Map<Object, Integer> param3, List<NodeTuple> param4) {
      var v5 = param1.getChildren().iterator();

      while (v5.hasNext()) {
         var v6 = (NodeTuple)v5.next();
         var v7 = v6.getKeyNode();
         var v8 = v6.getValueNode();
         if (v7.getTag().equals(Tags.MERGE)) {
            v5.remove();
            switch (v8.getNodeKind()) {
               case mapping:
                  var var15 = (NodeValueHolder)v8;
                  this.flattenMappingEntries(var15, false, param3, param4);
                  break;
               case sequence:
                  var v10 = (YamlSequenceNodeView)v8;

                  for (org.yaml.snakeyaml.nodes.Node v13 : v10.getChildren()) {
                     if (!(v13 instanceof NodeValueHolder)) {
                        throw new ConstructorException(
                           "while constructing a mapping", param1.getStartMark(), "expected a mapping for merging, but found " + v13.getNodeKind(), v13.getStartMark()
                        );
                     }

                     var v14 = (NodeValueHolder)v13;
                     this.flattenMappingEntries(v14, false, param3, param4);
                  }
                  break;
               default:
                  throw new ConstructorException(
                     "while constructing a mapping",
                     param1.getStartMark(),
                     "expected a mapping or list of mappings for merging, but found " + v8.getNodeKind(),
                     v8.getStartMark()
                  );
            }
         } else {
            var v9 = this.getConstructedObject(v7);
            if (!param3.containsKey(v9)) {
               param4.add(v6);
               param3.put(v9, param4.size() - 1);
            } else if (param2) {
               param4.set((Integer)param3.get(v9), v6);
            }
         }
      }

      return param4;
   }

    @Override
    public void fillMap(NodeValueHolder param1, Map<Object, Object> param2) {
        this.construct(param1);
        super.fillMap(param1, param2);
    }

    @Override
    public void fillSet(NodeValueHolder param1, Set<Object> param2) {
        this.construct(param1);
        super.fillSet(param1, param2);
    }

    private static int intDigits(int param0, int param1) {
        return Integer.toString(param0, param1).length();
    }

    private static int longDigits(long param0, int param2) {
        return Long.toString(param0, param2).length();
    }

    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   private final Number constructInteger(int param1, String param2, int param3) {
      int v4 = param2 != null ? param2.length() : 0;
      if (param1 < 0) {
         param2 = "-" + param2;
      }

      var v5 = param3 < MAX_DIGIT_COUNTS.length ? MAX_DIGIT_COUNTS[param3] : null;
      if (v5 != null) {
         var v6 = v4 > v5[0];
         if (v6) {
            if (v4 > v5[1]) {
               return new BigInteger(param2, param3);
            }

            return parseLongOrBigInteger(param2, param3);
         }
      }

      Object var8;
      try {
         var8 = Integer.valueOf(param2, param3);
      } catch (NumberFormatException var7) {
         var8 = parseLongOrBigInteger(param2, param3);
      }

      return (Number)var8;
   }

    public static Number parseLongOrBigInteger(String param0, int param1) {
        Long l;
        try {
            l = Long.valueOf(param0, param1);
        }
        catch (NumberFormatException numberFormatException) {
            return new BigInteger(param0, param1);
        }
        return l;
    }

    public static /* synthetic */ Map accessBoolValues() {
        return BOOL_VALUES;
    }

    public static /* synthetic */ Number accessConstructInteger(SafeConstructor param0, int param1, String param2, int param3) {
        return param0.constructInteger(param1, param2, param3);
    }

    public static /* synthetic */ Pattern accessTimestampPattern() {
        return DATE_PATTERN;
    }

    public static /* synthetic */ Pattern accessDatePattern() {
        return TIMESTAMP_PATTERN;
    }

    static {
        BOOL_VALUES.put("yes", Boolean.TRUE);
        BOOL_VALUES.put("no", Boolean.FALSE);
        BOOL_VALUES.put("true", Boolean.TRUE);
        BOOL_VALUES.put("false", Boolean.FALSE);
        BOOL_VALUES.put("on", Boolean.TRUE);
        BOOL_VALUES.put("off", Boolean.FALSE);
        MAX_DIGIT_COUNTS = new int[17][2];
        int[] v0 = new int[]{2, 8, 10, 16};
        for (int v1 = 0; v1 < 4; ++v1) {
            int v2 = v0[v1];
            SafeConstructor.MAX_DIGIT_COUNTS[v2] = new int[]{SafeConstructor.intDigits(Integer.MAX_VALUE, v2), SafeConstructor.longDigits(Long.MAX_VALUE, v2)};
        }
        TIMESTAMP_PATTERN = Pattern.compile("^([0-9][0-9][0-9][0-9])-([0-9][0-9]?)-([0-9][0-9]?)(?:(?:[Tt]|[ \t]+)([0-9][0-9]?):([0-9][0-9]):([0-9][0-9])(?:\\.([0-9]*))?(?:[ \t]*(?:Z|([-+][0-9][0-9]?)(?::([0-9][0-9])?)?))?)?$");
        DATE_PATTERN = Pattern.compile("^([0-9][0-9][0-9][0-9])-([0-9][0-9]?)-([0-9][0-9]?)$");
    }
}

