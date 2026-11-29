package com.preemptive.dasho.support.yaml;

import java.util.regex.Pattern;
import org.yaml.snakeyaml.nodes.Tags;

public final class ResolverTuple {
    private final Tags tags;
    private final Pattern pattern;

    public ResolverTuple(Tags param1, Pattern param2) {
        this.tags = param1;
        this.pattern = param2;
    }

    public Tags getTags() {
        return this.tags;
    }

    public Pattern getPattern() {
        return this.pattern;
    }

    public String toString() {
        return "Tuple tag=" + this.tags + " regexp=" + this.pattern;
    }
}
