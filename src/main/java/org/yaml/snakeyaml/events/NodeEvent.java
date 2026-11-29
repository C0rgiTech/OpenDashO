package org.yaml.snakeyaml.events;

import com.preemptive.dasho.ParseErrorLocation;
import org.yaml.snakeyaml.events.Event;

public abstract class NodeEvent
extends Event {
    private final String anchor;

    public NodeEvent(String param1, ParseErrorLocation param2, ParseErrorLocation param3) {
        super(param2, param3);
        this.anchor = param1;
    }

    public String getAnchor() {
        return this.anchor;
    }

    @Override
    public String getArguments() {
        return "anchor=" + this.anchor;
    }
}

