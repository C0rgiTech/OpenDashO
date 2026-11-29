package com.preemptive.dasho;

import com.preemptive.dasho.DomNodeTransformer;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

public final class AttributeNameFilter
implements DomNodeTransformer {
    private final String attributeNamespace;
    private final String attributeLocalName;

    public AttributeNameFilter(String param1, String param2) {
        this.attributeNamespace = param1;
        this.attributeLocalName = param2;
    }

    @Override
    public List<Node> filterAttributes(List<Node> param1) {
        ArrayList<Node> v2 = new ArrayList<Node>();
        for (Node v4 : param1) {
            this.collectAttributes(v4, v2);
        }
        return v2;
    }

    private final void collectAttributes(Node param1, List<Node> param2) {
        NamedNodeMap v3 = param1.getAttributes();
        int v4 = 0;
        while (true) {
            if (v4 < v3.getLength()) {
                Node v5 = v3.item(v4);
                if (v5.getLocalName().equals(this.attributeNamespace) && v5.getNodeValue().equals(this.attributeLocalName)) {
                    param2.add(param1);
                    return;
                }
            } else {
                return;
            }
            ++v4;
        }
    }
}

