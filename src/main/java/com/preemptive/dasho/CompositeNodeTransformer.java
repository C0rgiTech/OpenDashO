package com.preemptive.dasho;

import com.preemptive.dasho.DomNodeTransformer;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Node;

public final class CompositeNodeTransformer
implements DomNodeTransformer {
    private final ArrayList<DomNodeTransformer> delegates = new ArrayList();

    public CompositeNodeTransformer(DomNodeTransformer param1) {
        this.add(param1);
    }

    public CompositeNodeTransformer add(DomNodeTransformer param1) {
        this.delegates.add(param1);
        return this;
    }

    @Override
    public List<Node> filterAttributes(List<Node> param1) {
        List<Node> v2 = param1;
        for (DomNodeTransformer v4 : this.delegates) {
            v2 = v4.filterAttributes(v2);
        }
        return v2;
    }
}

