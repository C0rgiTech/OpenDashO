package com.preemptive.dasho.project.xml;

import java.util.List;
import org.w3c.dom.Node;

public interface DomNodeTransformer {
    public List<Node> filterAttributes(List<Node> var1);
}
