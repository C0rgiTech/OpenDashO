package com.preemptive.dasho;

import com.preemptive.dasho.DomNodeTransformer;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Node;

public class ElementNameFilter
implements DomNodeTransformer {
    private final String localName;

    public ElementNameFilter(String param1) {
        this.localName = param1;
    }

    @Override
    public List<Node> filterAttributes(List<Node> param1) {
        ArrayList<Node> v2 = new ArrayList<Node>();
        for (Node v4 : param1) {
            this.collectNodes(v4, v2);
        }
        return v2;
    }

    public boolean matches(Node param1) {
        return param1.getNodeType() == 1 && param1.getLocalName().equals(this.localName);
    }

    public void collectNodes(Node param1, List<Node> param2) {
        if (this.matches(param1)) {
            param2.add(param1);
        }
    }
}

