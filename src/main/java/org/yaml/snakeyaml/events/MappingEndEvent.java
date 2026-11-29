package org.yaml.snakeyaml.events;

import com.preemptive.dasho.support.logging.ParseErrorLocation;

public final class MappingEndEvent
extends CollectionEndEvent {
    public MappingEndEvent(ParseErrorLocation param1, ParseErrorLocation param2) {
        super(param1, param2);
    }

    @Override
    public Event.ID getId() {
        return Event.ID.MappingEnd;
    }
}

