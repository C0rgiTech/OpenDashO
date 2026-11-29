package com.preemptive.dasho;

import com.preemptive.dasho.CollectionNode;
import com.preemptive.dasho.NodeTuple;
import com.preemptive.dasho.ParseErrorLocation;
import com.preemptive.dasho.YamlDumperOptions;
import com.preemptive.dasho.YamlNodeKind;
import java.util.Iterator;
import java.util.List;
import org.yaml.snakeyaml.nodes.Tags;

public class NodeValueHolder
extends CollectionNode<NodeTuple> {
    private List<NodeTuple> childNodes;
    private boolean valueRequired = false;

    public NodeValueHolder(Tags param1, boolean param2, List<NodeTuple> param3, ParseErrorLocation param4, ParseErrorLocation param5, YamlDumperOptions.FlowStyle param6) {
        super(param1, param4, param5, param6);
        if (param3 == null) {
            throw new NullPointerException("value in a Node is required.");
        }
        this.childNodes = param3;
        this.resolved = param2;
    }

    @Override
    public YamlNodeKind getNodeKind() {
        return YamlNodeKind.mapping;
    }

    @Override
    public List<NodeTuple> getChildren() {
        return this.childNodes;
    }

    public void setChildren(List<NodeTuple> param1) {
        this.childNodes = param1;
    }

    public void requireValueType(Class<? extends Object> param1) {
        Iterator<NodeTuple> v2 = this.childNodes.iterator();
        while (v2.hasNext()) {
            NodeTuple v3 = v2.next();
            v3.getKeyNode().setType(param1);
        }
        return;
    }

    public void requireChildType(Class<? extends Object> param1, Class<? extends Object> param2) {
        Iterator<NodeTuple> v3 = this.childNodes.iterator();
        while (v3.hasNext()) {
            NodeTuple v4 = v3.next();
            v4.getValueNode().setType(param2);
            v4.getKeyNode().setType(param1);
        }
        return;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        Iterator<NodeTuple> v2 = this.getChildren().iterator();
        while (true) {
            if (!v2.hasNext()) {
                String v4 = v1.toString();
                return "<" + this.getClass().getName() + " (tag=" + this.getTag() + ", values=" + v4 + ")>";
            }
            NodeTuple v3 = v2.next();
            v1.append("{ key=");
            v1.append(v3.getKeyNode());
            v1.append("; value=");
            if (v3.getValueNode() instanceof CollectionNode) {
                v1.append(System.identityHashCode(v3.getValueNode()));
            } else {
                v1.append(v3.toString());
            }
            v1.append(" }");
        }
    }

    public void setValueRequired(boolean param1) {
        this.valueRequired = param1;
    }

    public boolean isValueRequired() {
        return this.valueRequired;
    }
}

