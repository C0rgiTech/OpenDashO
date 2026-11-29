package org.yaml.snakeyaml.constructor;

import com.preemptive.dasho.support.yaml.YamlScalarNodeView;
import org.yaml.snakeyaml.nodes.Node;

public class ConstructYamlNull extends AbstractConstruct {
    private final SafeConstructor this$0;
   public ConstructYamlNull(SafeConstructor param1) {
      this.this$0 = param1;
   }

   @Override
   public Object construct(Node param1) {
      if (param1 != null) {
         this.this$0.getScalarValue((YamlScalarNodeView)param1);
      }

      return null;
   }
}
