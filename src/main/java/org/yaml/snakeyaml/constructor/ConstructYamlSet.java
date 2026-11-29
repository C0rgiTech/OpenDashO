package org.yaml.snakeyaml.constructor;

import com.preemptive.dasho.support.yaml.NodeValueHolder;
import java.util.Set;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.Node;

public class ConstructYamlSet implements Construct {
    private final SafeConstructor this$0;
   public ConstructYamlSet(SafeConstructor param1) {
      this.this$0 = param1;
   }

   @Override
   public Object construct(Node param1) {
      if (param1.isTwoStepsResolving()) {
         return this.this$0.constructedObjects.containsKey(param1) ? this.this$0.constructedObjects.get(param1) : this.this$0.createLinkedHashSet(((NodeValueHolder)param1).getChildren().size());
      } else {
         return this.this$0.constructSetFromMap((NodeValueHolder)param1);
      }
   }

   @Override
   public void constructSecondStep(Node param1, Object param2) {
      if (param1.isTwoStepsResolving()) {
         this.this$0.fillSet((NodeValueHolder)param1, (Set<Object>)param2);
      } else {
         throw new YAMLException("Unexpected recursive set structure. Node: " + param1);
      }
   }
}
