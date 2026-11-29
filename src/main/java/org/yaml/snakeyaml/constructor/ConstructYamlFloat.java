package org.yaml.snakeyaml.constructor;

import com.preemptive.dasho.support.yaml.YamlScalarNodeView;
import org.yaml.snakeyaml.nodes.Node;

public class ConstructYamlFloat extends AbstractConstruct {
    private final SafeConstructor this$0;
   public ConstructYamlFloat(SafeConstructor param1) {
      this.this$0 = param1;
   }

   @Override
   public Object construct(Node param1) {
      var v2 = this.this$0.getScalarValue((YamlScalarNodeView)param1).toString().replaceAll("_", "");
      int v3 = 1;
      int v4 = v2.charAt(0);
      if (v4 == '-') {
         v3 = -1;
         v2 = v2.substring(1);
      } else if (v4 == '+') {
         v2 = v2.substring(1);
      }

      var v5 = v2.toLowerCase();
      if (".inf".equals(v5)) {
         return v3 == -1 ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
      } else if (".nan".equals(v5)) {
         return Double.NaN;
      } else if (v2.indexOf(58) == -1) {
         var var12 = Double.valueOf(v2);
         return var12 * v3;
      } else {
         var v6 = v2.split(":");
         int v7 = 1;
         double v8 = 0.0;
         int v10 = 0;

         for (int v11 = v6.length; v10 < v11; v10++) {
            v8 += Double.parseDouble(v6[v11 - v10 - 1]) * v7;
            v7 *= 60;
         }

         return v3 * v8;
      }
   }
}
