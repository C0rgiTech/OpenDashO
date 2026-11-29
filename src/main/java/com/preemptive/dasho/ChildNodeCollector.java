package com.preemptive.dasho;

import com.preemptive.dasho.ElementNameFilter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public final class ChildNodeCollector
extends ElementNameFilter {
    public ChildNodeCollector(String param1) {
        super(param1);
    }

    @Override
    public List<Node> filterAttributes(List<Node> param1) {
        ArrayList<Node> v2 = new ArrayList<Node>();
        Iterator<Node> v3 = param1.iterator();
        while (v3.hasNext()) {
            Node v4 = v3.next();
            NodeList v5 = v4.getChildNodes();
            for (int v6 = 0; v6 < v5.getLength(); ++v6) {
                this.collectNodes(v5.item(v6), v2);
            }
        }
        return v2;
    }
}

