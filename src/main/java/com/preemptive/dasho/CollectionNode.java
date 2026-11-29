package com.preemptive.dasho;

import com.preemptive.dasho.ParseErrorLocation;
import com.preemptive.dasho.YamlDumperOptions;
import java.util.List;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.Tags;

public abstract class CollectionNode<T>
extends Node {
    private YamlDumperOptions.FlowStyle flowStyle;

    public CollectionNode(Tags param1, ParseErrorLocation param2, ParseErrorLocation param3, YamlDumperOptions.FlowStyle param4) {
        super(param1, param2, param3);
        this.setFlowStyle(param4);
    }

    public abstract List<T> getChildren();

    public void setFlowStyle(YamlDumperOptions.FlowStyle param1) {
        if (param1 == null) {
            throw new NullPointerException("Flow style must be provided.");
        }
        this.flowStyle = param1;
    }

    public void setTag(ParseErrorLocation param1) {
        this.endMark = param1;
    }
}

