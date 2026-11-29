package org.yaml.snakeyaml.events;

import com.preemptive.dasho.support.logging.ParseErrorLocation;

public final class SequenceEndEvent
extends CollectionEndEvent {
    public SequenceEndEvent(ParseErrorLocation param1, ParseErrorLocation param2) {
        super(param1, param2);
    }

    @Override
    public Event.ID getId() {
        return Event.ID.SequenceEnd;
    }
}

