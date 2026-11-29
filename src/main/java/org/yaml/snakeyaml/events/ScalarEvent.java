package org.yaml.snakeyaml.events;

import com.preemptive.dasho.ImplicitFlags;
import com.preemptive.dasho.ParseErrorLocation;
import com.preemptive.dasho.YamlDumperOptions;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.NodeEvent;

public final class ScalarEvent
extends NodeEvent {
    private final String tag;
    private final YamlDumperOptions.ScalarStyle style;
    private final String value;
    private final ImplicitFlags implicit;

    public ScalarEvent(String param1, String param2, ImplicitFlags param3, String param4, ParseErrorLocation param5, ParseErrorLocation param6, YamlDumperOptions.ScalarStyle param7) {
        super(param1, param5, param6);
        this.tag = param2;
        this.implicit = param3;
        if (param4 == null) {
            throw new NullPointerException("Value must be provided.");
        }
        this.value = param4;
        if (param7 == null) {
            throw new NullPointerException("Style must be provided.");
        }
        this.style = param7;
    }

    public String getTag() {
        return this.tag;
    }

    public YamlDumperOptions.ScalarStyle getStyle() {
        return this.style;
    }

    public String getValue() {
        return this.value;
    }

    public ImplicitFlags getImplicit() {
        return this.implicit;
    }

    @Override
    public String getArguments() {
        return super.getArguments() + ", tag=" + this.tag + ", " + this.implicit + ", value=" + this.value;
    }

    @Override
    public Event.ID getId() {
        return Event.ID.Scalar;
    }
}

