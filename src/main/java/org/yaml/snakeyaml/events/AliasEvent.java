package org.yaml.snakeyaml.events;

import com.preemptive.dasho.support.logging.ParseErrorLocation;

public final class AliasEvent
extends NodeEvent {
    public AliasEvent(String param1, ParseErrorLocation param2, ParseErrorLocation param3) {
        super(param1, param2, param3);
        if (param1 == null) {
            throw new NullPointerException("anchor is not specified for alias");
        }
    }

    @Override
    public Event.ID getId() {
        return Event.ID.Alias;
    }
}

