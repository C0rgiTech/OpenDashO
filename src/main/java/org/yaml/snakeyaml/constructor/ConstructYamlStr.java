package org.yaml.snakeyaml.constructor;

import com.preemptive.dasho.support.yaml.YamlScalarNodeView;
import org.yaml.snakeyaml.nodes.Node;

public class ConstructYamlStr extends AbstractConstruct {
    private final SafeConstructor this$0;
   public ConstructYamlStr(SafeConstructor param1) {
      this.this$0 = param1;
   }

   @Override
   public Object construct(Node param1) {
      return ((YamlScalarNodeView)param1).getValue();
   }
}
