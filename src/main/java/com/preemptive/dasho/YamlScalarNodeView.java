package com.preemptive.dasho;

import com.preemptive.dasho.ParseErrorLocation;
import com.preemptive.dasho.YamlDumperOptions;
import com.preemptive.dasho.YamlNodeKind;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.Tags;

public class YamlScalarNodeView
extends Node {
    private YamlDumperOptions.ScalarStyle scalarStyle;
    private String scalarValue;

    public YamlScalarNodeView(Tags param1, boolean param2, String param3, ParseErrorLocation param4, ParseErrorLocation param5, YamlDumperOptions.ScalarStyle param6) {
        super(param1, param4, param5);
        if (param3 == null) {
            throw new NullPointerException("value in a Node is required.");
        }
        this.scalarValue = param3;
        if (param6 != null) {
            this.scalarStyle = param6;
            this.resolved = param2;
            return;
        }
        throw new NullPointerException("Scalar style must be provided.");
    }

    @Override
    public YamlNodeKind getNodeKind() {
        return YamlNodeKind.scalar;
    }

    public String getValue() {
        return this.scalarValue;
    }

    public String toString() {
        return "<" + this.getClass().getName() + " (tag=" + this.getTag() + ", value=" + this.getValue() + ")>";
    }
}

