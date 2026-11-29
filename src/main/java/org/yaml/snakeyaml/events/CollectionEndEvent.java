package org.yaml.snakeyaml.events;

import com.preemptive.dasho.ParseErrorLocation;
import org.yaml.snakeyaml.events.Event;

public abstract class CollectionEndEvent
extends Event {
    public CollectionEndEvent(ParseErrorLocation param1, ParseErrorLocation param2) {
        super(param1, param2);
    }
}

