package org.yaml.snakeyaml.events;

import com.preemptive.dasho.support.logging.ParseErrorLocation;

public abstract class Event {
    private final ParseErrorLocation startMark;
    private final ParseErrorLocation endMark;

    public Event(ParseErrorLocation param1, ParseErrorLocation param2) {
        this.startMark = param1;
        this.endMark = param2;
    }

    public String toString() {
        return "<" + this.getClass().getName() + "(" + this.getArguments() + ")>";
    }

    public ParseErrorLocation getStartMark() {
        return this.startMark;
    }

    public ParseErrorLocation getEndMark() {
        return this.endMark;
    }

    public String getArguments() {
        return "";
    }

    public boolean isKindOf(ID param1) {
        if (this.getId() != param1) return false;
        return true;
    }

    public abstract ID getId();

    public boolean equals(Object param1) {
        if (param1 instanceof Event) {
            return this.toString().equals(param1.toString());
        }
        return false;
    }

    public int hashCode() {
        return this.toString().hashCode();
    }

    public static enum ID {
        Alias,
        DocumentEnd,
        DocumentStart,
        MappingEnd,
        MappingStart,
        Scalar,
        SequenceEnd,
        SequenceStart,
        StreamEnd,
        StreamStart;

    }
}

