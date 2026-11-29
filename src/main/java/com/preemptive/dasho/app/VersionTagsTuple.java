package com.preemptive.dasho.app;

import com.preemptive.dasho.support.yaml.YamlDumperOptions;
import java.util.Map;

public class VersionTagsTuple {
    private YamlDumperOptions.TagInspector version;
    private Map<String, String> propertyTags;

    public VersionTagsTuple(YamlDumperOptions.TagInspector param1, Map<String, String> param2) {
        this.version = param1;
        this.propertyTags = param2;
    }

    public YamlDumperOptions.TagInspector getVersion() {
        return this.version;
    }

    public Map<String, String> getPropertyTags() {
        return this.propertyTags;
    }

    public String toString() {
        return String.format("VersionTagsTuple<%s, %s>", new Object[]{this.version, this.propertyTags});
    }
}
