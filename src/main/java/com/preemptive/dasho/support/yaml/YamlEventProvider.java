package com.preemptive.dasho.support.yaml;

import org.yaml.snakeyaml.events.Event;

public interface YamlEventProvider {
    public Event getEvent();
}
