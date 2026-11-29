package org.yaml.snakeyaml.constructor;

import org.yaml.snakeyaml.nodes.Node;

public final class ConstructUndefined extends AbstractConstruct {
   @Override
   public Object construct(Node param1) {
      throw new ConstructorException(null, null, "could not determine a constructor for the tag " + param1.getTag(), param1.getStartMark());
   }
}
