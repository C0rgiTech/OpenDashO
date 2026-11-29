package com.preemptive.dasho.support.yaml;

import org.yaml.snakeyaml.nodes.Node;

public final class NodeTuple {
    private Node keyNode;
    private Node valueNode;

    public NodeTuple(Node param1, Node param2) {
        if (param1 == null || param2 == null) {
            throw new NullPointerException("Nodes must be provided.");
        }
        this.keyNode = param1;
        this.valueNode = param2;
    }

    public Node getKeyNode() {
        return this.keyNode;
    }

    public Node getValueNode() {
        return this.valueNode;
    }

    public String toString() {
        return "<NodeTuple keyNode=" + this.keyNode.toString() + "; valueNode=" + this.valueNode.toString() + ">";
    }
}
