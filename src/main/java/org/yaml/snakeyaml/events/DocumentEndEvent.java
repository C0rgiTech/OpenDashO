package org.yaml.snakeyaml.events;

import com.preemptive.dasho.ParseErrorLocation;
import org.yaml.snakeyaml.events.Event;

public final class DocumentEndEvent
extends Event {
    private final boolean explicit;

    public DocumentEndEvent(ParseErrorLocation param1, ParseErrorLocation param2, boolean param3) {
        super(param1, param2);
        this.explicit = param3;
    }

    @Override
    public Event.ID getId() {
        return Event.ID.DocumentEnd;
    }
}

