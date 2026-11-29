package org.yaml.snakeyaml.events;

import com.preemptive.dasho.ParseErrorLocation;
import com.preemptive.dasho.YamlDumperOptions;
import org.yaml.snakeyaml.events.NodeEvent;

public abstract class CollectionStartEvent
extends NodeEvent {
    private final String tag;
    private final boolean implicit;
    private final YamlDumperOptions.FlowStyle flowStyle;

    public CollectionStartEvent(String param1, String param2, boolean param3, ParseErrorLocation param4, ParseErrorLocation param5, YamlDumperOptions.FlowStyle param6) {
        super(param1, param4, param5);
        this.tag = param2;
        this.implicit = param3;
        if (param6 == null) {
            throw new NullPointerException("Flow style must be provided.");
        }
        this.flowStyle = param6;
    }

    public String getTag() {
        return this.tag;
    }

    public boolean isImplicit() {
        return this.implicit;
    }

    public YamlDumperOptions.FlowStyle getFlowStyle() {
        return this.flowStyle;
    }

    @Override
    public String getArguments() {
        return super.getArguments() + ", tag=" + this.tag + ", implicit=" + this.implicit;
    }
}

