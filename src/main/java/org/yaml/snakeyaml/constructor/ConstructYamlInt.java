package org.yaml.snakeyaml.constructor;

import com.preemptive.dasho.support.yaml.YamlScalarNodeView;
import org.yaml.snakeyaml.nodes.Node;

public class ConstructYamlInt extends AbstractConstruct {
    private final SafeConstructor this$0;
   public ConstructYamlInt(SafeConstructor param1) {
      this.this$0 = param1;
   }

   @Override
   public Object construct(Node param1) {
      var v2 = ((YamlScalarNodeView)param1).getValue().replaceAll("_", "");
      int v3 = 1;
      int v4 = v2.charAt(0);
      if (v4 == '-') {
         v3 = -1;
         v2 = v2.substring(1);
      } else if (v4 == '+') {
         v2 = v2.substring(1);
      }

      if ("0".equals(v2)) {
         return 0;
      } else {
         byte v5;
         if (v2.startsWith("0b")) {
            v2 = v2.substring(2);
            v5 = 2;
         } else if (v2.startsWith("0x")) {
            v2 = v2.substring(2);
            v5 = 16;
         } else {
            if (!v2.startsWith("0")) {
               if (v2.indexOf(58) == -1) {
                  return SafeConstructor.accessConstructInteger(this.this$0, v3, v2, 10);
               }

               var v6 = v2.split(":");
               int v7 = 1;
               int v8 = 0;
               int v9 = 0;

               for (int v10 = v6.length; v9 < v10; v9++) {
                  v8 = (int)(v8 + Long.parseLong(v6[v10 - v9 - 1]) * v7);
                  v7 *= 60;
               }

               return SafeConstructor.accessConstructInteger(this.this$0, v3, String.valueOf(v8), 10);
            }

            v2 = v2.substring(1);
            v5 = 8;
         }

         return SafeConstructor.accessConstructInteger(this.this$0, v3, v2, v5);
      }
   }
}
