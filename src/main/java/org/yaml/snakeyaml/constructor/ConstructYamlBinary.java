package org.yaml.snakeyaml.constructor;

import com.preemptive.dasho.support.text.CharsetEncoder;
import com.preemptive.dasho.support.yaml.YamlScalarNodeView;
import org.yaml.snakeyaml.nodes.Node;

public class ConstructYamlBinary extends AbstractConstruct {
    private final SafeConstructor this$0;
   public ConstructYamlBinary(SafeConstructor param1) {
      this.this$0 = param1;
   }

   @Override
   public Object construct(Node param1) {
      var v2 = this.this$0.getScalarValue((YamlScalarNodeView)param1).toString().replaceAll("\\s", "");
      return CharsetEncoder.encode(v2.toCharArray());
   }
}
