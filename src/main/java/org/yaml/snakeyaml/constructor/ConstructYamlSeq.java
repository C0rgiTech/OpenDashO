package org.yaml.snakeyaml.constructor;

import com.preemptive.dasho.support.yaml.YamlSequenceNodeView;
import java.util.Collection;
import java.util.List;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.Node;

public class ConstructYamlSeq implements Construct {
    private final SafeConstructor this$0;
   public ConstructYamlSeq(SafeConstructor param1) {
      this.this$0 = param1;
   }

   @Override
   public Object construct(Node param1) {
      var v2 = (YamlSequenceNodeView)param1;
      return param1.isTwoStepsResolving() ? this.this$0.createList(v2) : this.this$0.constructSequence(v2);
   }

   @Override
   public void constructSecondStep(Node param1, Object param2) {
      if (param1.isTwoStepsResolving()) {
         this.this$0.fillCollection((YamlSequenceNodeView)param1, (Collection<Object>)param2);
      } else {
         throw new YAMLException("Unexpected recursive sequence structure. Node: " + param1);
      }
   }
}
