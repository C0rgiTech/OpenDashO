package com.preemptive.dasho;

import com.preemptive.dasho.DomNodeTransformer;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class DomTreeHelper {
    public static List<Node> findMatchingElements(Document param0, DomNodeTransformer param1) {
        return DomTreeHelper.collectMatchingNodes(param0.getDocumentElement(), param1);
    }

    public static List<Node> collectMatchingNodes(Node param0, DomNodeTransformer param1) {
        ArrayList<Node> v2 = new ArrayList<Node>(1);
        v2.add(param0);
        return param1.filterAttributes(v2);
    }

    public static <T extends Node> T replaceNode(Node param0, DomNodeTransformer param1) {
        ArrayList<Node> v2 = new ArrayList<Node>(1);
        v2.add(param0);
        List<Node> v3 = param1.filterAttributes(v2);
        try {
            return (T)(!v3.isEmpty() ? v3.get(0) : null);
        }
        catch (ClassCastException classCastException) {
            return null;
        }
    }

    public static Node normalizeElement(Element param0) {
        if (param0 != null) {
            param0.normalize();
            NodeList v1 = param0.getChildNodes();
            for (int v2 = 0; v2 < v1.getLength(); ++v2) {
                Node v3 = v1.item(v2);
                if (v3.getNodeType() != 3) continue;
                return v3;
            }
        }
        return null;
    }
}

