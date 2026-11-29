package org.yaml.snakeyaml.events;

import com.preemptive.dasho.ParseErrorLocation;
import com.preemptive.dasho.YamlDumperOptions;
import org.yaml.snakeyaml.events.CollectionStartEvent;
import org.yaml.snakeyaml.events.Event;

public final class SequenceStartEvent
extends CollectionStartEvent {
    public SequenceStartEvent(String param1, String param2, boolean param3, ParseErrorLocation param4, ParseErrorLocation param5, YamlDumperOptions.FlowStyle param6) {
        super(param1, param2, param3, param4, param5, param6);
    }

    @Override
    public Event.ID getId() {
        return Event.ID.SequenceStart;
    }
}

