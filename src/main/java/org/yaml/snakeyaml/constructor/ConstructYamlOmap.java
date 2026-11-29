package org.yaml.snakeyaml.constructor;

import com.preemptive.dasho.support.yaml.NodeValueHolder;
import com.preemptive.dasho.support.yaml.YamlSequenceNodeView;
import java.util.LinkedHashMap;
import org.yaml.snakeyaml.nodes.Node;

public class ConstructYamlOmap extends AbstractConstruct {
    private final SafeConstructor this$0;
   public ConstructYamlOmap(SafeConstructor param1) {
      this.this$0 = param1;
   }

   @Override
   public Object construct(Node param1) {
      LinkedHashMap<Object, Object> v2 = new LinkedHashMap<Object, Object>();
      if (!(param1 instanceof YamlSequenceNodeView)) {
         throw new ConstructorException(
            "while constructing an ordered map", param1.getStartMark(), "expected a sequence, but found " + param1.getNodeKind(), param1.getStartMark()
         );
      } else {
         var v3 = (YamlSequenceNodeView)param1;

         for (Node v5 : v3.getChildren()) {
            if (!(v5 instanceof NodeValueHolder)) {
               throw new ConstructorException(
                  "while constructing an ordered map",
                  param1.getStartMark(),
                  "expected a mapping of length 1, but found " + v5.getNodeKind(),
                  v5.getStartMark()
               );
            }

            var v6 = (NodeValueHolder)v5;
            if (v6.getChildren().size() != 1) {
               throw new ConstructorException(
                  "while constructing an ordered map",
                  param1.getStartMark(),
                  "expected a single mapping item, but found " + v6.getChildren().size() + " items",
                  v6.getStartMark()
               );
            }

            var v7 = v6.getChildren().get(0).getKeyNode();
            var v8 = v6.getChildren().get(0).getValueNode();
            var v9 = this.this$0.getConstructedObject(v7);
            var v10 = this.this$0.getConstructedObject(v8);
            v2.put(v9, v10);
         }

         return v2;
      }
   }
}
