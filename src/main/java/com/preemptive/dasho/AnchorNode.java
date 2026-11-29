package com.preemptive.dasho;

import com.preemptive.dasho.YamlNodeKind;
import org.yaml.snakeyaml.nodes.Node;

public class AnchorNode
extends Node {
    private Node realNode;

    public AnchorNode(Node param1) {
        super(param1.getTag(), param1.getStartMark(), param1.getEndMark());
        this.realNode = param1;
    }

    @Override
    public YamlNodeKind getNodeKind() {
        return YamlNodeKind.anchor;
    }
}

