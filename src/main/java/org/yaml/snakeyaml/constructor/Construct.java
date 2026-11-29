package org.yaml.snakeyaml.constructor;

import org.yaml.snakeyaml.nodes.Node;

public interface Construct {
    public Object construct(Node var1);

    public void constructSecondStep(Node var1, Object var2);
}

