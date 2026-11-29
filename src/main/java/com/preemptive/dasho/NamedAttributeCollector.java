package com.preemptive.dasho;

import com.preemptive.dasho.DomNodeTransformer;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Attr;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

public final class NamedAttributeCollector
implements DomNodeTransformer {
    private final String attributeName;

    public NamedAttributeCollector(String param1) {
        this.attributeName = param1;
    }

    @Override
    public List<Node> filterAttributes(List<Node> param1) {
        ArrayList<Node> v2 = new ArrayList<Node>();
        for (Node v4 : param1) {
            this.collectAttributes(v4, v2);
        }
        return v2;
    }

    public boolean matchesAttribute(Attr param1) {
        return param1.getLocalName().equals(this.attributeName);
    }

    private final void collectAttributes(Node param1, List<Node> param2) {
        NamedNodeMap v3 = param1.getAttributes();
        int v4 = 0;
        while (v4 < v3.getLength()) {
            Attr v5 = (Attr)v3.item(v4);
            if (this.matchesAttribute(v5)) {
                param2.add(v5);
                return;
            }
            ++v4;
        }
        return;
    }
}

