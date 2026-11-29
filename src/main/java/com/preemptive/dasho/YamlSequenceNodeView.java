package com.preemptive.dasho;

import com.preemptive.dasho.CollectionNode;
import com.preemptive.dasho.ParseErrorLocation;
import com.preemptive.dasho.YamlDumperOptions;
import com.preemptive.dasho.YamlNodeKind;
import java.util.Iterator;
import java.util.List;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.Tags;

public class YamlSequenceNodeView
extends CollectionNode<Node> {
    private final List<Node> items;

    public YamlSequenceNodeView(Tags param1, boolean param2, List<Node> param3, ParseErrorLocation param4, ParseErrorLocation param5, YamlDumperOptions.FlowStyle param6) {
        super(param1, param4, param5, param6);
        if (param3 == null) {
            throw new NullPointerException("value in a Node is required.");
        }
        this.items = param3;
        this.resolved = param2;
    }

    @Override
    public YamlNodeKind getNodeKind() {
        return YamlNodeKind.sequence;
    }

    @Override
    public List<Node> getChildren() {
        return this.items;
    }

    public void verifyItemClass(Class<? extends Object> param1) {
        Iterator<Node> v2 = this.items.iterator();
        while (v2.hasNext()) {
            Node v3 = v2.next();
            v3.setType(param1);
        }
        return;
    }

    public String toString() {
        return "<" + this.getClass().getName() + " (tag=" + this.getTag() + ", value=" + this.getChildren() + ")>";
    }
}

