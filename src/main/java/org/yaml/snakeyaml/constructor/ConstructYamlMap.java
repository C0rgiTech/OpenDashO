package org.yaml.snakeyaml.constructor;

import com.preemptive.dasho.support.yaml.NodeValueHolder;
import java.util.Map;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.Node;

public class ConstructYamlMap implements Construct {
    private final SafeConstructor this$0;
   public ConstructYamlMap(SafeConstructor param1) {
      this.this$0 = param1;
   }

   @Override
   public Object construct(Node param1) {
      var v2 = (NodeValueHolder)param1;
      return param1.isTwoStepsResolving() ? this.this$0.createLinkedHashMap(v2.getChildren().size()) : this.this$0.constructMapping(v2);
   }

   @Override
   public void constructSecondStep(Node param1, Object param2) {
      if (param1.isTwoStepsResolving()) {
         this.this$0.fillMap((NodeValueHolder)param1, (Map<Object, Object>)param2);
      } else {
         throw new YAMLException("Unexpected recursive mapping structure. Node: " + param1);
      }
   }
}
