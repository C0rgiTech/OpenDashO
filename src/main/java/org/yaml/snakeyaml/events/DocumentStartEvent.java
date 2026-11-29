package org.yaml.snakeyaml.events;

import com.preemptive.dasho.ParseErrorLocation;
import com.preemptive.dasho.YamlDumperOptions;
import java.util.Map;
import org.yaml.snakeyaml.events.Event;

public final class DocumentStartEvent
extends Event {
    private final boolean explicit;
    private final YamlDumperOptions.TagInspector version;
    private final Map<String, String> tags;

    public DocumentStartEvent(ParseErrorLocation param1, ParseErrorLocation param2, boolean param3, YamlDumperOptions.TagInspector param4, Map<String, String> param5) {
        super(param1, param2);
        this.explicit = param3;
        this.version = param4;
        this.tags = param5;
    }

    @Override
    public Event.ID getId() {
        return Event.ID.DocumentStart;
    }
}

