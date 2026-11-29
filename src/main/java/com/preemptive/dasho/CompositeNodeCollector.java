package com.preemptive.dasho;

import com.preemptive.dasho.DomNodeTransformer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.w3c.dom.Node;

public final class CompositeNodeCollector
implements DomNodeTransformer {
    private final ArrayList<DomNodeTransformer> collectors = new ArrayList();

    public CompositeNodeCollector(DomNodeTransformer param1) {
        this.add(param1);
    }

    public CompositeNodeCollector add(DomNodeTransformer param1) {
        this.collectors.add(param1);
        return this;
    }

    @Override
    public List<Node> filterAttributes(List<Node> param1) {
        ArrayList<Node> v2 = new ArrayList<Node>();
        Iterator<DomNodeTransformer> v3 = this.collectors.iterator();
        while (v3.hasNext()) {
            DomNodeTransformer v4 = v3.next();
            CompositeNodeCollector.mergeDistinct(v2, v4.filterAttributes(param1));
        }
        return v2;
    }

    private static void mergeDistinct(List<Node> param0, List<Node> param1) {
        for (Node v3 : param1) {
            if (param0.contains(v3)) continue;
            param0.add(v3);
        }
    }
}

