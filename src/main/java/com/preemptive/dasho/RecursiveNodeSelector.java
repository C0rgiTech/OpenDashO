package com.preemptive.dasho;

import com.preemptive.dasho.ElementNameFilter;
import java.util.List;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public final class RecursiveNodeSelector
extends ElementNameFilter {
    public RecursiveNodeSelector(String param1) {
        super(param1);
    }

    @Override
    public void collectNodes(Node param1, List<Node> param2) {
        super.collectNodes(param1, param2);
        NodeList v3 = param1.getChildNodes();
        for (int v4 = 0; v4 < v3.getLength(); ++v4) {
            this.collectNodes(v3.item(v4), param2);
        }
    }
}

