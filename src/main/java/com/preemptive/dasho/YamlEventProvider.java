package com.preemptive.dasho;

import org.yaml.snakeyaml.events.Event;

public interface YamlEventProvider {
    public Event getEvent();
}

