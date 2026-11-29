package com.preemptive.dasho;

import org.yaml.snakeyaml.events.Event;

public interface YamlEventParser {
    public boolean checkEvent(Event.ID var1);

    public Event peekEvent();

    public Event getEvent();
}

