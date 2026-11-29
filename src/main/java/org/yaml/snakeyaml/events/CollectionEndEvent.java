package org.yaml.snakeyaml.events;

import com.preemptive.dasho.support.logging.ParseErrorLocation;

public abstract class CollectionEndEvent
extends Event {
    public CollectionEndEvent(ParseErrorLocation param1, ParseErrorLocation param2) {
        super(param1, param2);
    }
}

